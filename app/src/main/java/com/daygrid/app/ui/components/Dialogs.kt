package com.daygrid.app.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.daygrid.app.R
import com.daygrid.app.core.formatDouble

@Composable
fun ValueDialog(
    initialValue: Double?,
    onConfirm: (Double?) -> Unit,
    onDismiss: () -> Unit,
) {
    var text by remember { mutableStateOf(initialValue?.let { formatDouble(it) } ?: "") }
    var error by remember { mutableStateOf(false) }
    val okLabel = stringResource(R.string.ok)
    val cancelLabel = stringResource(R.string.cancel)
    val errorLabel = stringResource(R.string.value_invalid)

    // Empty input clears the entry (per spec); garbage, zero and negatives keep
    // the dialog open with an error instead of silently deleting the mark.
    fun parseOrNull(raw: String): Double? =
        raw.replace(',', '.').toDoubleOrNull()?.takeIf { it > 0.0 && it.isFinite() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.enter_value_title)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = {
                    text = it
                    error = false
                },
                label = { Text(stringResource(R.string.value_hint)) },
                isError = error,
                supportingText = if (error) {
                    { Text(errorLabel) }
                } else {
                    null
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = {
                when {
                    text.isBlank() -> onConfirm(null)
                    else -> {
                        val parsed = parseOrNull(text)
                        if (parsed == null) {
                            error = true
                        } else {
                            onConfirm(parsed)
                        }
                    }
                }
            }) { Text(okLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(cancelLabel) }
        },
    )
}

@Composable
fun DeleteConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val okLabel = stringResource(R.string.delete)
    val cancelLabel = stringResource(R.string.cancel)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.delete_confirm_title)) },
        text = { Text(stringResource(R.string.delete_confirm_text)) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(okLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(cancelLabel) }
        },
    )
}
