package my.cardholder.ui.specs

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import my.cardholder.R
import my.cardholder.data.model.FormatCharacters
import my.cardholder.data.model.FormatLength
import my.cardholder.data.model.FormatSpec
import my.cardholder.data.model.FormatSpec.Companion.getFileName
import my.cardholder.data.model.SupportedFormat
import my.cardholder.data.model.isTwoDimensional
import my.cardholder.data.model.toSpec
import my.cardholder.theme.CardholderTheme

@Composable
fun SpecsScreen(
    viewModel: SpecsViewModel,
    snackbarHostState: SnackbarHostState,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SpecsContent(state = state, snackbarHostState = snackbarHostState)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpecsContent(
    state: SpecsState,
    snackbarHostState: SnackbarHostState,
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    Scaffold(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            // The list stays below the status bar when the top bar hides, as in the other screens
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.specs_toolbar_title)) },
                windowInsets = WindowInsets(0),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background,
                ),
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom),
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 4.dp,
                top = innerPadding.calculateTopPadding(),
                end = 4.dp,
                bottom = innerPadding.calculateBottomPadding(),
            ),
        ) {
            items(
                items = state.items,
                key = { item ->
                    when (item) {
                        is SpecsItem.Header -> item.titleRes
                        is SpecsItem.Format -> item.spec.format.name
                    }
                },
                contentType = { item -> item::class },
            ) { item ->
                when (item) {
                    is SpecsItem.Header -> SpecHeader(item)
                    is SpecsItem.Format -> SpecFormatCard(item.spec)
                }
            }
        }
    }
}

@Composable
private fun SpecHeader(header: SpecsItem.Header) {
    Text(
        text = stringResource(header.titleRes),
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp),
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleSmall,
    )
}

@Composable
private fun SpecFormatCard(spec: FormatSpec) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BarcodeImage(fileName = spec.getFileName())
            Column(
                modifier = Modifier.padding(start = 16.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = spec.name,
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.specs_barcode_valid_characters_text, charactersText(spec.characters)),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = stringResource(R.string.specs_barcode_length_text, lengthText(spec.length)),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

/** Barcode sample on white, as barcodes are scanned on a light background */
@Composable
private fun BarcodeImage(fileName: String) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, fileName) {
        value = withContext(Dispatchers.IO) { context.loadAssetBitmap(fileName) }
    }
    Box(
        modifier = Modifier
            .size(width = 112.dp, height = 56.dp)
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(6.dp),
    ) {
        bitmap?.let {
            Image(
                bitmap = it,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

private fun Context.loadAssetBitmap(fileName: String): ImageBitmap? {
    return runCatching {
        assets.open(fileName).use { BitmapFactory.decodeStream(it).asImageBitmap() }
    }.getOrNull()
}

@Composable
private fun charactersText(characters: FormatCharacters): String {
    return stringResource(
        when (characters) {
            FormatCharacters.DIGITS -> R.string.specs_characters_digits
            FormatCharacters.CODABAR -> R.string.specs_characters_codabar
            FormatCharacters.ALPHANUMERIC -> R.string.specs_characters_alphanumeric
            FormatCharacters.ASCII_128 -> R.string.specs_characters_ascii_128
            FormatCharacters.ASCII_255 -> R.string.specs_characters_ascii_255
        }
    )
}

@Composable
private fun lengthText(length: FormatLength): String {
    return when (length) {
        is FormatLength.Fixed -> length.value.toString()
        FormatLength.Even -> stringResource(R.string.specs_length_even)
        FormatLength.Unfixed -> stringResource(R.string.specs_length_unfixed)
    }
}

@Preview(name = "Light")
@Composable
private fun SpecsContentLightPreview() {
    CardholderTheme(darkTheme = false) { SpecsPreviewContent() }
}

@Preview(name = "Dark")
@Composable
private fun SpecsContentDarkPreview() {
    CardholderTheme(darkTheme = true) { SpecsPreviewContent() }
}

@Composable
private fun SpecsPreviewContent() {
    val state = remember {
        val (twoDimensional, linear) = SupportedFormat.entries.partition { it.isTwoDimensional() }
        SpecsState(
            items = listOf(SpecsItem.Header(R.string.specs_group_linear)) +
                linear.take(2).map { SpecsItem.Format(it.toSpec()) } +
                SpecsItem.Header(R.string.specs_group_two_dimensional) +
                twoDimensional.take(2).map { SpecsItem.Format(it.toSpec()) },
        )
    }
    SpecsContent(state = state, snackbarHostState = remember { SnackbarHostState() })
}
