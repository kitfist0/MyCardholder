package my.cardholder.ui.specs

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeFragment

@AndroidEntryPoint
class SpecsFragment : BaseComposeFragment() {

    override val viewModel: SpecsViewModel by viewModels()

    @Composable
    override fun Screen() {
        SpecsScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
    }
}
