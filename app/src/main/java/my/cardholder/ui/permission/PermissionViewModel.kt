package my.cardholder.ui.permission

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import my.cardholder.BuildConfig
import my.cardholder.R
import my.cardholder.data.CardRepository
import my.cardholder.data.ScanResultRepository
import my.cardholder.data.model.Card
import my.cardholder.data.model.ScanResult
import my.cardholder.ui.base.BaseViewModel
import my.cardholder.ui.navigation.CardDisplayRoute
import my.cardholder.ui.navigation.CardEditRoute
import my.cardholder.ui.navigation.CardListRoute
import my.cardholder.ui.navigation.CardScanRoute
import my.cardholder.ui.navigation.PermissionRoute
import my.cardholder.ui.navigation.argument
import my.cardholder.util.CameraPermissionHelper
import my.cardholder.util.Text

@HiltViewModel
class PermissionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val cameraPermissionHelper: CameraPermissionHelper,
    private val cardRepository: CardRepository,
    private val scanResultRepository: ScanResultRepository,
) : BaseViewModel() {

    private companion object {
        const val APPLICATION_DETAILS_ACTION = "android.settings.APPLICATION_DETAILS_SETTINGS"
    }

    // Set when a new barcode is scanned for an existing card instead of adding a new card.
    private val cardId = savedStateHandle.argument(PermissionRoute::cardId, Card.NEW_CARD_ID)
    private val isScanningForExistingCard = cardId != Card.NEW_CARD_ID

    private val _state = MutableStateFlow<PermissionState>(PermissionState.Loading)
    val state = _state.asStateFlow()

    init {
        scanResultRepository.fileScanResult
            .onEach { scanResult ->
                when (scanResult) {
                    is ScanResult.Success -> if (isScanningForExistingCard) {
                        cardRepository.updateCardContentAndFormat(cardId, scanResult.content, scanResult.format)
                        navigate(CardEditRoute(cardId), popUpTo = CardEditRoute::class, isPopUpToInclusive = true)
                    } else {
                        cardRepository.insertNewCard(
                            content = scanResult.content,
                            format = scanResult.format,
                            color = scanResult.color,
                        ).also { cardId ->
                            navigate(CardDisplayRoute(cardId), popUpTo = CardListRoute::class)
                        }
                    }
                    is ScanResult.Failure ->
                        showSnack(Text.Simple(scanResult.throwable.toString()))
                    ScanResult.Nothing ->
                        showSnack(Text.Resource(R.string.snack_message_barcode_not_found))
                }
            }
            .launchIn(viewModelScope)
    }

    fun onResume() {
        checkCameraPermission(requestPermissionIfNotGranted = false)
    }

    fun onGrantFabClicked() {
        checkCameraPermission(requestPermissionIfNotGranted = true)
    }

    fun onScanBarcodeFileButtonClicked() {
        _state.update {
            PermissionState.PermissionRequired(
                launchBarcodeFileSelectionRequest = true,
                launchCameraPermissionRequest = false,
            )
        }
    }

    fun onBarcodeFileSelectionRequestResult(imageUri: String?) {
        imageUri ?: return
        viewModelScope.launch { scanResultRepository.scan(imageUri) }
    }

    fun onBarcodeFileSelectionRequestLaunched() {
        setPermissionRequiredState()
    }

    fun onCameraPermissionRequestResult(
        isGranted: Boolean,
        shouldShowRationale: Boolean,
    ) {
        if (!isGranted && cameraPermissionHelper.isNeverAskAgainChecked(shouldShowRationale)) {
            startActivityToOpenAppDetails(
                packageName = BuildConfig.APPLICATION_ID,
            )
        }
    }

    fun onCameraPermissionRequestLaunched() {
        setPermissionRequiredState()
    }

    private fun checkCameraPermission(requestPermissionIfNotGranted: Boolean) {
        if (!cameraPermissionHelper.isPermissionGranted()) {
            _state.update {
                PermissionState.PermissionRequired(
                    launchBarcodeFileSelectionRequest = false,
                    launchCameraPermissionRequest = requestPermissionIfNotGranted
                )
            }
        } else if (isScanningForExistingCard) {
            navigate(CardScanRoute(cardId), popUpTo = PermissionRoute::class, isPopUpToInclusive = true)
        } else {
            navigate(CardScanRoute(), popUpTo = CardListRoute::class)
        }
    }

    private fun setPermissionRequiredState() {
        _state.update {
            PermissionState.PermissionRequired(
                launchBarcodeFileSelectionRequest = false,
                launchCameraPermissionRequest = false,
            )
        }
    }
}
