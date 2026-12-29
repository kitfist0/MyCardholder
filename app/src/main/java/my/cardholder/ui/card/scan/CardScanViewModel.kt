package my.cardholder.ui.card.scan

import androidx.camera.core.ImageProxy
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import my.cardholder.data.CardRepository
import my.cardholder.data.ScanResultRepository
import my.cardholder.data.SettingsRepository
import my.cardholder.data.model.Card
import my.cardholder.data.model.ScanResult
import my.cardholder.ui.base.BaseViewModel
import my.cardholder.ui.navigation.CardCropRoute
import my.cardholder.ui.navigation.CardDisplayRoute
import my.cardholder.ui.navigation.CardEditRoute
import my.cardholder.ui.navigation.CardListRoute
import my.cardholder.ui.navigation.CardScanRoute
import my.cardholder.ui.navigation.PermissionRoute
import my.cardholder.ui.navigation.argument
import my.cardholder.util.CameraPermissionHelper

@HiltViewModel
class CardScanViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    cameraPermissionHelper: CameraPermissionHelper,
    private val cardRepository: CardRepository,
    private val scanResultRepository: ScanResultRepository,
    private val settingsRepository: SettingsRepository,
) : BaseViewModel() {

    private companion object {
        const val EXPLANATION_DURATION_MILLIS = 5000L
        const val SCAN_RESULT_DEBOUNCE_TIME_MILLIS = 500L
    }

    // Set when a new barcode is scanned for an existing card instead of adding a new card.
    private val cardId = savedStateHandle.argument(CardScanRoute::cardId, Card.NEW_CARD_ID)
    private val isScanningForExistingCard = cardId != Card.NEW_CARD_ID

    private val _state = MutableStateFlow(
        CardScanState(
            explanationIsVisible = false,
            preliminaryScanResult = null,
            launchBarcodeFileSelectionRequest = false,
            addManuallyFabIsVisible = !isScanningForExistingCard,
        )
    )
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            // The explanation is about adding new cards, so it is kept for that flow.
            val expIsRequired = !isScanningForExistingCard &&
                settingsRepository.explanationAboutCardScanIsRequired.first()
            if (expIsRequired) {
                _state.update { it.copy(explanationIsVisible = true) }
                delay(EXPLANATION_DURATION_MILLIS)
                settingsRepository.disableExplanationAboutCardScan()
                _state.update { it.copy(explanationIsVisible = false) }
            }
        }

        scanResultRepository.cameraScanResult
            .distinctUntilChanged()
            .debounce(SCAN_RESULT_DEBOUNCE_TIME_MILLIS)
            .onEach { scanResult ->
                _state.update { it.copy(preliminaryScanResult = scanResult as? ScanResult.Success) }
            }
            .launchIn(viewModelScope)

        if (!cameraPermissionHelper.isPermissionGranted()) {
            if (isScanningForExistingCard) {
                navigate(PermissionRoute(cardId), popUpTo = CardScanRoute::class, isPopUpToInclusive = true)
            } else {
                navigate(PermissionRoute(), popUpTo = CardListRoute::class)
            }
        }
    }

    fun onNewCameraImage(image: ImageProxy) {
        scanResultRepository.scan(image)
    }

    fun onPreliminaryResultButtonClicked() {
        viewModelScope.launch {
            _state.value.preliminaryScanResult?.let { scanResult ->
                _state.update { it.copy(preliminaryScanResult = null) }
                if (isScanningForExistingCard) {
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
            }
        }
    }

    fun onBarcodeFileSelectionRequestResult(uri: String?) {
        uri ?: return
        if (isScanningForExistingCard) {
            navigate(CardCropRoute(imageUri = uri, cardId = cardId))
        } else {
            navigate(CardCropRoute(imageUri = uri), popUpTo = CardListRoute::class)
        }
    }

    fun onBarcodeFileSelectionRequestLaunched() {
        _state.update { it.copy(launchBarcodeFileSelectionRequest = false) }
    }

    fun onSelectFileFabClicked() {
        _state.update { it.copy(launchBarcodeFileSelectionRequest = true) }
    }

    fun onAddManuallyFabClicked() {
        viewModelScope.launch {
            val cardId = cardRepository.insertNewCard()
            // The new card is empty, so it is edited right away, and then shown
            navigate(CardDisplayRoute(cardId, openCardEdit = true), popUpTo = CardListRoute::class)
        }
    }
}
