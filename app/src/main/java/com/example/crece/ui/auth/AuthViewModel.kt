package com.example.crece.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.crece.data.SupabaseClient
import com.example.crece.data.models.Organization
import com.example.crece.data.models.PermissionsRpc
import com.example.crece.data.models.SubscriptionPlanInfo
import com.example.crece.data.models.UserProfile
import com.example.crece.util.VipUsers
import com.example.crece.data.repository.AuthRepository
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthState(
    val isLoading: Boolean = true,
    val user: UserInfo? = null,
    val profile: UserProfile? = null,
    val organization: Organization? = null,
    val permissions: PermissionsRpc? = null,
    val subscriptionPlan: SubscriptionPlanInfo? = null,
    val isVip: Boolean = false,
    val authError: String? = null,
) {
    val isLoggedIn: Boolean get() = user != null
    val orgId: String? get() = profile?.organizationId ?: organization?.id
}

class AuthViewModel : ViewModel() {
    private val client = SupabaseClient.client
    private val auth: Auth = client.auth

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            auth.sessionStatus.collect { status ->
                when (status) {
                    is SessionStatus.Authenticated -> status.session.user?.id?.let { loadUserData(it) }
                    SessionStatus.Initializing -> _state.value = _state.value.copy(isLoading = true, user = null, profile = null, organization = null, permissions = null, subscriptionPlan = null, isVip = false)
                    is SessionStatus.NotAuthenticated -> _state.value = _state.value.copy(isLoading = false, user = null, profile = null, organization = null, permissions = null, subscriptionPlan = null, isVip = false, authError = null)
                    is SessionStatus.RefreshFailure -> _state.value = _state.value.copy(isLoading = false, user = null, profile = null, organization = null, permissions = null, subscriptionPlan = null, isVip = false)
                }
            }
        }
    }

    private suspend fun loadUserData(userId: String) {
        _state.value = _state.value.copy(isLoading = true, user = auth.currentUserOrNull())
        val profile = AuthRepository.loadProfile(userId)
        val orgId = AuthRepository.loadEffectiveOrgId(userId, profile)
        var org: Organization? = null
        var perms: PermissionsRpc? = null
        var subscriptionPlan: SubscriptionPlanInfo? = null
        if (orgId != null) {
            org = AuthRepository.loadOrganization(orgId)
            perms = AuthRepository.getPermissions(orgId)
            subscriptionPlan = AuthRepository.loadSubscriptionPlan(orgId)
        }
        val user = auth.currentUserOrNull()
        val userEmail = user?.email
        val ownerEmail = org?.ownerEmail
        val isVip = VipUsers.hasBypassAccess(userEmail, ownerEmail)
        _state.value = _state.value.copy(
            isLoading = false,
            user = user,
            profile = profile,
            organization = org,
            permissions = perms,
            subscriptionPlan = subscriptionPlan,
            isVip = isVip,
            authError = null
        )
    }

    fun signIn(email: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _state.value = _state.value.copy(authError = null)
            kotlin.runCatching {
                auth.signInWith(Email) {
                    this.email = email
                    this.password = password
                }
            }.onSuccess {
                _pendingCredentials = email to password
                onSuccess()
            }.onFailure { e ->
                _state.value = _state.value.copy(authError = e.message ?: "Error al iniciar sesión")
                onError(e.message ?: "Error al iniciar sesión")
            }
        }
    }

    /**
     * Credenciales pendientes de guardar tras login exitoso.
     * Se guardan en saveCredentialsIfNeeded() desde la pantalla.
     */
    private var _pendingCredentials: Pair<String, String>? = null

    /** Guarda las credenciales del último login exitoso para biometría */
    fun saveCredentialsForBiometric(context: android.content.Context) {
        _pendingCredentials?.let { (email, password) ->
            com.example.crece.util.BiometricCredentialManager.saveCredentials(context, email, password)
            _pendingCredentials = null
        }
    }

    /** Login usando credenciales guardadas (tras autenticación biométrica) */
    fun signInWithSavedCredentials(
        context: android.content.Context,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val credentials = com.example.crece.util.BiometricCredentialManager.getCredentials(context)
        if (credentials == null) {
            onError("No hay credenciales guardadas")
            return
        }
        signIn(credentials.first, credentials.second, onSuccess, onError)
    }

    fun signUp(
        email: String,
        password: String,
        fullName: String?,
        phone: String?,
        currency: String?,
        onSuccess: () -> Unit,
        onNeedsEmailConfirmation: () -> Unit = {},
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(authError = null)
            kotlin.runCatching {
                auth.signUpWith(Email) {
                    this.email = email
                    this.password = password
                    this.data = buildJsonObject {
                        put("full_name", fullName?.takeIf { it.isNotBlank() } ?: email.substringBefore("@"))
                        phone?.takeIf { it.isNotBlank() }?.let { put("phone", it) }
                        currency?.takeIf { it.isNotBlank() }?.let { put("currency", it) }
                    }
                }
            }.onSuccess { result ->
                val identities = result?.identities
                if (identities.isNullOrEmpty()) {
                    val msg = "Este correo ya está registrado. Usa Iniciar sesión."
                    _state.value = _state.value.copy(authError = msg)
                    onError(msg)
                } else {
                    val hasSession = auth.currentSessionOrNull() != null
                    if (hasSession) onSuccess()
                    else onNeedsEmailConfirmation()
                }
            }.onFailure { e ->
                val msg = e.message ?: "Error al registrarse"
                val friendlyMsg = when {
                    msg.contains("already", ignoreCase = true) ||
                    msg.contains("registered", ignoreCase = true) ||
                    msg.contains("exist", ignoreCase = true) ->
                        "Este correo ya está registrado. Usa Iniciar sesión."
                    else -> msg
                }
                _state.value = _state.value.copy(authError = friendlyMsg)
                onError(friendlyMsg)
            }
        }
    }

    fun resetPassword(email: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _state.value = _state.value.copy(authError = null)
            kotlin.runCatching {
                auth.resetPasswordForEmail(email)
            }.onSuccess {
                onSuccess()
            }.onFailure { e ->
                _state.value = _state.value.copy(authError = e.message ?: "Error al enviar correo")
                onError(e.message ?: "Error al enviar correo")
            }
        }
    }

    /** Actualiza la contraseña del usuario autenticado */
    fun updatePassword(newPassword: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _state.value = _state.value.copy(authError = null)
            kotlin.runCatching {
                auth.updateUser { password = newPassword }
            }.onSuccess {
                onSuccess()
            }.onFailure { e ->
                val msg = e.message ?: "Error al actualizar contraseña"
                _state.value = _state.value.copy(authError = msg)
                onError(msg)
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            auth.signOut()
            _state.value = AuthState(isLoading = false)
        }
    }

    /** Cierra sesión y borra credenciales biométricas */
    fun signOutAndClearBiometric(context: android.content.Context) {
        com.example.crece.util.BiometricCredentialManager.clearCredentials(context)
        signOut()
    }

    fun clearError() {
        _state.value = _state.value.copy(authError = null)
    }

    fun refresh() {
        _state.value.user?.id?.let { userId ->
            viewModelScope.launch { loadUserData(userId) }
        }
    }
}
