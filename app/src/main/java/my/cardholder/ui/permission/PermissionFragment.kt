package my.cardholder.ui.permission

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeFragment

@AndroidEntryPoint
class PermissionFragment : BaseComposeFragment() {

    override val viewModel: PermissionViewModel by viewModels()

    @Composable
    override fun Screen() {
        PermissionScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
    }
}
