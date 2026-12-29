package my.cardholder.ui.card.content

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import my.cardholder.R
import my.cardholder.data.CardRepository
import my.cardholder.ui.base.BaseViewModel
import my.cardholder.ui.navigation.CardContentRoute
import my.cardholder.ui.navigation.requireArgument
import my.cardholder.util.Text

@HiltViewModel
class CardContentViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val cardRepository: CardRepository,
) : BaseViewModel() {

    private val cardId = savedStateHandle.requireArgument(CardContentRoute::cardId)

    /** Null until the content is loaded, so leaving the screen before that keeps the content */
    private var contentText: String? = null

    private val _state = MutableStateFlow<CardContentState>(CardContentState.Loading)
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val cardContent = cardRepository.getCardAndCategory(cardId).first()?.card?.content.orEmpty()
            contentText = cardContent
            _state.value = CardContentState.Success(cardContent)
        }
    }

    fun onBackPressed() {
        updateCardContentAndNavigateUp()
    }

    fun onCardContentTextChanged(changedCardContent: String) {
        if (_state.value is CardContentState.Success) {
            contentText = changedCardContent
        }
    }

    fun onOkFabClicked() {
        updateCardContentAndNavigateUp()
    }

    private fun updateCardContentAndNavigateUp() {
        val cardContent = contentText?.trim()
        when {
            cardContent == null -> navigateUp()
            // The barcode is made of the content, so it cannot be empty
            cardContent.isEmpty() -> showSnack(Text.Resource(R.string.card_content_empty_text_error_message))
            else -> viewModelScope.launch {
                cardRepository.updateCardContent(cardId, cardContent)
                navigateUp()
            }
        }
    }
}
