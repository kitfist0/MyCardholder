package my.cardholder.ui.cloud.logout

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeFragment

@AndroidEntryPoint
class CloudLogoutFragment : BaseComposeFragment() {

    override val viewModel: CloudLogoutViewModel by viewModels()

    @Composable
    override fun Screen() {
        CloudLogoutScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
    }
}
