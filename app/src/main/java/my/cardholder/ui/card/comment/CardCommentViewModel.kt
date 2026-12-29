package my.cardholder.ui.card.comment

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import my.cardholder.data.CardRepository
import my.cardholder.ui.base.BaseViewModel
import my.cardholder.ui.navigation.CardCommentRoute
import my.cardholder.ui.navigation.requireArgument

@HiltViewModel
class CardCommentViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val cardRepository: CardRepository,
) : BaseViewModel() {

    private val cardId = savedStateHandle.requireArgument(CardCommentRoute::cardId)

    /** Null until the comment is loaded, so leaving the screen before that keeps the comment */
    private var commentText: String? = null

    private val _state = MutableStateFlow<CardCommentState>(CardCommentState.Loading)
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val cardComment = cardRepository.getCardAndCategory(cardId).first()?.card?.comment.orEmpty()
            commentText = cardComment
            _state.value = CardCommentState.Success(cardComment)
        }
    }

    fun onBackPressed() {
        updateCardCommentAndNavigateUp()
    }

    fun onCardCommentTextChanged(changedCardComment: String) {
        if (_state.value is CardCommentState.Success) {
            commentText = changedCardComment
        }
    }

    fun onOkFabClicked() {
        updateCardCommentAndNavigateUp()
    }

    private fun updateCardCommentAndNavigateUp() {
        val cardComment = commentText?.trim()
        viewModelScope.launch {
            if (cardComment != null) {
                // An empty comment is no comment, so a card without one is left unchanged
                cardRepository.updateCardComment(cardId, cardComment.ifEmpty { null })
            }
            navigateUp()
        }
    }
}
