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

    private val _events = MutableSharedFlow<CartEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<CartEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            shoppingRepository.ensureActiveTrip()
        }
    }

    val uiState: StateFlow<CartUiState> = combine(
        shoppingRepository.observeActiveItems(),
        inputState,
        undoStack
    ) { items, input, stack ->
        val groups = CartGrouper.groupItems(items)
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

    fun onSetQuantity(qty: Int) {
        inputState.update { state ->
            state.copy(quantity = qty.coerceIn(1, 999))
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
     * Path 1 from business rules: tap "Adicionar mais" on a group card,
     * pre-filling the name clearly and resetting price/qty so the user just types the price.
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
     * Per business rule 4: after summing a named item, the name stays filled and visible.
     */
    fun onSubmitItem() {
        val current = inputState.value
        if (current.priceCents <= 0L) return

        val cleanedName = NameNormalizer.cleanDisplayName(current.nameInput)
        val price = current.priceCents
        val qty = current.quantity

        // Reset price & quantity immediately for snappy rapid entry; keep name intact (rule 4).
        inputState.update { state ->
            state.copy(
                priceCents = 0L,
                quantity = 1,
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
                "Somado: ${saved.quantity}× $label"
            } else {
                "Somado: $label (${CurrencyFormatter.formatCents(saved.unitPriceCents)})"
            }
            pushUndo(UndoAction.ItemAdded(itemId = saved.id, message = msg))
            _events.emit(CartEvent.ItemAddedFeedback)
            _events.emit(CartEvent.ShowUndoSnackbar(msg))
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
            val displayNew = NameNormalizer.cleanDisplayName(newName) ?: CartGrouper.UNNAMED_LABEL
            val msg = "Grupo renomeado para $displayNew"
            pushUndo(UndoAction.GroupRenamed(previousItems = previousItems, message = msg))
            // Keep active input synchronized if the user was summing into this group.
            val currentInputKey = NameNormalizer.toGroupKey(inputState.value.nameInput)
            if (currentInputKey == oldKey) {
                inputState.update { it.copy(nameInput = NameNormalizer.cleanDisplayName(newName).orEmpty()) }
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
            val msg = "Feira limpa (${removedItems.size} lançamentos)"
            pushUndo(UndoAction.ItemsRemoved(removedItems = removedItems, message = msg))
            _events.emit(CartEvent.ShowUndoSnackbar(msg))
        }
    }

    fun onStartNewTrip() {
        viewModelScope.launch {
            val (archivedTripId, newTripId) = shoppingRepository.startNewTrip()
            inputState.update {
                CartInputState()
            }
            if (archivedTripId != null) {
                val msg = "Feira salva no histórico"
                pushUndo(
                    UndoAction.TripArchived(
                        archivedTripId = archivedTripId,
                        newTripId = newTripId,
                        message = msg
                    )
                )
                _events.emit(CartEvent.ShowUndoSnackbar(msg))
            } else {
                _events.emit(CartEvent.ShowInfoSnackbar("Nova feira pronta"))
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
                is UndoAction.ItemAdded -> {
                    shoppingRepository.deleteItem(last.itemId)
                }
                is UndoAction.ItemEdited -> {
                    shoppingRepository.restoreItem(last.previousItem)
                }
                is UndoAction.ItemsRemoved -> {
                    shoppingRepository.restoreItems(last.removedItems)
                }
                is UndoAction.GroupRenamed -> {
                    shoppingRepository.restoreItems(last.previousItems)
                }
                is UndoAction.TripArchived -> {
                    shoppingRepository.undoStartNewTrip(last.archivedTripId, last.newTripId)
                }
            }
        }
    }

    private fun pushUndo(action: UndoAction) {
        undoStack.update { current ->
            // Retain up to 20 recent undoable actions for rock-solid safety without unbounded growth.
            (current + action).takeLast(20)
        }
    }
}
