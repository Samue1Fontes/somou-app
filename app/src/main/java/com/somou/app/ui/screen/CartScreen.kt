package com.somou.app.ui.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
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
import com.somou.app.ui.util.SomouHaptics
import com.somou.app.ui.viewmodel.CartEvent
import com.somou.app.ui.viewmodel.CartUiState
import kotlinx.coroutines.flow.Flow

@Composable
fun CartScreen(
    uiState: CartUiState,
    events: Flow<CartEvent>,
    isDarkTheme: Boolean,
    hapticsEnabled: Boolean,
    onOpenHistory: () -> Unit,
    onToggleLightDark: () -> Unit,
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
    onIncrementGroupUnit: (CartGroup) -> Unit,
    onDecrementGroupUnit: (CartGroup) -> Unit,
    onIncrementItem: (CartItem) -> Unit,
    onDecrementItem: (CartItem) -> Unit,
    onToggleGroupFixedPrice: (CartGroup, Boolean) -> Unit,
    onReorderGroups: (List<CartGroup>) -> Unit,
    onSubmitItem: () -> Unit,
    onUpdateItem: (CartItem, Long, Int, String?) -> Unit,
    onRenameGroup: (CartGroup, String?) -> Unit,
    onRemoveGroup: (CartGroup) -> Unit,
    onClearCart: () -> Unit,
    onStartNewTrip: () -> Unit,
    onUndo: () -> Unit
) {
    val colors = SomouThemeTokens.colors
    val view = LocalView.current
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()

    var showOverflowMenu by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<CartItem?>(null) }
    var renamingGroup by remember { mutableStateOf<CartGroup?>(null) }
    var showNewTripDialog by remember { mutableStateOf(false) }
    var showClearCartDialog by remember { mutableStateOf(false) }

    // Local mutable mirror used during long-press drag & drop for silky 60fps reordering
    val displayGroups = remember { mutableStateListOf<CartGroup>() }
    var draggedGroupId by remember { mutableStateOf<String?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(uiState.groups, draggedGroupId) {
        if (draggedGroupId == null) {
            displayGroups.clear()
            displayGroups.addAll(uiState.groups)
        }
    }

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
            // Calm, uncluttered top bar: Brand | History | Light/Dark toggle | Overflow (Temas, Nova feira, Limpar)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 2.dp),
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
                    IconButton(
                        onClick = {
                            SomouHaptics.keyPress(view, hapticsEnabled)
                            onToggleLightDark()
                        }
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = if (isDarkTheme) "Mudar para modo claro" else "Mudar para modo escuro",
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
                                text = { Text("Temas", color = colors.textPrimary) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Palette,
                                        contentDescription = null,
                                        tint = colors.accent
                                    )
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    onOpenThemePicker()
                                }
                            )
                            HorizontalDivider(color = colors.outline, thickness = 0.6.dp)
                            DropdownMenuItem(
                                text = { Text("Nova feira", color = colors.textPrimary) },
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

            // Total ALWAYS clearly visible at the top!
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TOTAL DA FEIRA",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.textSecondary
                        )
                        AnimatedContent(
                            targetState = uiState.totalCents,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "hero_total_anim"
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

                    Column(horizontalAlignment = Alignment.End) {
                        if (uiState.totalUnits > 0) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.accentSoft
                            ) {
                                Text(
                                    text = if (uiState.totalUnits == 1) "1 un." else "${uiState.totalUnits} un.",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = colors.onAccentSoft,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (uiState.canUndo) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.background,
                                border = BorderStroke(1.dp, colors.outline),
                                onClick = {
                                    SomouHaptics.keyPress(view, hapticsEnabled)
                                    onUndo()
                                }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Undo,
                                        contentDescription = "Desfazer última ação",
                                        tint = colors.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Desfazer",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = colors.accent
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Scrollable groups list with Long-Press Drag & Drop reordering
            if (displayGroups.isEmpty()) {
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
                            tint = colors.accent.copy(alpha = 0.65f),
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Seu carrinho está vazio",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Digite o preço abaixo e toque em Adicionar.\nSegure e arraste grupos para reorganizar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(
                        items = displayGroups,
                        key = { _, group -> group.id }
                    ) { _, group ->
                        val isDragging = draggedGroupId == group.id
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .zIndex(if (isDragging) 1f else 0f)
                                .graphicsLayer {
                                    translationY = if (isDragging) dragOffsetY else 0f
                                }
                                .animateItem()
                                .pointerInput(group.id) {
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = {
                                            SomouHaptics.dragPickup(view, hapticsEnabled)
                                            draggedGroupId = group.id
                                            dragOffsetY = 0f
                                        },
                                        onDragCancel = {
                                            draggedGroupId = null
                                            dragOffsetY = 0f
                                        },
                                        onDragEnd = {
                                            if (draggedGroupId != null) {
                                                onReorderGroups(displayGroups.toList())
                                            }
                                            draggedGroupId = null
                                            dragOffsetY = 0f
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            dragOffsetY += dragAmount.y

                                            val currentIdx = displayGroups.indexOfFirst { it.id == draggedGroupId }
                                            if (currentIdx == -1) return@detectDragGesturesAfterLongPress

                                            val currentInfo = listState.layoutInfo.visibleItemsInfo
                                                .firstOrNull { it.key == draggedGroupId }
                                                ?: return@detectDragGesturesAfterLongPress

                                            val draggedCenterY = currentInfo.offset + dragOffsetY + (currentInfo.size / 2f)

                                            // Check swap with previous item
                                            if (currentIdx > 0 && dragOffsetY < 0f) {
                                                val prevKey = displayGroups[currentIdx - 1].id
                                                val prevInfo = listState.layoutInfo.visibleItemsInfo
                                                    .firstOrNull { it.key == prevKey }
                                                if (prevInfo != null && draggedCenterY < prevInfo.offset + prevInfo.size / 2f) {
                                                    val item = displayGroups.removeAt(currentIdx)
                                                    displayGroups.add(currentIdx - 1, item)
                                                    dragOffsetY += prevInfo.size + 16f
                                                    SomouHaptics.keyPress(view, hapticsEnabled)
                                                }
                                            }

                                            // Check swap with next item
                                            if (currentIdx < displayGroups.lastIndex && dragOffsetY > 0f) {
                                                val nextKey = displayGroups[currentIdx + 1].id
                                                val nextInfo = listState.layoutInfo.visibleItemsInfo
                                                    .firstOrNull { it.key == nextKey }
                                                if (nextInfo != null && draggedCenterY > nextInfo.offset + nextInfo.size / 2f) {
                                                    val item = displayGroups.removeAt(currentIdx)
                                                    displayGroups.add(currentIdx + 1, item)
                                                    dragOffsetY -= nextInfo.size + 16f
                                                    SomouHaptics.keyPress(view, hapticsEnabled)
                                                }
                                            }
                                        }
                                    )
                                }
                        ) {
                            CartGroupCard(
                                group = group,
                                expanded = uiState.expandedGroupId == group.id,
                                isActiveTarget = activeTargetKey != null && group.groupKey == activeTargetKey,
                                isDragging = isDragging,
                                hapticsEnabled = hapticsEnabled,
                                onToggleExpand = { onToggleGroupExpanded(group.id) },
                                onAddMore = { onAddMoreToGroup(group) },
                                onIncrementGroupUnit = { onIncrementGroupUnit(group) },
                                onDecrementGroupUnit = { onDecrementGroupUnit(group) },
                                onIncrementItem = onIncrementItem,
                                onDecrementItem = onDecrementItem,
                                onToggleFixedPrice = { isFixed -> onToggleGroupFixedPrice(group, isFixed) },
                                onEditItem = { editingItem = it },
                                onRenameGroup = { renamingGroup = group },
                                onRemoveGroup = { onRemoveGroup(group) }
                            )
                        }
                    }
                }
            }

            // Bottom Thumb-Zone Dock: Name bar + Tactile Keypad
            Surface(
                color = colors.surface,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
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
