package my.cardholder.ui.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import my.cardholder.theme.CardholderTheme
import my.cardholder.theme.DynamicColorsManager
import javax.inject.Inject

/**
 * Hosts the Compose content of a bottom sheet in the nav graph until navigation is migrated to Navigation Compose.
 * The sheet itself (background, drag, scrim) stays the Material one, as in the dialogs not migrated yet.
 */
abstract class BaseComposeDialogFragment : BottomSheetDialogFragment() {

    abstract val viewModel: BaseViewModel

    @Inject
    lateinit var dynamicColorsManager: DynamicColorsManager

    /** The sheet's entry point, the only composable that touches the [viewModel] */
    @Composable
    abstract fun Sheet()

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
                    // The sheet background is drawn by the Material bottom sheet, not by a Compose Surface
                    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                        Sheet()
                    }
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        collectAndHandleBaseEvents(viewModel)
    }
}
