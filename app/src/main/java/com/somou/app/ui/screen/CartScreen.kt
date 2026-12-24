package com.somou.app.ui.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.somou.app.domain.model.CartGroup
import com.somou.app.domain.model.CartItem
import com.somou.app.domain.util.CurrencyFormatter
import com.somou.app.domain.util.NameNormalizer
import com.somou.app.ui.components.CartGroupCard
import com.somou.app.ui.components.ConfirmActionDialog
import com.somou.app.ui.components.EditItemDialog
import com.somou.app.ui.components.HelpSheet
import com.somou.app.ui.components.NameBar
import com.somou.app.ui.components.NumpadPanel
import com.somou.app.ui.components.PrivacySheet
import com.somou.app.ui.components.RenameGroupDialog
import com.somou.app.ui.components.SomouWordmark
import com.somou.app.ui.theme.HeroTotalTextStyle
import com.somou.app.ui.theme.SomouThemeTokens
import com.somou.app.ui.util.SomouHaptics
import com.somou.app.ui.viewmodel.CartEvent
import com.somou.app.ui.viewmodel.CartUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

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
    val density = LocalDensity.current
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()

    var showOverflowMenu by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<CartItem?>(null) }
    var renamingGroup by remember { mutableStateOf<CartGroup?>(null) }
    var showNewTripDialog by remember { mutableStateOf(false) }
    var showClearCartDialog by remember { mutableStateOf(false) }
    var showHelpSheet by remember { mutableStateOf(false) }
    var showPrivacySheet by remember { mutableStateOf(false) }

    val displayGroups = remember { mutableStateListOf<CartGroup>() }
    var draggedGroupId by remember { mutableStateOf<String?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var highlightedGroupId by remember { mutableStateOf<String?>(null) }
    var pendingScrollGroupId by remember { mutableStateOf<String?>(null) }
    val spacingPx = with(density) { 8.dp.toPx() }
    val totalScale = remember { Animatable(1f) }

    LaunchedEffect(uiState.groups, draggedGroupId) {
        if (draggedGroupId == null) {
            displayGroups.clear()
            displayGroups.addAll(uiState.groups)
        }
    }

    // Soft tactile pulse on Total card whenever total changes
    LaunchedEffect(uiState.totalCents) {
        if (uiState.totalCents > 0L) {
            totalScale.snapTo(1.035f)
            totalScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    // Smoothly follow newly added item to its position (index 0 for new stack items!)
    LaunchedEffect(uiState.groups, pendingScrollGroupId) {
        val targetId = pendingScrollGroupId ?: return@LaunchedEffect
        val idx = uiState.groups.indexOfFirst { it.id == targetId }
        if (idx >= 0) {
            pendingScrollGroupId = null
            highlightedGroupId = targetId
            listState.animateScrollToItem(idx)
            delay(650L)
            if (highlightedGroupId == targetId) {
                highlightedGroupId = null
            }
        }
    }

    val activeTargetKey = remember(uiState.nameInput) {
        NameNormalizer.toGroupKey(uiState.nameInput)
    }

    // Minimal toast policy: Snackbars appear ONLY for critical destructive/archive actions with Undo.
    LaunchedEffect(events) {
        var dismissJob: kotlinx.coroutines.Job? = null
        events.collect { event ->
            when (event) {
                is CartEvent.ShowUndoSnackbar -> {
                    dismissJob?.cancel()
                    snackbarHostState.currentSnackbarData?.dismiss()
                    dismissJob = launch {
                        delay(2_600L)
                        snackbarHostState.currentSnackbarData?.dismiss()
                    }
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = "Desfazer",
                        duration = SnackbarDuration.Indefinite
                    )
                    dismissJob?.cancel()
                    if (result == SnackbarResult.ActionPerformed) {
                        onUndo()
                    }
                }
                is CartEvent.ItemAdded -> {
                    pendingScrollGroupId = event.targetGroupId
                }
            }
        }
    }

    Scaffold(
        containerColor = colors.background,
        // Disable default Scaffold window insets so status/navigation padding is applied EXACTLY once.
        // This anchors the keypad flush to the bottom edge like a native phone calculator!
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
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
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Clean single top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 6.dp, top = 4.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SomouWordmark(fontSize = 24.sp)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onOpenHistory) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = "Histórico",
                            tint = colors.textPrimary
                        )
                    }
                    IconButton(
                        onClick = {
                            SomouHaptics.keyPress(view, hapticsEnabled)
                            showClearCartDialog = true
                        },
                        enabled = !uiState.isCartEmpty
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Limpar lista",
                            tint = if (uiState.isCartEmpty) {
                                colors.textSecondary.copy(alpha = 0.38f)
                            } else {
                                colors.danger
                            }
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
                            contentDescription = if (isDarkTheme) "Modo claro" else "Modo escuro",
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
                                text = { Text("Nova lista", color = colors.textPrimary) },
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
                                text = { Text("Ajuda", color = colors.textPrimary) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                        contentDescription = null,
                                        tint = colors.textSecondary
                                    )
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    showHelpSheet = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Política de Privacidade", color = colors.textPrimary) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = colors.textSecondary
                                    )
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    showPrivacySheet = true
                                }
                            )
                        }
                    }
                }
            }

            // Compact, symmetric Total card at the top (NO Desfazer clutter here!)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TOTAL",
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
                                style = HeroTotalTextStyle.copy(fontSize = 32.sp, lineHeight = 36.sp),
                                color = colors.textPrimary,
                                maxLines = 1,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = totalScale.value
                                    scaleY = totalScale.value
                                }
                            )
                        }
                        Text(
                            text = "Valor estimado",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }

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
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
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
                            modifier = Modifier.size(42.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Sua lista está vazia",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "1. Digite o valor abaixo  •  2. Toque em Adicionar\nNome é opcional. Segure um item para reordenar.",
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
                                .animateItem(
                                    placementSpec = spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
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

                                            if (currentIdx > 0 && dragOffsetY < 0f) {
                                                val prevKey = displayGroups[currentIdx - 1].id
                                                val prevInfo = listState.layoutInfo.visibleItemsInfo
                                                    .firstOrNull { it.key == prevKey }
                                                if (prevInfo != null && draggedCenterY < prevInfo.offset + prevInfo.size / 2f) {
                                                    val item = displayGroups.removeAt(currentIdx)
                                                    displayGroups.add(currentIdx - 1, item)
                                                    dragOffsetY += prevInfo.size + spacingPx
                                                    SomouHaptics.keyPress(view, hapticsEnabled)
                                                }
                                            }

                                            if (currentIdx < displayGroups.lastIndex && dragOffsetY > 0f) {
                                                val nextKey = displayGroups[currentIdx + 1].id
                                                val nextInfo = listState.layoutInfo.visibleItemsInfo
                                                    .firstOrNull { it.key == nextKey }
                                                if (nextInfo != null && draggedCenterY > nextInfo.offset + nextInfo.size / 2f) {
                                                    val item = displayGroups.removeAt(currentIdx)
                                                    displayGroups.add(currentIdx + 1, item)
                                                    dragOffsetY -= nextInfo.size + spacingPx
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
                                isHighlighted = highlightedGroupId == group.id,
                                isDragging = isDragging,
                                hapticsEnabled = hapticsEnabled,
                                onToggleExpand = { onToggleGroupExpanded(group.id) },
                                onAddMore = { onAddMoreToGroup(group) },
                                onIncrementGroupUnit = { onIncrementGroupUnit(group) },
                                onDecrementGroupUnit = { onDecrementGroupUnit(group) },
                                onIncrementItem = onIncrementItem,
                                onDecrementItem = onDecrementItem,
                                onEditItem = { editingItem = it },
                                onRenameGroup = { renamingGroup = group },
                                onRemoveGroup = { onRemoveGroup(group) }
                            )
                        }
                    }
                }
            }

            // Keypad dock flush against the bottom navigation bar (like a native calculator!)
            Surface(
                color = colors.surface,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 10.dp)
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
            title = "Iniciar nova lista?",
            message = "A lista atual (${CurrencyFormatter.formatCents(uiState.totalCents)}) será salva no histórico e você começará uma nova zerada.",
            confirmLabel = "Nova lista",
            onDismiss = { showNewTripDialog = false },
            onConfirm = {
                showNewTripDialog = false
                onStartNewTrip()
            }
        )
    }

    if (showClearCartDialog) {
        ConfirmActionDialog(
            title = "Limpar lista atual?",
            message = "Todos os itens serão removidos. Você pode desfazer logo em seguida.",
            confirmLabel = "Limpar",
            isDestructive = true,
            onDismiss = { showClearCartDialog = false },
            onConfirm = {
                showClearCartDialog = false
                onClearCart()
            }
        )
    }

    if (showHelpSheet) {
        HelpSheet(onDismiss = { showHelpSheet = false })
    }

    if (showPrivacySheet) {
        PrivacySheet(onDismiss = { showPrivacySheet = false })
    }
}
