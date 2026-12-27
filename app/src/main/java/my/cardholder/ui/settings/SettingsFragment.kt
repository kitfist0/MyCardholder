package my.cardholder.ui.settings

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeFragment

@AndroidEntryPoint
class SettingsFragment : BaseComposeFragment() {

    override val viewModel: SettingsViewModel by viewModels()

    @Composable
    override fun Screen() {
        SettingsScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
    }
}
