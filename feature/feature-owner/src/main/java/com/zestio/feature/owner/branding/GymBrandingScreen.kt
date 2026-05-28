package com.zestio.feature.owner.branding

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.zestio.core.ui.components.ZestioTopBar
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioCard
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioSuccess
import com.zestio.core.ui.theme.ZestioSurface
import com.zestio.core.ui.theme.ZestioTertiary
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import java.io.File

// ─── Palette constants ────────────────────────────────────────────────────────

private data class BrandColorOption(val hex: String, val label: String)

private val BRAND_COLORS = listOf(
    BrandColorOption("#6C63FF", "Purple"),
    BrandColorOption("#00E5FF", "Cyan"),
    BrandColorOption("#FF6B35", "Orange"),
    BrandColorOption("#2ECC71", "Green"),
    BrandColorOption("#FF4757", "Red"),
    BrandColorOption("#3742FA", "Blue")
)

// ─── Screen ───────────────────────────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GymBrandingScreen(
    onBack: () -> Unit = {},
    viewModel: GymBrandingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val brandColor = remember(uiState.brandColorHex) {
        runCatching { Color(android.graphics.Color.parseColor(uiState.brandColorHex)) }
            .getOrDefault(ZestioPrimary)
    }

    // Photo picker — Images only
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let { viewModel.onLogoPicked(it) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ZestioBackground),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // ── Top bar ────────────────────────────────────────────────────
        item {
            ZestioTopBar(
                title = "Gym Branding",
                subtitle = "White-label your app",
                onBackClick = onBack
            )
        }

        // ── Live preview ───────────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(8.dp))
            BrandingPreviewCard(
                gymName = uiState.gymName.ifBlank { "My Gym" },
                tagline = uiState.tagline,
                logoUri = uiState.logoUri,
                brandColor = brandColor,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // ── Logo upload ────────────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(24.dp))
            SettingSection(
                title = "Gym Logo",
                subtitle = "Upload your gym's logo — shown on the dashboard and all staff screens"
            ) {
                LogoUploadArea(
                    logoUri = uiState.logoUri,
                    isUploading = uiState.isUploadingLogo,
                    brandColor = brandColor,
                    onUploadClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onRemoveClick = { viewModel.removeLogo() }
                )
            }
        }

        // ── Gym name field ─────────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(16.dp))
            SettingSection(title = "Gym Name") {
                BrandingTextField(
                    value = uiState.gymName,
                    onValueChange = viewModel::setGymName,
                    placeholder = "e.g. IronPeak Fitness"
                )
            }
        }

        // ── Tagline field ──────────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(16.dp))
            SettingSection(title = "Tagline") {
                BrandingTextField(
                    value = uiState.tagline,
                    onValueChange = viewModel::setTagline,
                    placeholder = "e.g. Stronger Every Day"
                )
            }
        }

        // ── Brand colour palette ───────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(16.dp))
            SettingSection(
                title = "Brand Colour",
                subtitle = "Used for highlights and accents across the app"
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BRAND_COLORS.forEach { option ->
                        val color = remember(option.hex) {
                            runCatching { Color(android.graphics.Color.parseColor(option.hex)) }
                                .getOrDefault(ZestioPrimary)
                        }
                        ColorSwatch(
                            color = color,
                            label = option.label,
                            selected = uiState.brandColorHex == option.hex,
                            onClick = { viewModel.setBrandColor(option.hex) }
                        )
                    }
                }
            }
        }

        // ── Save button ────────────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(32.dp))
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Button(
                    onClick = { viewModel.saveChanges() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = brandColor,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = if (uiState.isSaved) "✓ Saved!" else "Save Changes",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (uiState.isSaved) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Branding applied across all staff screens",
                        style = MaterialTheme.typography.bodySmall,
                        color = ZestioSuccess,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

// ─── Logo upload area ─────────────────────────────────────────────────────────

@Composable
private fun LogoUploadArea(
    logoUri: String?,
    isUploading: Boolean,
    brandColor: Color,
    onUploadClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Box(contentAlignment = Alignment.BottomEnd) {
            // Logo circle
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(if (logoUri != null) Color.Transparent else ZestioCard)
                    .border(
                        width = if (logoUri != null) 2.dp else 1.5.dp,
                        color = if (logoUri != null) brandColor.copy(alpha = 0.6f)
                                else ZestioTextHint.copy(alpha = 0.35f),
                        shape = CircleShape
                    )
                    .clickable(enabled = !isUploading) { onUploadClick() },
                contentAlignment = Alignment.Center
            ) {
                if (isUploading) {
                    CircularProgressIndicator(
                        color = brandColor,
                        modifier = Modifier.size(32.dp),
                        strokeWidth = 3.dp
                    )
                } else if (logoUri != null) {
                    AsyncImage(
                        model = File(logoUri),
                        contentDescription = "Gym logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = null,
                            tint = ZestioTextSecondary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Upload",
                            style = MaterialTheme.typography.labelSmall,
                            color = ZestioTextSecondary
                        )
                    }
                }
            }

            // Edit badge — only shown when a logo is already set
            if (logoUri != null && !isUploading) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(brandColor)
                        .clickable { onUploadClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Change logo",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (logoUri != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onUploadClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = brandColor),
                    border = androidx.compose.foundation.BorderStroke(1.dp, brandColor.copy(alpha = 0.6f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Change Photo", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onRemoveClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ZestioTertiary),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ZestioTertiary.copy(alpha = 0.5f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Remove", style = MaterialTheme.typography.labelMedium)
                }
            }
        } else {
            Text(
                text = "Tap the circle to upload your gym's logo",
                style = MaterialTheme.typography.bodySmall,
                color = ZestioTextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ─── Live preview card ────────────────────────────────────────────────────────

@Composable
private fun BrandingPreviewCard(
    gymName: String,
    tagline: String,
    logoUri: String?,
    brandColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Preview",
            style = MaterialTheme.typography.labelMedium,
            color = ZestioTextSecondary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ZestioSurface)
                .border(1.dp, brandColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Logo circle
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(brandColor.copy(alpha = 0.18f))
                        .border(1.5.dp, brandColor.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (logoUri != null) {
                        AsyncImage(
                            model = File(logoUri),
                            contentDescription = "Gym logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = null,
                            tint = brandColor.copy(alpha = 0.7f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = gymName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ZestioTextPrimary
                    )
                    if (tagline.isNotBlank()) {
                        Text(
                            text = tagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = brandColor
                        )
                    }
                }
            }
        }
    }
}

// ─── Reusable helpers ─────────────────────────────────────────────────────────

@Composable
private fun SettingSection(
    title: String,
    subtitle: String? = null,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = ZestioTextPrimary
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ZestioTextSecondary,
                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
            )
        } else {
            Spacer(modifier = Modifier.height(8.dp))
        }
        content()
    }
}

@Composable
private fun BrandingTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text(text = placeholder, color = ZestioTextHint) },
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ZestioPrimary,
            unfocusedBorderColor = ZestioTextHint.copy(alpha = 0.4f),
            focusedTextColor = ZestioTextPrimary,
            unfocusedTextColor = ZestioTextPrimary,
            cursorColor = ZestioPrimary,
            focusedContainerColor = ZestioCard,
            unfocusedContainerColor = ZestioCard
        )
    )
}

@Composable
private fun ColorSwatch(
    color: Color,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(color)
                .then(
                    if (selected) Modifier.border(3.dp, Color.White, CircleShape)
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) ZestioTextPrimary else ZestioTextSecondary
        )
    }
}
