package my.cardholder.ui.cloud.login

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeFragment

@AndroidEntryPoint
class CloudLoginFragment : BaseComposeFragment() {

    override val viewModel: CloudLoginViewModel by viewModels()

    @Composable
    override fun Screen() {
        CloudLoginScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
    }
}
