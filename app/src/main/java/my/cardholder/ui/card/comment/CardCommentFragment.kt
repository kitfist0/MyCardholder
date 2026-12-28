package my.cardholder.ui.card.comment

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeFragment

@AndroidEntryPoint
class CardCommentFragment : BaseComposeFragment() {

    override val viewModel: CardCommentViewModel by viewModels()

    @Composable
    override fun Screen() {
        CardCommentScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
    }
}
