package my.cardholder.ui.card.display

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import my.cardholder.R
import my.cardholder.data.CardRepository
import my.cardholder.data.SettingsRepository
import my.cardholder.data.model.Card.Companion.getColorInt
import my.cardholder.shortcut.CardShortcutManager
import my.cardholder.ui.base.BaseViewModel
import my.cardholder.ui.navigation.CardCommentRoute
import my.cardholder.ui.navigation.CardContentRoute
import my.cardholder.ui.navigation.CardDisplayRoute
import my.cardholder.ui.navigation.CardEditRoute
import my.cardholder.ui.navigation.CardZoomRoute
import my.cardholder.ui.navigation.DeleteCardRoute
import my.cardholder.ui.navigation.argument
import my.cardholder.ui.navigation.requireArgument
import my.cardholder.util.Text

@HiltViewModel
class CardDisplayViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val cardRepository: CardRepository,
    private val cardShortcutManager: CardShortcutManager,
    private val settingsRepository: SettingsRepository,
) : BaseViewModel() {

    private companion object {
        const val ZOOM_EXPLANATION_ACTION_CODE = 1
        const val CARD_EDIT_OPENED_KEY = "card_edit_opened"
    }

    private val cardId = savedStateHandle.requireArgument(CardDisplayRoute::cardId)

    private val _state = MutableStateFlow<CardDisplayState>(CardDisplayState.Loading)
    val state = _state.asStateFlow()

    init {
        // Only once: the saved flag keeps it from opening again on the way back from editing
        // after the app process is recreated
        if (savedStateHandle.argument(CardDisplayRoute::openCardEdit, false) && savedStateHandle.get<Boolean>(CARD_EDIT_OPENED_KEY) != true) {
            savedStateHandle[CARD_EDIT_OPENED_KEY] = true
            navigate(CardEditRoute(cardId))
        }
        cardRepository.getCardAndCategory(cardId)
            .onEach { cardAndCategory ->
                if (cardAndCategory == null) {
                    // E.g. opened from a shortcut or widget after the card was deleted by cloud sync.
                    // A card deleted while it's shown is left as is: its delete dialog navigates away itself.
                    if (_state.value is CardDisplayState.Loading) {
                        showToast(Text.Resource(R.string.shortcut_card_removed_message))
                        navigateUp()
                    }
                    return@onEach
                }
                val card = cardAndCategory.card
                _state.value = CardDisplayState.Success(
                    barcodeFile = card.barcodeFile,
                    cardCategory = cardAndCategory.category?.name.orEmpty(),
                    cardLogo = card.logo,
                    cardName = card.name,
                    cardContent = card.content,
                    cardComment = card.comment.orEmpty(),
                    cardColor = card.getColorInt(),
                )
            }
            .launchIn(viewModelScope)

        viewModelScope.launch {
            if (settingsRepository.explanationAboutBarcodeZoomIsRequired.first()) {
                showOkSnack(
                    ZOOM_EXPLANATION_ACTION_CODE,
                    Text.Resource(R.string.card_display_explanation_message)
                )
            }
        }
    }

    override fun onOkSnackButtonClicked(actionCode: Int) {
        viewModelScope.launch {
            if (actionCode == ZOOM_EXPLANATION_ACTION_CODE) {
                settingsRepository.disableExplanationAboutBarcodeZoom()
            }
        }
    }

    fun onBarcodeImageClicked() {
        navigate(CardZoomRoute(cardId))
    }

    fun onShareButtonClicked() {
        (state.value as? CardDisplayState.Success)?.let {
            startActivityToShare(it.cardContent)
        }
    }

    fun onShortcutButtonClicked() {
        requestPinShortcut()
    }

    fun onDeleteButtonClicked() {
        navigate(DeleteCardRoute(cardId))
    }

    fun onCardContentLongClicked() {
        navigate(CardContentRoute(cardId))
    }

    fun onCardCommentLongClicked() {
        navigate(CardCommentRoute(cardId))
    }

    fun onEditFabClicked() {
        if (state.value is CardDisplayState.Success) {
            navigate(CardEditRoute(cardId))
        }
    }

    private fun requestPinShortcut() {
        viewModelScope.launch {
            val card = cardRepository.getCard(cardId) ?: return@launch
            if (!cardShortcutManager.requestPinShortcut(card)) {
                showSnack(Text.Resource(R.string.card_display_shortcut_not_supported_message))
            }
        }
    }
}
