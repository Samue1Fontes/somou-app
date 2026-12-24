package com.somou.app.ui.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.somou.app.domain.model.CartGroup
import com.somou.app.domain.model.CartItem
import com.somou.app.domain.model.UndoAction
import com.somou.app.domain.repository.ShoppingRepository
import com.somou.app.domain.util.CartGrouper
import com.somou.app.domain.util.CurrencyFormatter
import com.somou.app.domain.util.NameNormalizer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class CartInputState(
    val priceCents: Long = 0L,
    val quantity: Int = 1,
    val nameInput: String = "",
    val expandedGroupId: String? = null,
    val isNameEditorVisible: Boolean = false
)

@Immutable
data class CartUiState(
    val groups: List<CartGroup> = emptyList(),
    val totalCents: Long = 0L,
    val totalUnits: Int = 0,
    val recentNames: List<String> = emptyList(),
    val similarSuggestions: List<String> = emptyList(),
    val priceCents: Long = 0L,
    val quantity: Int = 1,
    val nameInput: String = "",
    val targetGroupDisplayName: String? = null,
    val targetGroupExists: Boolean = false,
    val expandedGroupId: String? = null,
    val isNameEditorVisible: Boolean = false,
    val canUndo: Boolean = false
) {
    val canSubmit: Boolean
        get() = priceCents > 0L

    val pendingSubtotalCents: Long
        get() = priceCents * quantity

    val isCartEmpty: Boolean
        get() = groups.isEmpty()
}

sealed interface CartEvent {
    data class ShowUndoSnackbar(val message: String) : CartEvent
    data class ShowInfoSnackbar(val message: String) : CartEvent
    data object ItemAddedFeedback : CartEvent
}

@HiltViewModel
class CartViewModel @Inject constructor(
    private val shoppingRepository: ShoppingRepository
) : ViewModel() {

    private val inputState = MutableStateFlow(CartInputState())
    private val undoStack = MutableStateFlow<List<UndoAction>>(emptyList())
    private var lastZeroNudgeAtMs: Long = 0L

    private val _events = MutableSharedFlow<CartEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<CartEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            shoppingRepository.ensureActiveTrip()
        }
    }

    val uiState: StateFlow<CartUiState> = combine(
        shoppingRepository.observeActiveItems(),
        shoppingRepository.observeActiveGroupPreferences(),
        inputState,
        undoStack
    ) { items, groupPrefs, input, stack ->
        val groups = CartGrouper.groupItems(items, groupPrefs)
        val totalCents = items.sumOf { it.subtotalCents }
        val totalUnits = items.sumOf { it.quantity }
        val recentNames = CartGrouper.recentGroupNames(groups)

        val cleanedInputName = NameNormalizer.cleanDisplayName(input.nameInput)
        val inputGroupKey = NameNormalizer.toGroupKey(cleanedInputName)
        val matchingGroup = if (inputGroupKey != null) {
            groups.firstOrNull { it.groupKey == inputGroupKey }
        } else {
            null
        }

        val suggestions = if (cleanedInputName != null) {
            NameNormalizer.suggestSimilar(
                query = cleanedInputName,
                existingNames = recentNames
            )
        } else {
            emptyList()
        }

        CartUiState(
            groups = groups,
            totalCents = totalCents,
            totalUnits = totalUnits,
            recentNames = recentNames,
            similarSuggestions = suggestions,
            priceCents = input.priceCents,
            quantity = input.quantity,
            nameInput = input.nameInput,
            targetGroupDisplayName = matchingGroup?.displayName ?: cleanedInputName,
            targetGroupExists = matchingGroup != null,
            expandedGroupId = input.expandedGroupId?.takeIf { id -> groups.any { it.id == id } },
            isNameEditorVisible = input.isNameEditorVisible,
            canUndo = stack.isNotEmpty()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CartUiState()
    )

    fun onDigitPressed(digit: Int) {
        inputState.update { state ->
            state.copy(priceCents = CurrencyFormatter.appendDigit(state.priceCents, digit))
        }
    }

    fun onDoubleZeroPressed() {
        inputState.update { state ->
            state.copy(priceCents = CurrencyFormatter.appendDoubleZero(state.priceCents))
        }
    }

    fun onBackspacePressed() {
        inputState.update { state ->
            state.copy(priceCents = CurrencyFormatter.removeLastDigit(state.priceCents))
        }
    }

    fun onClearPricePressed() {
        inputState.update { state ->
            state.copy(priceCents = 0L, quantity = 1)
        }
    }

    fun onIncrementQuantity() {
        inputState.update { state ->
            state.copy(quantity = (state.quantity + 1).coerceAtMost(999))
        }
    }

    fun onDecrementQuantity() {
        inputState.update { state ->
            state.copy(quantity = (state.quantity - 1).coerceAtLeast(1))
        }
    }

    fun onNameChanged(name: String) {
        inputState.update { state ->
            state.copy(nameInput = name.take(40))
        }
    }

    fun onSelectName(name: String) {
        inputState.update { state ->
            state.copy(
                nameInput = name,
                isNameEditorVisible = false
            )
        }
    }

    fun onClearName() {
        inputState.update { state ->
            state.copy(nameInput = "", isNameEditorVisible = false)
        }
    }

    fun onToggleNameEditor(visible: Boolean) {
        inputState.update { state ->
            state.copy(isNameEditorVisible = visible)
        }
    }

    fun onToggleGroupExpanded(groupId: String) {
        inputState.update { state ->
            state.copy(
                expandedGroupId = if (state.expandedGroupId == groupId) null else groupId
            )
        }
    }

    /**
     * Used for variable-price groups (e.g., Frango) — pre-fills the name so the user just types
     * the price of the next piece and taps Adicionar.
     */
    fun onAddMoreToGroup(group: CartGroup) {
        if (!group.isNamed) return
        inputState.update { state ->
            state.copy(
                nameInput = group.displayName,
                priceCents = 0L,
                quantity = 1,
                isNameEditorVisible = false
            )
        }
    }

    /**
     * Adds the current price × quantity to the cart.
     * Automatically clears the selected group name so the next unrelated product
     * never lands inside the previous group by mistake.
     */
    fun onSubmitItem() {
        val current = inputState.value
        if (current.priceCents <= 0L) {
            val now = System.currentTimeMillis()
            if (now - lastZeroNudgeAtMs >= 1_800L) {
                lastZeroNudgeAtMs = now
                viewModelScope.launch {
                    _events.emit(CartEvent.ShowInfoSnackbar("Digite um valor primeiro"))
                }
            }
            return
        }

        val cleanedName = NameNormalizer.cleanDisplayName(current.nameInput)
        val price = current.priceCents
        val qty = current.quantity

        // Reset price, quantity AND name (deselect group automatically after adding!)
        inputState.update { state ->
            state.copy(
                priceCents = 0L,
                quantity = 1,
                nameInput = "",
                isNameEditorVisible = false
            )
        }

        viewModelScope.launch {
            val saved = shoppingRepository.addItem(
                unitPriceCents = price,
                quantity = qty,
                rawName = cleanedName
            )
            val label = saved.rawName ?: CartGrouper.UNNAMED_LABEL
            val msg = if (saved.quantity > 1) {
                "Adicionado: ${saved.quantity}× $label"
            } else {
                "Adicionado: $label (${CurrencyFormatter.formatCents(saved.unitPriceCents)})"
            }
            pushUndo(UndoAction.ItemAdded(itemId = saved.id, message = msg))
            _events.emit(CartEvent.ItemAddedFeedback)
            _events.emit(CartEvent.ShowUndoSnackbar(msg))
        }
    }

    /**
     * iFood-style "+1" directly on a fixed-price group card.
     * Increments the representative entry's quantity without retyping the price.
     */
    fun onIncrementGroupUnit(group: CartGroup) {
        val targetItem = group.items.lastOrNull() ?: return
        onIncrementItemQuantity(targetItem)
    }

    /**
     * iFood-style "-1 / trash" directly on a fixed-price group card.
     * Decrements quantity or removes the entry (with undo!) when quantity is 1.
     */
    fun onDecrementGroupUnit(group: CartGroup) {
        val targetItem = group.items.lastOrNull() ?: return
        onDecrementItemQuantity(targetItem)
    }

    fun onIncrementItemQuantity(item: CartItem) {
        if (item.quantity >= 999) return
        viewModelScope.launch {
            val previous = shoppingRepository.updateItem(
                itemId = item.id,
                unitPriceCents = item.unitPriceCents,
                quantity = item.quantity + 1,
                rawName = item.rawName
            ) ?: return@launch
            pushUndo(UndoAction.ItemEdited(previousItem = previous, message = "Quantidade ajustada"))
        }
    }

    fun onDecrementItemQuantity(item: CartItem) {
        if (item.quantity <= 1) {
            onRemoveItem(item)
            return
        }
        viewModelScope.launch {
            val previous = shoppingRepository.updateItem(
                itemId = item.id,
                unitPriceCents = item.unitPriceCents,
                quantity = item.quantity - 1,
                rawName = item.rawName
            ) ?: return@launch
            pushUndo(UndoAction.ItemEdited(previousItem = previous, message = "Quantidade ajustada"))
        }
    }

    /**
     * Toggles whether a group uses Fixed price (quick iFood +1/-1 stepper)
     * or Variable price (tapping adds a new price entry, e.g., Frango).
     */
    fun onToggleGroupFixedPrice(group: CartGroup, isFixedPrice: Boolean) {
        val prefKey = CartGrouper.prefKeyFor(group)
        viewModelScope.launch {
            shoppingRepository.setGroupFixedPrice(prefKey, isFixedPrice)
            val label = if (isFixedPrice) {
                "\"${group.displayName}\": mesmo preço"
            } else {
                "\"${group.displayName}\": preços diferentes"
            }
            _events.emit(CartEvent.ShowInfoSnackbar(label))
        }
    }

    /**
     * Persists a user-defined group order after a long-press drag & drop.
     */
    fun onReorderGroups(orderedGroups: List<CartGroup>) {
        val prefKeys = orderedGroups.map(CartGrouper::prefKeyFor)
        viewModelScope.launch {
            shoppingRepository.saveGroupOrder(prefKeys)
        }
    }

    fun onUpdateItem(item: CartItem, newPriceCents: Long, newQuantity: Int, newName: String?) {
        if (newPriceCents <= 0L) return
        viewModelScope.launch {
            val previous = shoppingRepository.updateItem(
                itemId = item.id,
                unitPriceCents = newPriceCents,
                quantity = newQuantity,
                rawName = newName
            ) ?: return@launch
            val msg = "Item atualizado"
            pushUndo(UndoAction.ItemEdited(previousItem = previous, message = msg))
            _events.emit(CartEvent.ShowUndoSnackbar(msg))
        }
    }

    fun onRenameGroup(group: CartGroup, newName: String?) {
        val oldKey = group.groupKey ?: return
        viewModelScope.launch {
            val previousItems = shoppingRepository.renameGroup(oldKey, newName)
            if (previousItems.isEmpty()) return@launch
            val cleanedDisplay = NameNormalizer.cleanDisplayName(newName)
            val displayNew = cleanedDisplay ?: CartGrouper.UNNAMED_LABEL
            val newKey = NameNormalizer.toGroupKey(cleanedDisplay)
            val msg = "Renomeado para $displayNew"
            pushUndo(UndoAction.GroupRenamed(previousItems = previousItems, message = msg))
            inputState.update { state ->
                val currentInputKey = NameNormalizer.toGroupKey(state.nameInput)
                state.copy(
                    nameInput = if (currentInputKey == oldKey) cleanedDisplay.orEmpty() else state.nameInput,
                    expandedGroupId = if (state.expandedGroupId == "group_$oldKey" && newKey != null) {
                        "group_$newKey"
                    } else {
                        state.expandedGroupId
                    }
                )
            }
            _events.emit(CartEvent.ShowUndoSnackbar(msg))
        }
    }

    fun onRemoveItem(item: CartItem) {
        viewModelScope.launch {
            val removed = shoppingRepository.deleteItem(item.id) ?: return@launch
            val label = removed.rawName ?: CartGrouper.UNNAMED_LABEL
            val msg = "Removido: $label (${CurrencyFormatter.formatCents(removed.subtotalCents)})"
            pushUndo(UndoAction.ItemsRemoved(removedItems = listOf(removed), message = msg))
            _events.emit(CartEvent.ShowUndoSnackbar(msg))
        }
    }

    fun onRemoveGroup(group: CartGroup) {
        viewModelScope.launch {
            val removedItems = if (group.groupKey != null) {
                shoppingRepository.deleteGroup(group.groupKey)
            } else {
                group.items.mapNotNull { shoppingRepository.deleteItem(it.id) }
            }
            if (removedItems.isEmpty()) return@launch

            val msg = if (group.isNamed) {
                "Grupo \"${group.displayName}\" removido"
            } else {
                "Item sem nome removido"
            }
            pushUndo(UndoAction.ItemsRemoved(removedItems = removedItems, message = msg))
            _events.emit(CartEvent.ShowUndoSnackbar(msg))
        }
    }

    fun onClearCart() {
        viewModelScope.launch {
            val removedItems = shoppingRepository.clearActiveCart()
            if (removedItems.isEmpty()) return@launch
            inputState.update {
                it.copy(
                    priceCents = 0L,
                    quantity = 1,
                    nameInput = "",
                    expandedGroupId = null,
                    isNameEditorVisible = false
                )
            }
            val msg = "Lista limpa (${removedItems.size} ${if (removedItems.size == 1) "item" else "itens"})"
            pushUndo(UndoAction.ItemsRemoved(removedItems = removedItems, message = msg))
            _events.emit(CartEvent.ShowUndoSnackbar(msg))
        }
    }

    fun onStartNewTrip() {
        viewModelScope.launch {
            val (archivedTripId, newTripId) = shoppingRepository.startNewTrip()
            inputState.update { CartInputState() }
            if (archivedTripId != null) {
                val msg = "Lista salva no histórico"
                pushUndo(
                    UndoAction.TripArchived(
                        archivedTripId = archivedTripId,
                        newTripId = newTripId,
                        message = msg
                    )
                )
                _events.emit(CartEvent.ShowUndoSnackbar(msg))
            } else {
                _events.emit(CartEvent.ShowInfoSnackbar("Nova lista pronta"))
            }
        }
    }

    fun onUndoLastAction() {
        val stack = undoStack.value
        if (stack.isEmpty()) return
        val last = stack.last()
        undoStack.update { it.dropLast(1) }

        viewModelScope.launch {
            when (last) {
                is UndoAction.ItemAdded -> shoppingRepository.deleteItem(last.itemId)
                is UndoAction.ItemEdited -> shoppingRepository.restoreItem(last.previousItem)
                is UndoAction.ItemsRemoved -> shoppingRepository.restoreItems(last.removedItems)
                is UndoAction.GroupRenamed -> shoppingRepository.restoreItems(last.previousItems)
                is UndoAction.TripArchived -> shoppingRepository.undoStartNewTrip(
                    last.archivedTripId,
                    last.newTripId
                )
            }
        }
    }

    private fun pushUndo(action: UndoAction) {
        undoStack.update { current ->
            (current + action).takeLast(20)
        }
    }
}
