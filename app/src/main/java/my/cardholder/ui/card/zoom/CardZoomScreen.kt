package my.cardholder.ui.card.zoom

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.theme.CardholderTheme
import my.cardholder.ui.card.CardSystemBarsEffect
import my.cardholder.ui.common.BarcodeImage
import my.cardholder.ui.navigation.SharedElement
import my.cardholder.ui.navigation.shared
import my.cardholder.util.ContentColor

/** @param cardId the card of the screen, whose barcode moves from the card screen that opens it */
@Composable
fun CardZoomScreen(viewModel: CardZoomViewModel, cardId: Long) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // The barcode is easier to scan from a bright screen
    FullScreenBrightnessEffect()
    // The card color fills the whole screen, under both system bars
    CardSystemBarsEffect(
        cardColor = (state as? CardZoomState.Success)?.cardColor,
        isNavigationBarOnCard = true,
    )

    CardZoomContent(
        state = state,
        cardId = cardId,
        onCloseClick = viewModel::onCloseButtonClicked,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardZoomContent(
    state: CardZoomState,
    cardId: Long,
    onCloseClick: () -> Unit,
) {
    val loadedState = state as? CardZoomState.Success
    Box(
        modifier = Modifier
            .fillMaxSize()
            // The card color spreads from the barcode area of the card screen over the whole screen
            .shared(SharedElement.CARD, cardId)
            .then(if (loadedState != null) Modifier.background(Color(loadedState.cardColor)) else Modifier),
    ) {
        if (loadedState != null) {
            BarcodeImage(
                barcodeFile = loadedState.barcodeFile,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp)
                    .shared(SharedElement.CARD_BARCODE, cardId),
            )
        }
        TopAppBar(
            title = {},
            actions = {
                IconButton(onClick = onCloseClick) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close_two_tone),
                        contentDescription = stringResource(R.string.card_zoom_menu_button_text),
                        // The icon lies on the card color, which may be light or dark in either app theme
                        tint = loadedState?.let { Color(ContentColor.on(it.cardColor, ContentColor.ICON_CONTRAST)) }
                            ?: Color.Unspecified,
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )
    }
}

/** Turns the screen brightness up to full while the screen is shown, and back down when it is left */
@Composable
private fun FullScreenBrightnessEffect() {
    val window = LocalActivity.current?.window
    DisposableEffect(window) {
        if (window == null) {
            return@DisposableEffect onDispose {}
        }
        val previousBrightness = window.attributes.screenBrightness
        window.attributes = window.attributes.apply { screenBrightness = 1f }
        onDispose {
            window.attributes = window.attributes.apply { screenBrightness = previousBrightness }
        }
    }
}

@Preview(name = "Light card")
@Composable
private fun CardZoomContentLightCardPreview() {
    CardholderTheme(darkTheme = false) {
        CardZoomContent(
            cardId = 0,
            state = CardZoomState.Success(barcodeFile = null, cardColor = 0xFFFFF59D.toInt()),
            onCloseClick = {},
        )
    }
}

@Preview(name = "Dark card")
@Composable
private fun CardZoomContentDarkCardPreview() {
    CardholderTheme(darkTheme = true) {
        CardZoomContent(
            cardId = 0,
            state = CardZoomState.Success(barcodeFile = null, cardColor = 0xFF1B5E20.toInt()),
            onCloseClick = {},
        )
    }
}
