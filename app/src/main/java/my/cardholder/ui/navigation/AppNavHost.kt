package my.cardholder.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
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
 * [BottomSheetHost] shows. Screens change without animations for now.
 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = CardListRoute,
        modifier = modifier,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None },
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
            CardDisplayScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
        }
        screen<CardEditRoute, CardEditViewModel>(navController) { viewModel, snackbarHostState ->
            CardEditScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
        }
        screen<CardCommentRoute, CardCommentViewModel>(navController) { viewModel, snackbarHostState ->
            CardCommentScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
        }
        screen<CardContentRoute, CardContentViewModel>(navController) { viewModel, snackbarHostState ->
            CardContentScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
        }
        screen<CardLogoRoute, CardLogoViewModel>(navController) { viewModel, snackbarHostState ->
            CardLogoScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
        }
        screen<CardZoomRoute, CardZoomViewModel>(navController) { viewModel, _ ->
            CardZoomScreen(viewModel = viewModel)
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
            CategoryEditScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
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

/** A screen of route [R], whose view model [VM] gets its arguments and whose events are handled */
private inline fun <reified R : Any, reified VM : BaseViewModel> NavGraphBuilder.screen(
    navController: NavHostController,
    crossinline content: @Composable (viewModel: VM, snackbarHostState: SnackbarHostState) -> Unit,
) {
    composable<R> { entry ->
        val viewModel = hiltViewModel<VM>()
        val snackbarHostState = remember { SnackbarHostState() }
        BaseEventsEffect(viewModel, navController, entry, snackbarHostState)
        content(viewModel, snackbarHostState)
    }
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
