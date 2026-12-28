package my.cardholder.ui.card.list

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeFragment

@AndroidEntryPoint
class CardListFragment : BaseComposeFragment() {

    override val viewModel: CardListViewModel by viewModels()

    @Composable
    override fun Screen() {
        CardListScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
    }
}
