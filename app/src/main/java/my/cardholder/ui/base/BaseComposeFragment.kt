package my.cardholder.ui.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import my.cardholder.theme.CardholderTheme
import my.cardholder.theme.DynamicColorsManager
import my.cardholder.util.Text
import my.cardholder.util.ext.textToString
import javax.inject.Inject

/** Hosts a Compose screen in the nav graph until navigation is migrated to Navigation Compose */
abstract class BaseComposeFragment : Fragment(), SnackbarOwner {

    abstract val viewModel: BaseViewModel

    @Inject
    lateinit var dynamicColorsManager: DynamicColorsManager

    /** Pass it to the SnackbarHost of the screen's Scaffold */
    protected val snackbarHostState = SnackbarHostState()

    /** The screen's entry point, the only composable that touches the [viewModel] */
    @Composable
    abstract fun Screen()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val dynamicColor by dynamicColorsManager.isEnabled.collectAsStateWithLifecycle()
                CardholderTheme(dynamicColor = dynamicColor) {
                    Screen()
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        collectAndHandleBaseEvents(viewModel)
    }

    override fun showSnack(text: Text) {
        val message = textToString(text)
        viewLifecycleOwner.lifecycleScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message, duration = SnackbarDuration.Long)
        }
    }

    override fun showOkSnack(text: Text, actionCode: Int) {
        val message = textToString(text)
        val actionLabel = getString(android.R.string.ok)
        viewLifecycleOwner.lifecycleScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = actionLabel,
                duration = SnackbarDuration.Indefinite,
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.onOkSnackButtonClicked(actionCode)
            }
        }
    }
}
