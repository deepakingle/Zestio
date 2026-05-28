package com.zestio.core.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * White-label branding configuration for a gym tenant.
 * Each gym owner can customise their app's identity through the Branding Settings screen.
 */
data class GymBranding(
    /** Display name shown across all role screens. */
    val gymName: String = "IronPeak Fitness",
    /** Short motivational tagline shown beneath the gym name. */
    val tagline: String = "Stronger Every Day",
    /**
     * Absolute file path of the gym logo image copied to internal storage.
     * Null until the owner uploads a logo for the first time.
     */
    val logoUri: String? = null,
    /** Hex color string (e.g. "#6C63FF") used as the primary brand accent. */
    val brandColorHex: String = "#6C63FF"
)

/**
 * In-memory singleton that holds the active tenant's white-label branding.
 *
 * In production this would be backed by DataStore / remote config so choices
 * persist across app restarts and sync to the CDN for the remote logo URL.
 */
@Singleton
class GymBrandingRepository @Inject constructor() {

    private val _branding = MutableStateFlow(GymBranding())
    val branding: StateFlow<GymBranding> = _branding.asStateFlow()

    fun updateBranding(branding: GymBranding) {
        _branding.value = branding
    }

    fun getBranding(): GymBranding = _branding.value
}
