package com.example.crece.util

/**
 * Usuarios VIP - Acceso ilimitado
 * Igual que en la web: testers, desarrolladores, admins
 */
object VipUsers {
    private val VIP_EMAILS = setOf(
        "juanjosegilarbelaez@gmail.com",
        "jonathan-9411@hotmail.com",
    ).map { it.lowercase().trim() }.toSet()

    fun isVipUser(email: String?): Boolean {
        if (email.isNullOrBlank()) return false
        return VIP_EMAILS.contains(email.lowercase().trim())
    }

    fun hasBypassAccess(userEmail: String?, ownerEmail: String?): Boolean {
        if (isVipUser(userEmail)) return true
        if (isVipUser(ownerEmail)) return true
        return false
    }
}
