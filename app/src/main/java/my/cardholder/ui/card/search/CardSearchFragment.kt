package my.cardholder.ui.card.search

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeFragment

@AndroidEntryPoint
class CardSearchFragment : BaseComposeFragment() {

    override val viewModel: CardSearchViewModel by viewModels()

    @Composable
    override fun Screen() {
        CardSearchScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
    }
}
