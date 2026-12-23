package com.somou.app.ui.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.somou.app.domain.model.CartGroup
import com.somou.app.domain.model.CartItem
import com.somou.app.domain.util.CurrencyFormatter
import com.somou.app.domain.util.NameNormalizer
import com.somou.app.ui.components.CartGroupCard
import com.somou.app.ui.components.ConfirmActionDialog
import com.somou.app.ui.components.EditItemDialog
import com.somou.app.ui.components.NameBar
import com.somou.app.ui.components.NumpadPanel
import com.somou.app.ui.components.RenameGroupDialog
import com.somou.app.ui.theme.HeroTotalTextStyle
import com.somou.app.ui.theme.SomouThemeTokens
import com.somou.app.ui.theme.WordmarkTextStyle
import com.somou.app.ui.viewmodel.CartEvent
import com.somou.app.ui.viewmodel.CartUiState
import kotlinx.coroutines.flow.Flow

@Composable
fun CartScreen(
    uiState: CartUiState,
    events: Flow<CartEvent>,
    hapticsEnabled: Boolean,
    onOpenHistory: () -> Unit,
    onOpenThemePicker: () -> Unit,
    onDigitPressed: (Int) -> Unit,
    onDoubleZeroPressed: () -> Unit,
    onBackspacePressed: () -> Unit,
    onClearPricePressed: () -> Unit,
    onIncrementQuantity: () -> Unit,
    onDecrementQuantity: () -> Unit,
    onNameChanged: (String) -> Unit,
    onSelectName: (String) -> Unit,
    onClearName: () -> Unit,
    onToggleNameEditor: (Boolean) -> Unit,
    onToggleGroupExpanded: (String) -> Unit,
    onAddMoreToGroup: (CartGroup) -> Unit,
    onSubmitItem: () -> Unit,
    onUpdateItem: (CartItem, Long, Int, String?) -> Unit,
    onRenameGroup: (CartGroup, String?) -> Unit,
    onRemoveItem: (CartItem) -> Unit,
    onRemoveGroup: (CartGroup) -> Unit,
    onClearCart: () -> Unit,
    onStartNewTrip: () -> Unit,
    onUndo: () -> Unit
) {
    val colors = SomouThemeTokens.colors
    val snackbarHostState = remember { SnackbarHostState() }

    var showOverflowMenu by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<CartItem?>(null) }
    var renamingGroup by remember { mutableStateOf<CartGroup?>(null) }
    var showNewTripDialog by remember { mutableStateOf(false) }
    var showClearCartDialog by remember { mutableStateOf(false) }

    val activeTargetKey = remember(uiState.nameInput) {
        NameNormalizer.toGroupKey(uiState.nameInput)
    }

    LaunchedEffect(events) {
        events.collect { event ->
            when (event) {
                is CartEvent.ShowUndoSnackbar -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = "Desfazer",
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        onUndo()
                    }
                }
                is CartEvent.ShowInfoSnackbar -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = event.message,
                        duration = SnackbarDuration.Short
                    )
                }
                CartEvent.ItemAddedFeedback -> Unit
            }
        }
    }

    Scaffold(
        containerColor = colors.background,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 8.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = colors.textPrimary,
                    contentColor = colors.background,
                    actionColor = colors.accent,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Minimal, calm top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Somou",
                        style = WordmarkTextStyle,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "?",
                        style = WordmarkTextStyle,
                        color = colors.accent
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onOpenHistory) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = "Histórico de feiras",
                            tint = colors.textPrimary
                        )
                    }
                    IconButton(onClick = onOpenThemePicker) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "Temas e aparência",
                            tint = colors.textPrimary
                        )
                    }
                    Box {
                        IconButton(onClick = { showOverflowMenu = true }) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "Mais opções",
                                tint = colors.textPrimary
                            )
                        }
                        DropdownMenu(
                            expanded = showOverflowMenu,
                            onDismissRequest = { showOverflowMenu = false },
                            containerColor = colors.surfaceElevated
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Nova feira",
                                        color = colors.textPrimary
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.AddShoppingCart,
                                        contentDescription = null,
                                        tint = colors.accent
                                    )
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    if (uiState.isCartEmpty) {
                                        onStartNewTrip()
                                    } else {
                                        showNewTripDialog = true
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Limpar feira atual",
                                        color = if (uiState.isCartEmpty) colors.textSecondary else colors.danger
                                    )
                                },
                                enabled = !uiState.isCartEmpty,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteSweep,
                                        contentDescription = null,
                                        tint = if (uiState.isCartEmpty) colors.textSecondary else colors.danger
                                    )
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    showClearCartDialog = true
                                }
                            )
                        }
                    }
                }
            }

            // Scrollable cart groups list
            if (uiState.groups.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBasket,
                            contentDescription = null,
                            tint = colors.accent.copy(alpha = 0.7f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Seu carrinho está vazio",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Digite o preço abaixo e toque em Somar.\nO nome é opcional e agrupa produtos iguais.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.groups, key = { it.id }) { group ->
                        CartGroupCard(
                            group = group,
                            expanded = uiState.expandedGroupId == group.id,
                            isActiveTarget = activeTargetKey != null && group.groupKey == activeTargetKey,
                            onToggleExpand = { onToggleGroupExpanded(group.id) },
                            onAddMore = { onAddMoreToGroup(group) },
                            onEditItem = { editingItem = it },
                            onRemoveItem = onRemoveItem,
                            onRenameGroup = { renamingGroup = group },
                            onRemoveGroup = { onRemoveGroup(group) }
                        )
                    }
                }
            }

            // Bottom Thumb-Zone Dock: Hero Total + Name Bar + POS Numpad
            Surface(
                color = colors.surface,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    // Hero running total positioned right above the thumb zone
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            AnimatedContent(
                                targetState = uiState.totalCents,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "total_anim"
                            ) { total ->
                                Text(
                                    text = CurrencyFormatter.formatCents(total),
                                    style = HeroTotalTextStyle,
                                    color = colors.textPrimary,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = "Previsão • sem descontos do caixa",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (uiState.totalUnits > 0) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.accentSoft
                                ) {
                                    Text(
                                        text = if (uiState.totalUnits == 1) "1 un." else "${uiState.totalUnits} un.",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = colors.onAccentSoft,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            if (uiState.canUndo) {
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(
                                    onClick = onUndo,
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Undo,
                                        contentDescription = "Desfazer última ação",
                                        tint = colors.accent
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        color = colors.outline,
                        thickness = 0.8.dp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    // Active Group Indicator + Quick Chips + Similar Suggestions
                    NameBar(
                        nameInput = uiState.nameInput,
                        targetGroupDisplayName = uiState.targetGroupDisplayName,
                        targetGroupExists = uiState.targetGroupExists,
                        recentNames = uiState.recentNames,
                        similarSuggestions = uiState.similarSuggestions,
                        isEditorVisible = uiState.isNameEditorVisible,
                        onToggleEditor = onToggleNameEditor,
                        onNameChanged = onNameChanged,
                        onSelectName = onSelectName,
                        onClearName = onClearName
                    )

                    // POS-style cent-shift Numpad
                    NumpadPanel(
                        priceCents = uiState.priceCents,
                        quantity = uiState.quantity,
                        pendingSubtotalCents = uiState.pendingSubtotalCents,
                        canSubmit = uiState.canSubmit,
                        hapticsEnabled = hapticsEnabled,
                        onDigitPressed = onDigitPressed,
                        onDoubleZeroPressed = onDoubleZeroPressed,
                        onBackspacePressed = onBackspacePressed,
                        onClearPressed = onClearPricePressed,
                        onIncrementQuantity = onIncrementQuantity,
                        onDecrementQuantity = onDecrementQuantity,
                        onSubmit = onSubmitItem
                    )
                }
            }
        }
    }

    // Dialogs
    editingItem?.let { item ->
        EditItemDialog(
            item = item,
            onDismiss = { editingItem = null },
            onSave = { priceCents, quantity, name ->
                onUpdateItem(item, priceCents, quantity, name)
                editingItem = null
            }
        )
    }

    renamingGroup?.let { group ->
        RenameGroupDialog(
            group = group,
            onDismiss = { renamingGroup = null },
            onConfirm = { newName ->
                onRenameGroup(group, newName)
                renamingGroup = null
            }
        )
    }

    if (showNewTripDialog) {
        ConfirmActionDialog(
            title = "Iniciar nova feira?",
            message = "A feira atual (${CurrencyFormatter.formatCents(uiState.totalCents)}) será guardada no histórico e você começará uma nova lista zerada.",
            confirmLabel = "Nova feira",
            onDismiss = { showNewTripDialog = false },
            onConfirm = {
                showNewTripDialog = false
                onStartNewTrip()
            }
        )
    }

    if (showClearCartDialog) {
        ConfirmActionDialog(
            title = "Limpar feira atual?",
            message = "Todos os itens serão removidos. Você ainda pode desfazer logo em seguida.",
            confirmLabel = "Limpar",
            isDestructive = true,
            onDismiss = { showClearCartDialog = false },
            onConfirm = {
                showClearCartDialog = false
                onClearCart()
            }
        )
    }
}
