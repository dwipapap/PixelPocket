package com.pixelpocket.app.presentation.components.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.pixelpocket.app.presentation.theme.PixelBorderLight
import com.pixelpocket.app.presentation.theme.PixelError
import com.pixelpocket.app.presentation.theme.PixelTextPrimary
import com.pixelpocket.app.presentation.theme.PixelTextSecondary

// ============================================
// PIXEL TEXT FIELD - Retro Game Style
// ============================================

@Composable
fun PixelTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Default,
    onImeAction: () -> Unit = {},
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    Column(modifier = modifier) {
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (isError) PixelError else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(
                    BorderStroke(
                        width = 2.dp,
                        color = if (isError) PixelError else MaterialTheme.colorScheme.outline
                    ),
                    MaterialTheme.shapes.small
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Modifier.padding(end = 12.dp)
                }

                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty() && placeholder != null) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PixelTextSecondary
                        )
                    }

                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = enabled,
                        readOnly = readOnly,
                        singleLine = singleLine,
                        maxLines = maxLines,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = if (enabled) PixelTextPrimary else PixelTextSecondary
                        ),
                        cursorBrush = SolidColor(
                            if (isError) PixelError else MaterialTheme.colorScheme.primary
                        ),
                        visualTransformation = visualTransformation,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = keyboardType,
                            imeAction = imeAction
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { onImeAction() },
                            onGo = { onImeAction() },
                            onNext = { onImeAction() },
                            onSearch = { onImeAction() },
                            onSend = { onImeAction() }
                        ),
                        decorationBox = { innerTextField -> innerTextField() }
                    )
                }

                if (trailingIcon != null) {
                    Modifier.padding(start = 12.dp)
                    trailingIcon()
                }
            }
        }

        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.labelSmall,
                color = PixelError,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        } else if (supportingText != null) {
            Text(
                text = supportingText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        }
    }
}

// ============================================
// PIXEL NUMBER FIELD - Numeric Input with Thousand Separator Display
// ============================================

private class ThousandSeparatorTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val originalText = text.text
        
        // Split into integer and decimal parts
        val parts = originalText.split(".")
        val integerPart = parts.getOrNull(0) ?: ""
        val decimalPart = if (parts.size > 1) ".${parts[1]}" else ""
        
        // Format integer part with thousand separators
        val formattedInteger = integerPart.reversed().chunked(3).joinToString(".").reversed()
        val formattedText = formattedInteger + decimalPart
        
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset == 0) return 0
                
                // Count how many separators are before this offset in integer part
                val offsetInInteger = minOf(offset, integerPart.length)
                val separatorsBefore = if (offsetInInteger > 0) {
                    (offsetInInteger - 1) / 3
                } else 0
                
                return if (offset <= integerPart.length) {
                    offset + separatorsBefore
                } else {
                    // In decimal part
                    val integralSeparators = if (integerPart.isNotEmpty()) (integerPart.length - 1) / 3 else 0
                    offset + integralSeparators
                }
            }
            
            override fun transformedToOriginal(offset: Int): Int {
                if (offset == 0) return 0
                
                val formattedIntegerLength = formattedInteger.length
                
                return if (offset <= formattedIntegerLength) {
                    // Count separators before this position
                    var separators = 0
                    var pos = 0
                    for (i in 0 until offset) {
                        if (i < formattedInteger.length && formattedInteger[i] == '.') {
                            separators++
                        }
                    }
                    minOf(offset - separators, integerPart.length)
                } else {
                    // In decimal part
                    val integralSeparators = formattedInteger.count { it == '.' }
                    minOf(offset - integralSeparators, originalText.length)
                }
            }
        }
        
        return TransformedText(AnnotatedString(formattedText), offsetMapping)
    }
}

@Composable
fun PixelNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    prefix: String? = null,
    suffix: String? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true,
    allowDecimal: Boolean = true
) {
    val thousandSeparatorTransformation = remember { ThousandSeparatorTransformation() }
    
    PixelTextField(
        value = value,
        onValueChange = { newValue ->
            val filtered = if (allowDecimal) {
                newValue.filter { it.isDigit() || it == '.' || it == ',' }
                    .replace(',', '.')
                    .let { str ->
                        val dotIndex = str.indexOf('.')
                        if (dotIndex >= 0) {
                            str.substring(0, dotIndex + 1) +
                                str.substring(dotIndex + 1).replace(".", "")
                        } else str
                    }
            } else {
                newValue.filter { it.isDigit() }
            }
            onValueChange(filtered)
        },
        modifier = modifier,
        label = label,
        placeholder = placeholder,
        leadingIcon = prefix?.let { {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = PixelTextSecondary,
                modifier = Modifier.padding(start = 4.dp)
            )
        } },
        trailingIcon = suffix?.let { {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = PixelTextSecondary,
                modifier = Modifier.padding(end = 4.dp)
            )
        } },
        isError = isError,
        errorMessage = errorMessage,
        enabled = enabled,
        keyboardType = if (allowDecimal) KeyboardType.Decimal else KeyboardType.Number,
        visualTransformation = thousandSeparatorTransformation
    )
}
