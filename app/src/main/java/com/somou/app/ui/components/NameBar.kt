package com.somou.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.automirrored.rounded.LabelOff
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.somou.app.ui.theme.SomouThemeTokens

@Composable
fun NameBar(
    nameInput: String,
    targetGroupDisplayName: String?,
    targetGroupExists: Boolean,
    recentNames: List<String>,
    similarSuggestions: List<String>,
    isEditorVisible: Boolean,
    onToggleEditor: (Boolean) -> Unit,
    onNameChanged: (String) -> Unit,
    onSelectName: (String) -> Unit,
    onClearName: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = SomouThemeTokens.colors
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(isEditorVisible) {
        if (isEditorVisible) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Similar-name suggestions (never auto-merges!)
        AnimatedVisibility(
            visible = isEditorVisible && similarSuggestions.isNotEmpty(),
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Parecido:",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                }
                items(similarSuggestions, key = { "sim_$it" }) { suggestion ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.accentSoft,
                        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.5f)),
                        modifier = Modifier.clickable { onSelectName(suggestion) }
                    ) {
                        Text(
                            text = suggestion,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colors.onAccentSoft,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Inline name input field
        AnimatedVisibility(
            visible = isEditorVisible,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            OutlinedTextField(
                value = nameInput,
                onValueChange = onNameChanged,
                singleLine = true,
                placeholder = {
                    Text(
                        text = "Ex.: Frango, Biscoito (opcional)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Label,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (nameInput.isNotEmpty()) {
                            IconButton(onClick = onClearName) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpar nome",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        IconButton(onClick = { onToggleEditor(false) }) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Confirmar nome",
                                tint = colors.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { onToggleEditor(false) }
                ),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceElevated,
                    unfocusedContainerColor = colors.surfaceElevated,
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.outline,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    cursorColor = colors.accent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .focusRequester(focusRequester)
            )
        }

        // Active group pill + 1-tap quick chips from current trip
        if (!isEditorVisible) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                item(key = "active_target") {
                    val hasName = targetGroupDisplayName != null
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (hasName) colors.accentSoft else colors.surface,
                        border = BorderStroke(
                            width = if (hasName) 1.2.dp else 1.dp,
                            color = if (hasName) colors.accent else colors.outline
                        ),
                        modifier = Modifier.clickable { onToggleEditor(true) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(
                                start = 12.dp,
                                end = if (hasName) 4.dp else 12.dp,
                                top = 6.dp,
                                bottom = 6.dp
                            )
                        ) {
                            Icon(
                                imageVector = if (hasName) Icons.AutoMirrored.Rounded.Label else Icons.AutoMirrored.Rounded.LabelOff,
                                contentDescription = null,
                                tint = if (hasName) colors.onAccentSoft else colors.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    hasName && targetGroupExists -> "Somando em: $targetGroupDisplayName"
                                    hasName -> "Novo grupo: $targetGroupDisplayName"
                                    else -> "Sem nome • tocar p/ nomear"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (hasName) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (hasName) colors.onAccentSoft else colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (hasName) {
                                Spacer(modifier = Modifier.width(2.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.accent.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clickable(onClick = onClearName)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Limpar nome do grupo",
                                        tint = colors.onAccentSoft,
                                        modifier = Modifier.padding(5.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Quick-pick chips for already used group names
                items(
                    items = recentNames.filter { name ->
                        targetGroupDisplayName == null || !name.equals(targetGroupDisplayName, ignoreCase = true)
                    },
                    key = { "chip_$it" }
                ) { groupName ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.surfaceElevated,
                        border = BorderStroke(1.dp, colors.outline),
                        modifier = Modifier.clickable { onSelectName(groupName) }
                    ) {
                        Text(
                            text = groupName,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
