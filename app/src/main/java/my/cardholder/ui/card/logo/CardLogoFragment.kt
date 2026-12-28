package my.cardholder.ui.card.logo

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeFragment

@AndroidEntryPoint
class CardLogoFragment : BaseComposeFragment() {

    override val viewModel: CardLogoViewModel by viewModels()

    @Composable
    override fun Screen() {
        CardLogoScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
    }
}
