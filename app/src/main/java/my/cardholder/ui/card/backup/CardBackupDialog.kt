package my.cardholder.ui.card.backup

import android.content.DialogInterface
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeDialogFragment

@AndroidEntryPoint
class CardBackupDialog : BaseComposeDialogFragment() {

    override val viewModel: CardBackupViewModel by viewModels()

    override fun onDismiss(dialog: DialogInterface) {
        viewModel.onDialogDismiss()
        super.onDismiss(dialog)
    }

    @Composable
    override fun Sheet() {
        CardBackupSheet(viewModel = viewModel)
    }
}
