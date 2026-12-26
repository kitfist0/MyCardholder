package my.cardholder.ui.card.delete

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeDialogFragment

@AndroidEntryPoint
class DeleteCardDialog : BaseComposeDialogFragment() {

    override val viewModel: DeleteCardViewModel by viewModels()

    @Composable
    override fun Sheet() {
        DeleteCardSheet(viewModel = viewModel)
    }
}
