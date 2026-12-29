package my.cardholder.shortcut

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.theme.CardholderTheme
import my.cardholder.theme.DynamicColorsManager
import my.cardholder.util.ext.collectWhenStarted
import javax.inject.Inject

/** Shown by the launcher when the user adds the app's shortcut from the widgets list. */
@AndroidEntryPoint
class CardShortcutCreateActivity : AppCompatActivity() {

    private val viewModel: CardShortcutCreateViewModel by viewModels()

    @Inject
    lateinit var dynamicColorsManager: DynamicColorsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        setContent {
            val dynamicColor by dynamicColorsManager.isEnabled.collectAsStateWithLifecycle()
            CardholderTheme(dynamicColor = dynamicColor) {
                CardShortcutCreateScreen(viewModel = viewModel, onBackClick = ::finish)
            }
        }
        collectWhenStarted(viewModel.shortcutCreatedEvent) { resultIntent ->
            setResult(RESULT_OK, resultIntent)
            finish()
        }
    }
}
