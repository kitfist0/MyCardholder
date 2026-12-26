package my.cardholder.ui.cloud.logout.confirmation

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeDialogFragment

@AndroidEntryPoint
class LogoutConfirmationDialog : BaseComposeDialogFragment() {

    override val viewModel: LogoutConfirmationViewModel by viewModels()

    @Composable
    override fun Sheet() {
        LogoutConfirmationSheet(viewModel = viewModel)
    }
}
