package com.ilkinbayramov.psst.ui.chat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ilkinbayramov.psst.data.dto.ReportReason
import com.ilkinbayramov.psst.localization.AppStrings
import com.ilkinbayramov.psst.localization.LocalAppStrings
import com.ilkinbayramov.psst.ui.theme.*

/** Must match DETAILS_MAX_LENGTH on the backend. */
private const val DETAILS_MAX_LENGTH = 500

@Composable
fun ReportUserDialog(
        isSending: Boolean,
        onSubmit: (reason: ReportReason, details: String) -> Unit,
        onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    var selected by remember { mutableStateOf<ReportReason?>(null) }
    var details by remember { mutableStateOf("") }

    AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = NinjaSurface,
            title = { Text(strings.reportUser, color = Color.White) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(strings.reportPrompt, color = NinjaTextSecondary)
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(modifier = Modifier.selectableGroup()) {
                        ReportReason.entries.forEach { reason ->
                            Row(
                                    modifier =
                                            Modifier.fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .selectable(
                                                            selected = selected == reason,
                                                            role = Role.RadioButton,
                                                            onClick = { selected = reason }
                                                    ),
                                    verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                        selected = selected == reason,
                                        onClick = null,
                                        colors =
                                                RadioButtonDefaults.colors(
                                                        selectedColor = NinjaPrimary,
                                                        unselectedColor = NinjaTextSecondary
                                                )
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(reason.label(strings), color = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                            value = details,
                            onValueChange = { details = it.take(DETAILS_MAX_LENGTH) },
                            placeholder = {
                                Text(strings.reportDetailsPlaceholder, color = NinjaTextSecondary)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 4,
                            colors =
                                    OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = NinjaBackground,
                                            unfocusedContainerColor = NinjaBackground,
                                            cursorColor = NinjaPrimary,
                                            focusedBorderColor = NinjaPrimary,
                                            unfocusedBorderColor = Color.Transparent,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                    )
                    )
                }
            },
            confirmButton = {
                TextButton(
                        onClick = { selected?.let { onSubmit(it, details) } },
                        enabled = selected != null && !isSending,
                        colors =
                                ButtonDefaults.textButtonColors(
                                        contentColor = Color.Red,
                                        disabledContentColor = NinjaTextSecondary
                                )
                ) { Text(strings.send, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text(strings.cancel, color = Color.White) }
            }
    )
}

private fun ReportReason.label(strings: AppStrings): String =
        when (this) {
            ReportReason.HARASSMENT -> strings.reportHarassment
            ReportReason.SEXUAL_CONTENT -> strings.reportSexualContent
            ReportReason.SPAM -> strings.reportSpam
            ReportReason.UNDERAGE -> strings.reportUnderage
            ReportReason.OTHER -> strings.reportOther
        }
