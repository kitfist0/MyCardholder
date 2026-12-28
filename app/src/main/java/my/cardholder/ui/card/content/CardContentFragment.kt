package my.cardholder.ui.card.content

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeFragment

@AndroidEntryPoint
class CardContentFragment : BaseComposeFragment() {

    override val viewModel: CardContentViewModel by viewModels()

    @Composable
    override fun Screen() {
        CardContentScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
    }
}
