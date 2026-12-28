package my.cardholder.ui.card.logo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.theme.CardholderTheme
import my.cardholder.ui.common.LogoImage
import my.cardholder.util.ext.stringResourceWithWebLinks

private val SAMPLE_SIZE = 100.dp

@Composable
fun CardLogoScreen(
    viewModel: CardLogoViewModel,
    snackbarHostState: SnackbarHostState,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CardLogoContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onOkClick = viewModel::onOkButtonClicked,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardLogoContent(
    state: CardLogoState,
    snackbarHostState: SnackbarHostState,
    onOkClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.card_logo_toolbar_title)) })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            ) {
                Text(
                    text = stringResourceWithWebLinks(R.string.card_logo_explanation_text),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
                LogoSample(
                    label = stringResource(R.string.card_logo_link_to_website_hint),
                    link = state.websiteIconLink,
                )
                LogoSample(
                    label = stringResource(R.string.card_logo_link_to_image_hint),
                    link = state.imageLogoLink,
                )
                // Room to scroll the samples above the button
                Spacer(Modifier.height(SAMPLE_SIZE))
            }
            ExtendedFloatingActionButton(
                onClick = onOkClick,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(32.dp),
            ) {
                Text(stringResource(R.string.card_logo_fab_title))
            }
        }
    }
}

/** A sample link as it would be typed into the logo field, and the logo it gives */
@Composable
private fun LogoSample(label: String, link: String) {
    Row(
        modifier = Modifier.padding(top = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Read only, as the link is only an example, but it can still be selected and copied
        OutlinedTextField(
            value = link,
            onValueChange = {},
            modifier = Modifier
                .weight(1f)
                .height(SAMPLE_SIZE),
            readOnly = true,
            label = { Text(label) },
        )
        Spacer(Modifier.width(16.dp))
        val shape = RoundedCornerShape(16.dp)
        LogoImage(
            logoUrl = link,
            defaultDrawableRes = R.drawable.ic_broken_img,
            modifier = Modifier
                .size(SAMPLE_SIZE)
                .shadow(elevation = 4.dp, shape = shape)
                .background(Color.White, shape),
        )
    }
}

@Preview(name = "Light")
@Composable
private fun CardLogoContentLightPreview() {
    CardholderTheme(darkTheme = false) { CardLogoPreviewContent() }
}

@Preview(name = "Dark")
@Composable
private fun CardLogoContentDarkPreview() {
    CardholderTheme(darkTheme = true) { CardLogoPreviewContent() }
}

@Composable
private fun CardLogoPreviewContent() {
    CardLogoContent(
        state = CardLogoState(
            websiteIconLink = "https://play.google.com",
            imageLogoLink = "https://example.com/logo.png",
        ),
        snackbarHostState = remember { SnackbarHostState() },
        onOkClick = {},
    )
}
