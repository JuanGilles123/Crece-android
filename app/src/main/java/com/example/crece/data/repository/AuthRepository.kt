package com.example.crece.data.repository

import android.util.Log
import com.example.crece.data.SupabaseClient
import com.example.crece.data.models.Organization
import com.example.crece.data.models.PermissionsRpc
import com.example.crece.data.models.SubscriptionPlanInfo
import com.example.crece.data.models.UserProfile
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

private const val TAG = "Crece.Auth"

object AuthRepository {
    private val client get() = SupabaseClient.client
    private val auth: Auth get() = client.auth

    suspend fun loadProfile(userId: String): UserProfile? = withContext(Dispatchers.IO) {
        try {
            val p = client.from("user_profiles").select() {
                filter { eq("user_id", userId) }
            }.decodeList<UserProfile>().singleOrNull()
            Log.d(TAG, "loadProfile user=$userId org=${p?.organizationId}")
            return@withContext p
        } catch (e: Exception) {
            Log.e(TAG, "loadProfile error user=$userId", e)
            return@withContext null
        }
    }

    suspend fun loadOrganization(orgId: String): Organization? = withContext(Dispatchers.IO) {
        try {
            val o = client.from("organizations").select() {
                filter { eq("id", orgId) }
            }.decodeList<Organization>().singleOrNull() ?: return@withContext null
            val ownerEmail = loadOwnerEmailByOrg(orgId)
            val enriched = if (ownerEmail != null) o.copy(ownerEmail = ownerEmail) else o
            Log.d(TAG, "loadOrganization org=$orgId name=${enriched.name}")
            return@withContext enriched
        } catch (e: Exception) {
            Log.e(TAG, "loadOrganization error org=$orgId", e)
            return@withContext null
        }
    }

    private suspend fun loadOwnerEmailByOrg(orgId: String): String? = withContext(Dispatchers.IO) {
        try {
            val params = buildJsonObject { put("org_id", orgId) }
            client.postgrest.rpc("get_organization_owner_email", params).decodeAs<String>()
                .takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            Log.w(TAG, "loadOwnerEmailByOrg: ${e.message}")
            null
        }
    }

    /**
     * Carga el plan de suscripción real desde tabla subscriptions (igual que web).
     * La web NO usa organizations.subscription_plan, usa subscriptions + subscription_plans.
     */
    suspend fun loadSubscriptionPlan(orgId: String): SubscriptionPlanInfo? = withContext(Dispatchers.IO) {
        try {
            val sub = client.from("subscriptions").select(Columns.list("plan_id")) {
                filter { eq("organization_id", orgId) }
                filter { eq("status", "active") }
            }.decodeList<SubscriptionRow>().firstOrNull() ?: return@withContext null
            val planId = sub.planId ?: return@withContext null
            val plan = client.from("subscription_plans").select(Columns.list("name", "slug")) {
                filter { eq("id", planId) }
            }.decodeList<SubscriptionPlanRow>().firstOrNull() ?: return@withContext null
            Log.d(TAG, "loadSubscriptionPlan org=$orgId plan=${plan.name} slug=${plan.slug}")
            SubscriptionPlanInfo(name = plan.name, slug = plan.slug)
        } catch (e: Exception) {
            Log.e(TAG, "loadSubscriptionPlan error org=$orgId", e)
            null
        }
    }

    suspend fun getPermissions(orgId: String): PermissionsRpc? = withContext(Dispatchers.IO) {
        try {
            val params = buildJsonObject { put("org_id", orgId) }
            client.postgrest.rpc("get_user_permissions", params).decodeSingle<PermissionsRpc>()
        } catch (_: Exception) {
            null
        }
    }

    /** Map userId -> fullName para vendedores de la org */
    suspend fun loadVendedoresMap(orgId: String): Map<String, String> = withContext(Dispatchers.IO) {
        try {
            val members = client.from("team_members").select(Columns.list("user_id")) {
                filter { eq("organization_id", orgId) }
                filter { eq("status", "active") }
            }.decodeList<TeamMemberUserIdRow>()
            val userIds = members.mapNotNull { it.userId }.distinct()
            if (userIds.isEmpty()) return@withContext emptyMap()
            val result = mutableMapOf<String, String>()
            userIds.forEach { uid ->
                val p = client.from("user_profiles").select(Columns.list("full_name")) {
                    filter { eq("user_id", uid) }
                }.decodeList<UserProfileRow>().firstOrNull()
                result[uid] = p?.fullName ?: "Vendedor"
            }
            result
        } catch (e: Exception) {
            Log.w(TAG, "loadVendedoresMap: ${e.message}")
            emptyMap()
        }
    }

    suspend fun updateOrganizationName(orgId: String, name: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            client.from("organizations").update(mapOf("name" to name)) {
                filter { eq("id", orgId) }
            }
            Log.d(TAG, "updateOrganizationName ok")
            Unit
        }.onFailure { e -> Log.e(TAG, "updateOrganizationName: ${e.message}", e) }
    }

    suspend fun updateUserProfileFullName(userId: String, fullName: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            client.from("user_profiles").update(mapOf("full_name" to fullName)) {
                filter { eq("user_id", userId) }
            }
            Log.d(TAG, "updateUserProfileFullName ok")
            Unit
        }.onFailure { e -> Log.e(TAG, "updateUserProfileFullName: ${e.message}", e) }
    }

    suspend fun updateAvatarUrl(userId: String, avatarUrl: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            client.from("user_profiles").update(mapOf("avatar_url" to avatarUrl)) {
                filter { eq("user_id", userId) }
            }
            Log.d(TAG, "updateAvatarUrl ok")
            Unit
        }.onFailure { e -> Log.e(TAG, "updateAvatarUrl: ${e.message}", e) }
    }

    /** Org efectiva: profile.organization_id o primera de team_members (igual que web) */
    suspend fun loadEffectiveOrgId(userId: String, profile: UserProfile? = null): String? = withContext(Dispatchers.IO) {
        var orgId = profile?.organizationId ?: loadProfile(userId)?.organizationId
        if (orgId == null) {
            try {
                val members = client.from("team_members").select(Columns.list("organization_id")) {
                    filter { eq("user_id", userId) }
                    filter { eq("status", "active") }
                    order(column = "joined_at", order = Order.DESCENDING)
                    limit(1)
                }.decodeList<TeamMemberOrgRow>()
                orgId = members.firstOrNull()?.organizationId
                if (orgId != null) Log.d(TAG, "loadEffectiveOrgId: usando org de team_members=$orgId")
            } catch (e: Exception) {
                Log.w(TAG, "team_members: ${e.message}")
            }
        }
        orgId
    }
}

@kotlinx.serialization.Serializable
private data class TeamMemberOrgRow(@kotlinx.serialization.SerialName("organization_id") val organizationId: String? = null)

@kotlinx.serialization.Serializable
private data class TeamMemberUserIdRow(@kotlinx.serialization.SerialName("user_id") val userId: String? = null)

@kotlinx.serialization.Serializable
private data class UserProfileRow(
    @kotlinx.serialization.SerialName("user_id") val userId: String? = null,
    @kotlinx.serialization.SerialName("full_name") val fullName: String? = null
)

@kotlinx.serialization.Serializable
private data class SubscriptionRow(
    @kotlinx.serialization.SerialName("plan_id") val planId: String? = null
)

@kotlinx.serialization.Serializable
private data class SubscriptionPlanRow(
    val name: String? = null,
    val slug: String? = null
)
