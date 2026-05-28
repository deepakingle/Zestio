package com.zestio.core.domain.model

data class TenantInfo(
    val gymId: String,
    val gymName: String,
    val logoUrl: String?,
    val planTier: PlanTier,
    val country: String
)

enum class PlanTier(val displayName: String) {
    STARTER("Starter"),
    GROWTH("Growth"),
    ENTERPRISE("Enterprise")
}
