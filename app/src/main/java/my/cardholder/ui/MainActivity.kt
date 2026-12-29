package my.cardholder.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.isVisible
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.google.android.material.bottomnavigation.BottomNavigationView
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.R
import my.cardholder.databinding.ActivityMainBinding
import my.cardholder.billing.BillingActivity
import my.cardholder.data.model.AppTheme
import my.cardholder.data.model.Card
import my.cardholder.shortcut.CardShortcutManager
import my.cardholder.theme.DynamicColorsManager
import my.cardholder.ui.navigation.CardDisplayRoute
import my.cardholder.ui.navigation.CardListRoute
import my.cardholder.ui.navigation.CardScanRoute
import my.cardholder.ui.navigation.PermissionRoute
import my.cardholder.ui.navigation.SettingsRoute
import my.cardholder.ui.navigation.createAppNavGraph
import my.cardholder.util.ext.collectWhenStarted
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : BillingActivity() {

    private companion object {
        const val FADE_IN_ANIM_DELAY_MS = 1500L
        const val FADE_IN_ANIM_DURATION_MS = 1000L
        const val NO_CARD_ID = -1L
    }

    /** The top-level screens of the bottom navigation items */
    private val bottomNavRoutes = mapOf(
        R.id.main_bottom_nav_scan to CardScanRoute(),
        R.id.main_bottom_nav_cards to CardListRoute,
        R.id.main_bottom_nav_settings to SettingsRoute,
    )

    @Inject
    lateinit var cardShortcutManager: CardShortcutManager

    @Inject
    lateinit var dynamicColorsManager: DynamicColorsManager

    private val viewModel: MainViewModel by viewModels()

    private var navController: NavController? = null

    private var bottomNavView: BottomNavigationView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)
        installSplashScreen()
        // The splash screen sets the app theme, which replaces dynamic colors applied before
        dynamicColorsManager.applyToActivity(this)

        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        with(binding) {
            val navController = mainNavHost.getFragment<NavHostFragment>().navController
            // Restores the back stack on recreation
            navController.graph = navController.createAppNavGraph()
            this@MainActivity.navController = navController
            bottomNavView = mainBottomNavView
            mainBottomNavView.setOnItemSelectedListener { item ->
                bottomNavRoutes[item.itemId]?.let { route -> navController.navigateToTopLevel(route) }
                true
            }
            navController.addOnDestinationChangedListener { _, destination, arguments ->
                val itemId = bottomNavRoutes.entries
                    .firstOrNull { (_, route) -> destination.hasRoute(route::class) }
                    ?.key
                itemId?.let { mainBottomNavView.menu.findItem(it).isChecked = true }
                // Scan screens opened from card editing (with a cardId) are not top-level screens.
                val isScanningForExistingCard =
                    (arguments?.getLong("cardId", Card.NEW_CARD_ID) ?: Card.NEW_CARD_ID) != Card.NEW_CARD_ID
                val isTopLevel = itemId != null || destination.hasRoute(PermissionRoute::class)
                mainBottomNavView.isVisible = isTopLevel && !isScanningForExistingCard
            }
        }
        // On recreation (e.g. rotation) the launch intent is still set, but the nav state is already restored.
        if (savedInstanceState == null) {
            handleShortcutIntent(intent)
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

        collectWhenStarted(viewModel.backupDownloadLog) { logMessage ->
            binding.mainBottomNavMessageText.apply {
                if (logMessage.isNullOrEmpty()) {
                    this.animate()
                        .alpha(0f)
                        .setStartDelay(FADE_IN_ANIM_DELAY_MS)
                        .setDuration(FADE_IN_ANIM_DURATION_MS)
                        .withEndAction {
                            isVisible = false
                            text = null
                        }
                } else {
                    isVisible = true
                    text = logMessage
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShortcutIntent(intent)
    }

    private fun handleShortcutIntent(intent: Intent) {
        if (intent.action == CardShortcutManager.ACTION_SCAN_CARD) {
            // Selecting the tab goes through the same path as a tap on it.
            bottomNavView?.selectedItemId = R.id.main_bottom_nav_scan
            return
        }
        val cardId = intent.getLongExtra(CardShortcutManager.EXTRA_CARD_ID, NO_CARD_ID)
        if (cardId == NO_CARD_ID) return
        navController?.navigate(CardDisplayRoute(cardId))
    }

    /**
     * Opens a top-level screen as a tap on a bottom navigation item does: keeps the state of the
     * screens opened from the previous item, and restores those of this one.
     */
    private fun NavController.navigateToTopLevel(route: Any) {
        navigate(route) {
            popUpTo(graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
            anim {
                enter = androidx.navigation.ui.R.animator.nav_default_enter_anim
                exit = androidx.navigation.ui.R.animator.nav_default_exit_anim
                popEnter = androidx.navigation.ui.R.animator.nav_default_pop_enter_anim
                popExit = androidx.navigation.ui.R.animator.nav_default_pop_exit_anim
            }
        }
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
