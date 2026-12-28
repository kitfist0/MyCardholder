package my.cardholder.ui.card.list

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.launch
import my.cardholder.data.CardRepository
import my.cardholder.data.SettingsRepository
import my.cardholder.ui.base.BaseViewModel
import javax.inject.Inject

@HiltViewModel
class CardListViewModel @Inject constructor(
    private val cardRepository: CardRepository,
    settingsRepository: SettingsRepository,
) : BaseViewModel() {

    private val _state = MutableStateFlow<CardListState>(CardListState.Loading)
    val state = _state.asStateFlow()

    init {
        cardRepository.cardsAndCategories
            .combine(settingsRepository.numOfColumns) { cardsAndCategories, numOfColumns ->
                _state.value = if (cardsAndCategories.isNotEmpty()) {
                    CardListState.Success(
                        cardsAndCategories = cardsAndCategories,
                        spanCount = numOfColumns.intValue,
                    )
                } else {
                    CardListState.Empty
                }
            }
            .launchIn(viewModelScope)
    }

    /** Moves the card while it is dragged; its new position is saved when it is dropped */
    fun onCardMoved(fromIndex: Int, toIndex: Int) {
        val currentState = _state.value as? CardListState.Success ?: return
        val cards = currentState.cardsAndCategories
        if (fromIndex !in cards.indices || toIndex !in cards.indices || fromIndex == toIndex) {
            return
        }
        _state.value = currentState.copy(
            cardsAndCategories = cards.toMutableList().apply { add(toIndex, removeAt(fromIndex)) }
        )
    }

    fun onCardDropped() {
        val currentState = _state.value as? CardListState.Success ?: return
        viewModelScope.launch {
            cardRepository.updateCardPositions(currentState.cardsAndCategories.map { it.card })
        }
    }

    fun onCardClicked(cardId: Long) {
        navigate(CardListFragmentDirections.fromCardListToCardDisplay(cardId))
    }

    fun onImportCardsFabClicked() {
        navigate(CardListFragmentDirections.fromCardListToCardBackup(showOnlyImportButtons = true))
    }

    fun onSearchFabClicked() {
        navigate(CardListFragmentDirections.fromCardListToCardSearch())
    }
}
