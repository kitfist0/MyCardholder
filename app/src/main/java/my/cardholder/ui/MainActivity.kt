package my.cardholder.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.channels.Channel
import my.cardholder.billing.BillingActivity
import my.cardholder.data.model.AppTheme
import my.cardholder.shortcut.CardShortcutManager
import my.cardholder.theme.CardholderTheme
import my.cardholder.theme.DynamicColorsManager
import my.cardholder.ui.navigation.BottomSheetNavigator
import my.cardholder.ui.navigation.CardDisplayRoute
import my.cardholder.util.ext.collectWhenStarted
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : BillingActivity() {

    private companion object {
        const val NO_CARD_ID = -1L
    }

    @Inject
    lateinit var cardShortcutManager: CardShortcutManager

    @Inject
    lateinit var dynamicColorsManager: DynamicColorsManager

    private val viewModel: MainViewModel by viewModels()

    /** The intents of shortcuts, handled once the navigation is set up */
    private val shortcutIntents = Channel<Intent>(Channel.UNLIMITED)

    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)
        installSplashScreen()
        // The splash screen sets the app theme, which replaces dynamic colors applied before
        dynamicColorsManager.applyToActivity(this)

        setContent {
            val dynamicColor by dynamicColorsManager.isEnabled.collectAsStateWithLifecycle()
            val bottomSheetNavigator = remember { BottomSheetNavigator() }
            // Restores the back stack on recreation
            val navController = rememberNavController(bottomSheetNavigator)
            LaunchedEffect(navController) {
                for (intent in shortcutIntents) {
                    navController.handleShortcutIntent(intent)
                }
            }
            CardholderTheme(dynamicColor = dynamicColor) {
                MainScreen(
                    navController = navController,
                    bottomSheetNavigator = bottomSheetNavigator,
                    syncLog = viewModel.backupDownloadLog,
                )
            }
        }
        // On recreation (e.g. rotation) the launch intent is still set, but the nav state is already restored.
        if (savedInstanceState == null) {
            shortcutIntents.trySend(intent)
        }
        cardShortcutManager.publishScanShortcut()

        collectWhenStarted(viewModel.appTheme) { theme ->
            setAppTheme(theme)
        }

        // Dynamic colors are applied when an activity is created, see DynamicColorsManager
        val dynamicColorsEnabledOnCreate = dynamicColorsManager.isEnabled.value
        collectWhenStarted(dynamicColorsManager.isEnabled) { isEnabled ->
            if (isEnabled != dynamicColorsEnabledOnCreate) {
                recreate()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        shortcutIntents.trySend(intent)
    }

    private fun NavHostController.handleShortcutIntent(intent: Intent) {
        if (intent.action == CardShortcutManager.ACTION_SCAN_CARD) {
            // As a tap on the scan item of the bottom navigation
            navigateToTopLevel(TopLevelDestination.SCAN.route)
            return
        }
        val cardId = intent.getLongExtra(CardShortcutManager.EXTRA_CARD_ID, NO_CARD_ID)
        if (cardId == NO_CARD_ID) return
        navigate(CardDisplayRoute(cardId))
    }

    private fun setAppTheme(theme: AppTheme) {
        AppCompatDelegate.setDefaultNightMode(
            when (theme) {
                AppTheme.DARK -> AppCompatDelegate.MODE_NIGHT_YES
                AppTheme.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                AppTheme.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
        )
    }
}
