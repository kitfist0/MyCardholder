package my.cardholder.ui.card.crop

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeFragment

@AndroidEntryPoint
class CardCropFragment : BaseComposeFragment() {

    override val viewModel: CardCropViewModel by viewModels()

    @Composable
    override fun Screen() {
        CardCropScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
    }
}
