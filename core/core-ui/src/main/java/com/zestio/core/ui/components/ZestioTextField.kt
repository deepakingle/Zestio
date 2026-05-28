package com.zestio.core.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioBorder
import com.zestio.core.ui.theme.ZestioCard
import com.zestio.core.ui.theme.ZestioError
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioTheme

private val FieldShape = RoundedCornerShape(12.dp)

@Composable
fun ZestioTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    isPassword: Boolean = false,
    isError: Boolean = false,
    errorMessage: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    enabled: Boolean = true,
    singleLine: Boolean = true
) {
    var passwordVisible by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> ZestioError
            value.isNotEmpty() -> ZestioPrimary
            else -> ZestioBorder
        },
        animationSpec = tween(200),
        label = "border_color"
    )

    val visualTransformation = when {
        isPassword && !passwordVisible -> PasswordVisualTransformation()
        else -> VisualTransformation.None
    }

    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall
                )
            },
            placeholder = if (placeholder.isNotEmpty()) {
                {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ZestioTextHint
                    )
                }
            } else null,
            leadingIcon = leadingIcon?.let {
                {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = if (value.isNotEmpty()) ZestioPrimary else ZestioTextHint
                    )
                }
            },
            trailingIcon = when {
                isPassword -> {
                    {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Filled.Visibility
                                              else Icons.Filled.VisibilityOff,
                                contentDescription = if (passwordVisible) "Hide password"
                                                     else "Show password",
                                tint = ZestioTextSecondary
                            )
                        }
                    }
                }
                trailingIcon != null -> trailingIcon
                else -> null
            },
            isError = isError,
            visualTransformation = visualTransformation,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            enabled = enabled,
            shape = FieldShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ZestioCard,
                unfocusedContainerColor = ZestioCard,
                disabledContainerColor = ZestioCard.copy(alpha = 0.5f),
                errorContainerColor = ZestioCard,
                focusedBorderColor = ZestioPrimary,
                unfocusedBorderColor = ZestioBorder,
                errorBorderColor = ZestioError,
                focusedTextColor = ZestioTextPrimary,
                unfocusedTextColor = ZestioTextPrimary,
                disabledTextColor = ZestioTextSecondary,
                focusedLabelColor = ZestioPrimary,
                unfocusedLabelColor = ZestioTextSecondary,
                errorLabelColor = ZestioError,
                cursorColor = ZestioPrimary,
                errorCursorColor = ZestioError,
                focusedLeadingIconColor = ZestioPrimary,
                unfocusedLeadingIconColor = ZestioTextHint
            )
        )

        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.labelSmall,
                color = ZestioError,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

// ─── Previews ────────────────────────────────────────────────────────────────
@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F, name = "Text Field — Empty")
@Composable
private fun ZestioTextFieldEmptyPreview() {
    ZestioTheme {
        ZestioTextField(
            value = "",
            onValueChange = {},
            label = "Email",
            placeholder = "you@example.com",
            leadingIcon = Icons.Filled.Email,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F, name = "Text Field — Filled")
@Composable
private fun ZestioTextFieldFilledPreview() {
    ZestioTheme {
        ZestioTextField(
            value = "trainer@zestio.com",
            onValueChange = {},
            label = "Email",
            leadingIcon = Icons.Filled.Email,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F, name = "Text Field — Error")
@Composable
private fun ZestioTextFieldErrorPreview() {
    ZestioTheme {
        ZestioTextField(
            value = "bad-email",
            onValueChange = {},
            label = "Email",
            leadingIcon = Icons.Filled.Email,
            isError = true,
            errorMessage = "Please enter a valid email address",
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F, name = "Password Field")
@Composable
private fun ZestioPasswordFieldPreview() {
    ZestioTheme {
        ZestioTextField(
            value = "mypassword",
            onValueChange = {},
            label = "Password",
            leadingIcon = Icons.Filled.Lock,
            isPassword = true,
            keyboardType = KeyboardType.Password,
            modifier = Modifier.padding(16.dp)
        )
    }
}
