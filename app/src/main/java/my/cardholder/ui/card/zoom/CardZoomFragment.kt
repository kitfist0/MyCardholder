package my.cardholder.ui.card.zoom

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeFragment

@AndroidEntryPoint
class CardZoomFragment : BaseComposeFragment() {

    override val viewModel: CardZoomViewModel by viewModels()

    @Composable
    override fun Screen() {
        CardZoomScreen(viewModel = viewModel)
    }
}
