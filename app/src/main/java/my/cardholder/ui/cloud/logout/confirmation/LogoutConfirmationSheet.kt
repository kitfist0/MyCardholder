package my.cardholder.ui.cloud.logout.confirmation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.theme.CardholderTheme
import my.cardholder.ui.common.BottomSheetButton
import my.cardholder.ui.common.BottomSheetColumn
import my.cardholder.ui.common.BottomSheetTitle
import my.cardholder.util.ext.stringResourceWithBoldArg

@Composable
fun LogoutConfirmationSheet(viewModel: LogoutConfirmationViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LogoutConfirmationContent(
        state = state,
        onLogoutButtonClick = viewModel::onLogoutButtonClicked,
    )
}

@Composable
private fun LogoutConfirmationContent(
    state: LogoutConfirmationState,
    onLogoutButtonClick: () -> Unit,
) {
    BottomSheetColumn {
        BottomSheetTitle(
            text = stringResourceWithBoldArg(R.string.cloud_logout_confirmation_title_text, state.accountName),
        )
        BottomSheetButton(
            text = stringResource(R.string.cloud_logout_confirmation_button_text),
            iconRes = R.drawable.ic_cloud_off,
            onClick = onLogoutButtonClick,
            textColor = MaterialTheme.colorScheme.error,
            iconTint = MaterialTheme.colorScheme.error,
        )
    }
}

@Preview(name = "Light")
@Composable
private fun LogoutConfirmationContentLightPreview() {
    CardholderTheme(darkTheme = false) { LogoutConfirmationPreviewContent() }
}

@Preview(name = "Dark")
@Composable
private fun LogoutConfirmationContentDarkPreview() {
    CardholderTheme(darkTheme = true) { LogoutConfirmationPreviewContent() }
}

/** The sheet background of the Material bottom sheet */
@Composable
private fun LogoutConfirmationPreviewContent() {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        LogoutConfirmationContent(
            state = LogoutConfirmationState(accountName = "user@example.com"),
            onLogoutButtonClick = {},
        )
    }
}
