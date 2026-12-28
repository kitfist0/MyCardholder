package my.cardholder.ui.card.edit

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeFragment

@AndroidEntryPoint
class CardEditFragment : BaseComposeFragment() {

    override val viewModel: CardEditViewModel by viewModels()

    @Composable
    override fun Screen() {
        CardEditScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
    }
}
