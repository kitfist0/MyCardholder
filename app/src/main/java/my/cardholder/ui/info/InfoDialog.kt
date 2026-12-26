package my.cardholder.ui.info

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeDialogFragment

@AndroidEntryPoint
class InfoDialog : BaseComposeDialogFragment() {

    override val viewModel: InfoViewModel by viewModels()

    @Composable
    override fun Sheet() {
        InfoSheet(viewModel = viewModel)
    }
}
