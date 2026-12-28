package my.cardholder.ui.card.display

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeFragment

@AndroidEntryPoint
class CardDisplayFragment : BaseComposeFragment() {

    override val viewModel: CardDisplayViewModel by viewModels()

    @Composable
    override fun Screen() {
        CardDisplayScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
    }
}
