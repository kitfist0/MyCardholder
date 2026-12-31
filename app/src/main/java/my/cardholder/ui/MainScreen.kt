package my.cardholder.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.FloatingWindow
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import my.cardholder.R
import my.cardholder.data.model.Card
import my.cardholder.theme.CardholderTheme
import my.cardholder.ui.navigation.AppNavHost
import my.cardholder.ui.navigation.BottomSheetHost
import my.cardholder.ui.navigation.BottomSheetNavigator
import my.cardholder.ui.navigation.CardListRoute
import my.cardholder.ui.navigation.CardScanRoute
import my.cardholder.ui.navigation.PermissionRoute
import my.cardholder.ui.navigation.SettingsRoute
import my.cardholder.ui.navigation.markTabSwitch

/** The top-level screens, one for each item of the bottom navigation */
enum class TopLevelDestination(
    val route: Any,
    @param:DrawableRes val iconRes: Int,
    @param:StringRes val labelRes: Int,
) {
    SCAN(CardScanRoute(), R.drawable.ic_menu_scan, R.string.card_scan_label),
    CARDS(CardListRoute, R.drawable.ic_menu_cards, R.string.card_list_label),
    SETTINGS(SettingsRoute, R.drawable.ic_menu_settings, R.string.settings_label),
}

private const val SYNC_LOG_ALPHA = 0.9f
private const val SYNC_LOG_FADE_OUT_DELAY_MS = 1500L
private const val SYNC_LOG_FADE_OUT_DURATION_MS = 1000

/**
 * The screens and sheets of the app over its bottom navigation, and the log of the sync of
 * the backup downloaded at launch.
 */
@Composable
fun MainScreen(
    navController: NavHostController,
    bottomSheetNavigator: BottomSheetNavigator,
    syncLog: Flow<String?>,
) {
    val visibleEntries by navController.visibleEntries.collectAsStateWithLifecycle()
    // The screen under the sheets, whose bottom navigation stays while a sheet is shown over it
    val screenEntry = visibleEntries.lastOrNull { entry ->
        entry.destination !is FloatingWindow && entry.destination !is NavGraph
    }
    val selectedDestination = screenEntry?.topLevelDestination()
    Scaffold(
        bottomBar = {
            if (screenEntry != null && screenEntry.hasBottomNavigation()) {
                MainNavigationBar(
                    selectedDestination = selectedDestination,
                    onDestinationClick = { destination -> navController.navigateToTopLevel(destination.route) },
                )
            }
        },
        // The screens handle the system bars themselves, as they did over the bottom navigation view
        contentWindowInsets = WindowInsets(0),
    ) { innerPadding ->
        Box(Modifier.fillMaxSize()) {
            AppNavHost(
                navController = navController,
                modifier = Modifier.padding(innerPadding),
            )
            SyncLogText(
                log = syncLog,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(innerPadding),
            )
        }
    }
    BottomSheetHost(bottomSheetNavigator)
}

private fun NavBackStackEntry.topLevelDestination(): TopLevelDestination? {
    return TopLevelDestination.entries.firstOrNull { destination.hasRoute(it.route::class) }
}

/** The top-level screens have it, except the scan screens opened to scan a new barcode for a card */
private fun NavBackStackEntry.hasBottomNavigation(): Boolean {
    val isTopLevel = topLevelDestination() != null || destination.hasRoute(PermissionRoute::class)
    // The argument of the scan and permission routes
    val cardId = arguments?.getLong("cardId", Card.NEW_CARD_ID) ?: Card.NEW_CARD_ID
    return isTopLevel && cardId == Card.NEW_CARD_ID
}

/**
 * Opens a top-level screen as a tap on a bottom navigation item does: keeps the state of the
 * screens opened from the previous item, and restores those of this one.
 */
fun NavHostController.navigateToTopLevel(route: Any) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
    markTabSwitch()
}

@Composable
private fun MainNavigationBar(
    selectedDestination: TopLevelDestination?,
    onDestinationClick: (TopLevelDestination) -> Unit,
) {
    NavigationBar {
        TopLevelDestination.entries.forEach { destination ->
            val isSelected = destination == selectedDestination
            NavigationBarItem(
                selected = isSelected,
                onClick = { onDestinationClick(destination) },
                icon = { Icon(painterResource(destination.iconRes), contentDescription = null) },
                // The selected label is in the color of text, as in the bottom navigation view
                colors = NavigationBarItemDefaults.colors(selectedTextColor = MaterialTheme.colorScheme.onSurface),
                label = {
                    // The selected label is bold, as in the bottom navigation view
                    Text(
                        text = stringResource(destination.labelRes),
                        fontWeight = if (isSelected) FontWeight.Bold else null,
                    )
                },
            )
        }
    }
}

/** The latest message of [log], which fades out after a while once the log ends with null */
@Composable
private fun SyncLogText(
    log: Flow<String?>,
    modifier: Modifier = Modifier,
) {
    var message by remember { mutableStateOf<String?>(null) }
    val alpha = remember { Animatable(0f) }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(log, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            log.collectLatest { logMessage ->
                if (logMessage.isNullOrEmpty()) {
                    delay(SYNC_LOG_FADE_OUT_DELAY_MS)
                    alpha.animateTo(0f, tween(SYNC_LOG_FADE_OUT_DURATION_MS))
                    message = null
                } else {
                    message = logMessage
                    alpha.snapTo(SYNC_LOG_ALPHA)
                }
            }
        }
    }
    message?.let { text ->
        SyncLogLine(text = text, modifier = modifier.alpha(alpha.value))
    }
}

@Composable
private fun SyncLogLine(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 4.dp),
        color = MaterialTheme.colorScheme.onSecondaryContainer,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.labelSmall,
    )
}

@Preview(name = "Light")
@Composable
private fun MainNavigationBarLightPreview() {
    CardholderTheme(darkTheme = false) { MainNavigationBarPreviewContent() }
}

@Preview(name = "Dark")
@Composable
private fun MainNavigationBarDarkPreview() {
    CardholderTheme(darkTheme = true) { MainNavigationBarPreviewContent() }
}

@Composable
private fun MainNavigationBarPreviewContent() {
    Column {
        SyncLogLine(text = "Downloading backup", modifier = Modifier.alpha(SYNC_LOG_ALPHA))
        MainNavigationBar(selectedDestination = TopLevelDestination.CARDS, onDestinationClick = {})
    }
}
