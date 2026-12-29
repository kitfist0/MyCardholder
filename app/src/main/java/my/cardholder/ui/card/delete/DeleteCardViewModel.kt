package my.cardholder.ui.card.delete

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import my.cardholder.data.CardRepository
import my.cardholder.ui.base.BaseViewModel
import my.cardholder.ui.navigation.CardListRoute
import my.cardholder.ui.navigation.DeleteCardRoute
import my.cardholder.ui.navigation.requireArgument

@HiltViewModel
class DeleteCardViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val cardRepository: CardRepository,
) : BaseViewModel() {

    private val cardId = savedStateHandle.requireArgument(DeleteCardRoute::cardId)

    private val _state = MutableStateFlow(
        DeleteCardState(cardName = "")
    )
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            cardRepository.getCardAndCategory(cardId).first()?.let { cardAndCategory ->
                _state.value = DeleteCardState(cardName = cardAndCategory.card.name)
            }
        }
    }

    fun onDeleteConfirmationButtonClicked() {
        viewModelScope.launch {
            cardRepository.deleteCard(cardId)
            navigate(CardListRoute, popUpTo = CardListRoute::class)
        }
    }
}
