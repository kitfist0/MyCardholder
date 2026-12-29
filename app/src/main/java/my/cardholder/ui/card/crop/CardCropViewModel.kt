package my.cardholder.ui.card.crop

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import my.cardholder.R
import my.cardholder.data.CardRepository
import my.cardholder.data.ScanResultRepository
import my.cardholder.data.model.Card
import my.cardholder.data.model.ScanResult
import my.cardholder.ui.base.BaseViewModel
import my.cardholder.ui.navigation.CardCropRoute
import my.cardholder.ui.navigation.CardDisplayRoute
import my.cardholder.ui.navigation.CardEditRoute
import my.cardholder.ui.navigation.CardListRoute
import my.cardholder.ui.navigation.argument
import my.cardholder.ui.navigation.requireArgument
import my.cardholder.util.Text

@HiltViewModel
class CardCropViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val cardRepository: CardRepository,
    private val scanResultRepository: ScanResultRepository,
) : BaseViewModel() {

    private val imageUri = savedStateHandle.requireArgument(CardCropRoute::imageUri)

    // Set when a new barcode is scanned for an existing card instead of adding a new card.
    private val cardId = savedStateHandle.argument(CardCropRoute::cardId, Card.NEW_CARD_ID)

    private val _state = MutableStateFlow<CardCropState>(
        CardCropState.Selection(
            selectedImageUri = imageUri,
            startProcessingEvent = false,
        )
    )
    val state = _state.asStateFlow()

    init {
        scanResultRepository.fileScanResult
            .onEach { scanResult ->
                when (scanResult) {
                    is ScanResult.Success -> if (cardId != Card.NEW_CARD_ID) {
                        cardRepository.updateCardContentAndFormat(cardId, scanResult.content, scanResult.format)
                        navigate(CardEditRoute(cardId), popUpTo = CardEditRoute::class, isPopUpToInclusive = true)
                    } else {
                        val cardId = cardRepository.insertNewCard(
                            content = scanResult.content,
                            format = scanResult.format,
                            color = scanResult.color,
                        )
                        navigate(CardDisplayRoute(cardId), popUpTo = CardListRoute::class)
                    }
                    is ScanResult.Failure -> {
                        setSelectionState()
                        showSnack(Text.Simple(scanResult.throwable.toString()))
                    }
                    is ScanResult.Nothing -> {
                        setSelectionState()
                        showSnack(Text.Resource(R.string.snack_message_barcode_not_found))
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun onProcessingCompleted(croppedImageUri: String?) {
        croppedImageUri ?: return
        viewModelScope.launch { scanResultRepository.scan(croppedImageUri) }
    }

    fun onOkFabClicked() {
        setSelectionState(startProcessing = true)
    }

    fun onProcessingStarted() {
        _state.value = CardCropState.Processing
    }

    private fun setSelectionState(startProcessing: Boolean = false) {
        _state.value = CardCropState.Selection(
            selectedImageUri = imageUri,
            startProcessingEvent = startProcessing,
        )
    }
}
