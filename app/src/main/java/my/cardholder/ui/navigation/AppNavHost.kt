package my.cardholder.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import my.cardholder.ui.TopLevelDestination
import my.cardholder.ui.base.BaseEventsEffect
import my.cardholder.ui.base.BaseViewModel
import my.cardholder.ui.card.backup.CardBackupSheet
import my.cardholder.ui.card.backup.CardBackupViewModel
import my.cardholder.ui.card.comment.CardCommentScreen
import my.cardholder.ui.card.comment.CardCommentViewModel
import my.cardholder.ui.card.content.CardContentScreen
import my.cardholder.ui.card.content.CardContentViewModel
import my.cardholder.ui.card.crop.CardCropScreen
import my.cardholder.ui.card.crop.CardCropViewModel
import my.cardholder.ui.card.delete.DeleteCardSheet
import my.cardholder.ui.card.delete.DeleteCardViewModel
import my.cardholder.ui.card.display.CardDisplayScreen
import my.cardholder.ui.card.display.CardDisplayViewModel
import my.cardholder.ui.card.edit.CardEditScreen
import my.cardholder.ui.card.edit.CardEditViewModel
import my.cardholder.ui.card.list.CardListScreen
import my.cardholder.ui.card.list.CardListViewModel
import my.cardholder.ui.card.logo.CardLogoScreen
import my.cardholder.ui.card.logo.CardLogoViewModel
import my.cardholder.ui.card.scan.CardScanScreen
import my.cardholder.ui.card.scan.CardScanViewModel
import my.cardholder.ui.card.search.CardSearchScreen
import my.cardholder.ui.card.search.CardSearchViewModel
import my.cardholder.ui.card.zoom.CardZoomScreen
import my.cardholder.ui.card.zoom.CardZoomViewModel
import my.cardholder.ui.category.delete.DeleteCategorySheet
import my.cardholder.ui.category.delete.DeleteCategoryViewModel
import my.cardholder.ui.category.edit.CategoryEditScreen
import my.cardholder.ui.category.edit.CategoryEditViewModel
import my.cardholder.ui.category.list.CategoryListScreen
import my.cardholder.ui.category.list.CategoryListViewModel
import my.cardholder.ui.cloud.login.CloudLoginScreen
import my.cardholder.ui.cloud.login.CloudLoginViewModel
import my.cardholder.ui.cloud.logout.CloudLogoutScreen
import my.cardholder.ui.cloud.logout.CloudLogoutViewModel
import my.cardholder.ui.cloud.logout.confirmation.LogoutConfirmationSheet
import my.cardholder.ui.cloud.logout.confirmation.LogoutConfirmationViewModel
import my.cardholder.ui.coffee.CoffeeSheet
import my.cardholder.ui.coffee.CoffeeViewModel
import my.cardholder.ui.info.InfoSheet
import my.cardholder.ui.info.InfoViewModel
import my.cardholder.ui.payment.details.PaymentDetailsScreen
import my.cardholder.ui.payment.details.PaymentDetailsViewModel
import my.cardholder.ui.payment.error.PaymentErrorScreen
import my.cardholder.ui.payment.error.PaymentErrorViewModel
import my.cardholder.ui.payment.options.PaymentOptionsScreen
import my.cardholder.ui.payment.options.PaymentOptionsViewModel
import my.cardholder.ui.permission.PermissionScreen
import my.cardholder.ui.permission.PermissionViewModel
import my.cardholder.ui.settings.SettingsScreen
import my.cardholder.ui.settings.SettingsViewModel
import my.cardholder.ui.specs.SpecsScreen
import my.cardholder.ui.specs.SpecsViewModel

/**
 * The app's screens and sheets. [navController] needs a [BottomSheetNavigator], whose sheets
 * [BottomSheetHost] shows. Screens change at once as the fragments did, but for the elements
 * shared between them (see [SharedElement]) and the fade of a switch of bottom navigation items.
 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    SharedTransitionLayout(modifier) {
        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
            AppNavHostContent(navController)
        }
    }
}

@Composable
private fun AppNavHostContent(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = CardListRoute,
        enterTransition = {
            when {
                isTabSwitch() -> fadeIn(tabSwitchAnimationSpec)
                isCardOpenedFromList() -> fadeIn(cardFadeAnimationSpec)
                else -> EnterTransition.None
            }
        },
        exitTransition = { if (isTabSwitch()) fadeOut(tabSwitchAnimationSpec) else ExitTransition.None },
        popEnterTransition = { if (isTabRootClosed()) fadeIn(tabSwitchAnimationSpec) else EnterTransition.None },
        // The closed screen lies over the one under it while its shared elements move back, so it is
        // hidden at once, as a fragment popped was
        popExitTransition = {
            when {
                isTabRootClosed() -> fadeOut(tabSwitchAnimationSpec)
                isCardClosedToList() -> fadeOut(cardFadeAnimationSpec)
                else -> fadeOut(snap())
            }
        },
    ) {
        // Cards
        screen<CardListRoute, CardListViewModel>(navController) { viewModel, snackbarHostState ->
            CardListScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
        }
        screen<CardSearchRoute, CardSearchViewModel>(navController) { viewModel, snackbarHostState ->
            CardSearchScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
        }
        screen<CardScanRoute, CardScanViewModel>(navController) { viewModel, snackbarHostState ->
            CardScanScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
        }
        screen<PermissionRoute, PermissionViewModel>(navController) { viewModel, snackbarHostState ->
            PermissionScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
        }
        screen<CardCropRoute, CardCropViewModel>(navController) { viewModel, snackbarHostState ->
            CardCropScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
        }
        screen<CardDisplayRoute, CardDisplayViewModel>(navController) { viewModel, snackbarHostState ->
            CardDisplayScreen(viewModel, snackbarHostState, cardId = toRoute<CardDisplayRoute>().cardId)
        }
        screen<CardEditRoute, CardEditViewModel>(navController) { viewModel, snackbarHostState ->
            CardEditScreen(viewModel, snackbarHostState, cardId = toRoute<CardEditRoute>().cardId)
        }
        screen<CardCommentRoute, CardCommentViewModel>(navController) { viewModel, snackbarHostState ->
            CardCommentScreen(viewModel, snackbarHostState, cardId = toRoute<CardCommentRoute>().cardId)
        }
        screen<CardContentRoute, CardContentViewModel>(navController) { viewModel, snackbarHostState ->
            CardContentScreen(viewModel, snackbarHostState, cardId = toRoute<CardContentRoute>().cardId)
        }
        screen<CardLogoRoute, CardLogoViewModel>(navController) { viewModel, snackbarHostState ->
            CardLogoScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
        }
        screen<CardZoomRoute, CardZoomViewModel>(navController) { viewModel, _ ->
            CardZoomScreen(viewModel, cardId = toRoute<CardZoomRoute>().cardId)
        }
        sheet<DeleteCardRoute, DeleteCardViewModel>(navController) { viewModel ->
            DeleteCardSheet(viewModel = viewModel)
        }
        sheet<CardBackupRoute, CardBackupViewModel>(navController) { viewModel ->
            CardBackupSheet(viewModel = viewModel)
        }

        // Categories
        screen<CategoryListRoute, CategoryListViewModel>(navController) { viewModel, snackbarHostState ->
            CategoryListScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
        }
        screen<CategoryEditRoute, CategoryEditViewModel>(navController) { viewModel, snackbarHostState ->
            CategoryEditScreen(viewModel, snackbarHostState, categoryId = toRoute<CategoryEditRoute>().categoryId)
        }
        sheet<DeleteCategoryRoute, DeleteCategoryViewModel>(navController) { viewModel ->
            DeleteCategorySheet(viewModel = viewModel)
        }

        // Settings
        screen<SettingsRoute, SettingsViewModel>(navController) { viewModel, snackbarHostState ->
            SettingsScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
        }
        screen<CloudLoginRoute, CloudLoginViewModel>(navController) { viewModel, snackbarHostState ->
            CloudLoginScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
        }
        screen<CloudLogoutRoute, CloudLogoutViewModel>(navController) { viewModel, snackbarHostState ->
            CloudLogoutScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
        }
        sheet<LogoutConfirmationRoute, LogoutConfirmationViewModel>(navController) { viewModel ->
            LogoutConfirmationSheet(viewModel = viewModel)
        }
        screen<PaymentOptionsRoute, PaymentOptionsViewModel>(navController) { viewModel, snackbarHostState ->
            PaymentOptionsScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
        }
        screen<PaymentDetailsRoute, PaymentDetailsViewModel>(navController) { viewModel, snackbarHostState ->
            PaymentDetailsScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
        }
        screen<PaymentErrorRoute, PaymentErrorViewModel>(navController) { viewModel, snackbarHostState ->
            PaymentErrorScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
        }
        sheet<InfoRoute, InfoViewModel>(navController) { viewModel ->
            InfoSheet(viewModel = viewModel)
        }
        screen<SpecsRoute, SpecsViewModel>(navController) { viewModel, snackbarHostState ->
            SpecsScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
        }
        sheet<CoffeeRoute, CoffeeViewModel>(navController) { viewModel ->
            CoffeeSheet(viewModel = viewModel)
        }
    }
}

/**
 * A screen of route [R], whose view model [VM] gets its arguments and whose events are handled.
 * Its [content] reads the route from the entry it is called on, e.g. for the keys of shared elements.
 */
private inline fun <reified R : Any, reified VM : BaseViewModel> NavGraphBuilder.screen(
    navController: NavHostController,
    crossinline content: @Composable NavBackStackEntry.(viewModel: VM, snackbarHostState: SnackbarHostState) -> Unit,
) {
    composable<R> { entry ->
        val viewModel = hiltViewModel<VM>()
        val snackbarHostState = remember { SnackbarHostState() }
        BaseEventsEffect(viewModel, navController, entry, snackbarHostState)
        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
            entry.content(viewModel, snackbarHostState)
        }
    }
}

/** The fade of the default animators of the navigation of the bottom navigation view */
private val tabSwitchAnimationSpec = tween<Float>(durationMillis = 150, easing = LinearEasing)

private const val TAB_SWITCH_KEY = "tab_switch"

/** The fade of the card screen over the card list, while the logo and the name of the card move */
private val cardFadeAnimationSpec = tween<Float>(SHARED_ELEMENT_DURATION_MS, easing = FastOutSlowInEasing)

/** Marks the current entry as opened by a switch of bottom navigation items, which fades */
fun NavHostController.markTabSwitch() {
    currentBackStackEntry?.savedStateHandle?.set(TAB_SWITCH_KEY, true)
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch(): Boolean {
    return targetState.savedStateHandle.get<Boolean>(TAB_SWITCH_KEY) == true
}

/** Back from the top-level screen of a bottom navigation item, which fades as its opening did */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabRootClosed(): Boolean {
    return TopLevelDestination.entries.any { initialState.destination.hasRoute(it.route::class) }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isCardOpenedFromList(): Boolean {
    return initialState.destination.hasRoute<CardListRoute>() && targetState.destination.hasRoute<CardDisplayRoute>()
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isCardClosedToList(): Boolean {
    return initialState.destination.hasRoute<CardDisplayRoute>() && targetState.destination.hasRoute<CardListRoute>()
}

/** A bottom sheet of route [R], whose view model [VM] gets its arguments and whose events are handled */
private inline fun <reified R : Any, reified VM : BaseViewModel> NavGraphBuilder.sheet(
    navController: NavHostController,
    crossinline content: @Composable (viewModel: VM) -> Unit,
) {
    bottomSheet<R> { entry ->
        val viewModel = hiltViewModel<VM>()
        BaseEventsEffect(viewModel, navController, entry, snackbarHostState = null, isSheet = true)
        content(viewModel)
    }
}
