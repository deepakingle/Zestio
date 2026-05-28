package com.zestio.feature.owner.branding

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zestio.core.data.repository.GymBranding
import com.zestio.core.data.repository.GymBrandingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

data class GymBrandingUiState(
    val gymName: String = "IronPeak Fitness",
    val tagline: String = "Stronger Every Day",
    /** Absolute path to the internally-stored logo file; null = no logo uploaded yet. */
    val logoUri: String? = null,
    val brandColorHex: String = "#6C63FF",
    val isUploadingLogo: Boolean = false,
    val isSaved: Boolean = false
)

@HiltViewModel
class GymBrandingViewModel @Inject constructor(
    private val gymBrandingRepo: GymBrandingRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(GymBrandingUiState())
    val uiState: StateFlow<GymBrandingUiState> = _uiState.asStateFlow()

    init {
        val current = gymBrandingRepo.getBranding()
        _uiState.value = GymBrandingUiState(
            gymName = current.gymName,
            tagline = current.tagline,
            logoUri = current.logoUri,
            brandColorHex = current.brandColorHex
        )
    }

    fun setGymName(name: String) = _uiState.update { it.copy(gymName = name, isSaved = false) }
    fun setTagline(tagline: String) = _uiState.update { it.copy(tagline = tagline, isSaved = false) }
    fun setBrandColor(hex: String) = _uiState.update { it.copy(brandColorHex = hex, isSaved = false) }

    /**
     * Called when the owner picks an image through the photo picker.
     * Copies the selected content URI to the app's internal files dir so we
     * hold a stable file path that survives content-resolver revocations.
     */
    fun onLogoPicked(pickedUri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingLogo = true) }
            val savedPath = withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(context.filesDir, "gym_logo.jpg")
                    context.contentResolver.openInputStream(pickedUri)?.use { input ->
                        file.outputStream().use { output -> input.copyTo(output) }
                    }
                    file.absolutePath
                }.getOrNull()
            }
            _uiState.update {
                it.copy(
                    logoUri = savedPath ?: it.logoUri,
                    isUploadingLogo = false,
                    isSaved = false
                )
            }
        }
    }

    fun removeLogo() {
        runCatching { File(context.filesDir, "gym_logo.jpg").delete() }
        _uiState.update { it.copy(logoUri = null, isSaved = false) }
    }

    fun saveChanges() {
        gymBrandingRepo.updateBranding(
            GymBranding(
                gymName = _uiState.value.gymName.trim().ifBlank { "My Gym" },
                tagline = _uiState.value.tagline.trim(),
                logoUri = _uiState.value.logoUri,
                brandColorHex = _uiState.value.brandColorHex
            )
        )
        _uiState.update { it.copy(isSaved = true) }
    }
}
