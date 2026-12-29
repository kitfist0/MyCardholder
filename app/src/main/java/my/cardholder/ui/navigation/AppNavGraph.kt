package my.cardholder.ui.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraph
import androidx.navigation.createGraph
import androidx.navigation.fragment.dialog
import androidx.navigation.fragment.fragment
import my.cardholder.ui.card.backup.CardBackupDialog
import my.cardholder.ui.card.comment.CardCommentFragment
import my.cardholder.ui.card.content.CardContentFragment
import my.cardholder.ui.card.crop.CardCropFragment
import my.cardholder.ui.card.delete.DeleteCardDialog
import my.cardholder.ui.card.display.CardDisplayFragment
import my.cardholder.ui.card.edit.CardEditFragment
import my.cardholder.ui.card.list.CardListFragment
import my.cardholder.ui.card.logo.CardLogoFragment
import my.cardholder.ui.card.scan.CardScanFragment
import my.cardholder.ui.card.search.CardSearchFragment
import my.cardholder.ui.card.zoom.CardZoomFragment
import my.cardholder.ui.category.delete.DeleteCategoryDialog
import my.cardholder.ui.category.edit.CategoryEditFragment
import my.cardholder.ui.category.list.CategoryListFragment
import my.cardholder.ui.cloud.login.CloudLoginFragment
import my.cardholder.ui.cloud.logout.CloudLogoutFragment
import my.cardholder.ui.cloud.logout.confirmation.LogoutConfirmationDialog
import my.cardholder.ui.coffee.CoffeeDialog
import my.cardholder.ui.info.InfoDialog
import my.cardholder.ui.payment.details.PaymentDetailsFragment
import my.cardholder.ui.payment.error.PaymentErrorFragment
import my.cardholder.ui.payment.options.PaymentOptionsFragment
import my.cardholder.ui.permission.PermissionFragment
import my.cardholder.ui.settings.SettingsFragment
import my.cardholder.ui.specs.SpecsFragment

/** The app's screens, hosted by fragments until navigation is migrated to Navigation Compose */
fun NavController.createAppNavGraph(): NavGraph = createGraph(startDestination = CardListRoute) {
    // Cards
    fragment<CardListFragment, CardListRoute>()
    fragment<CardSearchFragment, CardSearchRoute>()
    fragment<CardScanFragment, CardScanRoute>()
    fragment<PermissionFragment, PermissionRoute>()
    fragment<CardCropFragment, CardCropRoute>()
    fragment<CardDisplayFragment, CardDisplayRoute>()
    fragment<CardEditFragment, CardEditRoute>()
    fragment<CardCommentFragment, CardCommentRoute>()
    fragment<CardContentFragment, CardContentRoute>()
    fragment<CardLogoFragment, CardLogoRoute>()
    fragment<CardZoomFragment, CardZoomRoute>()
    dialog<DeleteCardDialog, DeleteCardRoute>()
    dialog<CardBackupDialog, CardBackupRoute>()

    // Categories
    fragment<CategoryListFragment, CategoryListRoute>()
    fragment<CategoryEditFragment, CategoryEditRoute>()
    dialog<DeleteCategoryDialog, DeleteCategoryRoute>()

    // Settings
    fragment<SettingsFragment, SettingsRoute>()
    fragment<CloudLoginFragment, CloudLoginRoute>()
    fragment<CloudLogoutFragment, CloudLogoutRoute>()
    dialog<LogoutConfirmationDialog, LogoutConfirmationRoute>()
    fragment<PaymentOptionsFragment, PaymentOptionsRoute>()
    fragment<PaymentDetailsFragment, PaymentDetailsRoute>()
    fragment<PaymentErrorFragment, PaymentErrorRoute>()
    dialog<InfoDialog, InfoRoute>()
    fragment<SpecsFragment, SpecsRoute>()
    dialog<CoffeeDialog, CoffeeRoute>()
}
