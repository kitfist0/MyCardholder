package my.cardholder.ui.coffee

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeDialogFragment

@AndroidEntryPoint
class CoffeeDialog : BaseComposeDialogFragment() {

    override val viewModel: CoffeeViewModel by viewModels()

    @Composable
    override fun Sheet() {
        CoffeeSheet(viewModel = viewModel)
    }
}
