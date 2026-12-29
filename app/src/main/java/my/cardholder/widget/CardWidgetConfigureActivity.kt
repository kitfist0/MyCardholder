package my.cardholder.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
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

/**
 * Shown by the launcher when the user adds the cards widget or reconfigures it, and when the user
 * taps a widget without cards.
 */
@AndroidEntryPoint
class CardWidgetConfigureActivity : AppCompatActivity() {

    private val viewModel: CardWidgetConfigureViewModel by viewModels()

    @Inject
    lateinit var dynamicColorsManager: DynamicColorsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val resultIntent = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, viewModel.widgetId)
        // Leaving without saving makes the launcher drop a widget that is just being added.
        setResult(RESULT_CANCELED, resultIntent)
        if (viewModel.widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        setContent {
            val dynamicColor by dynamicColorsManager.isEnabled.collectAsStateWithLifecycle()
            CardholderTheme(dynamicColor = dynamicColor) {
                CardWidgetConfigureScreen(viewModel = viewModel, onBackClick = ::finish)
            }
        }
        collectWhenStarted(viewModel.savedEvent) {
            setResult(RESULT_OK, resultIntent)
            finish()
        }
    }
}
