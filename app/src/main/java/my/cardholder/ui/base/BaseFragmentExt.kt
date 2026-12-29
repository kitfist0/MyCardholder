package my.cardholder.ui.base

import android.content.Intent
import android.provider.Settings
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import my.cardholder.util.ext.collectWhenStarted
import my.cardholder.util.ext.textToString
import androidx.core.net.toUri
import my.cardholder.billing.BillingActivityInterface
import kotlin.reflect.KClass

typealias Inflate<T> = (LayoutInflater, ViewGroup?, Boolean) -> T

fun Fragment.collectAndHandleBaseEvents(baseViewModel: BaseViewModel) {
    // Called when the fragment's view is created, while its destination is the current one
    val ownBackStackEntryId = findNavController().currentBackStackEntry?.id
    collectWhenStarted(baseViewModel.baseEvents) { event ->
        when (event) {
            is BaseEvent.Navigate ->
                navigateSafely(event, ownBackStackEntryId)

            is BaseEvent.NavigateUp ->
                findNavController().navigateUp()

            is BaseEvent.SnackMessage ->
                (this as? SnackbarOwner)?.showSnack(event.text)
                    ?: throw RuntimeException("Snackbar should only be shown in fragments!")

            is BaseEvent.ShowOkSnack ->
                (this as? SnackbarOwner)?.showOkSnack(event.text, event.actionCode)
                    ?: throw RuntimeException("Snackbar should only be shown in fragments!")

            is BaseEvent.StartActivity ->
                when (event) {
                    is BaseEvent.StartActivity.ActionView ->
                        startActivity(Intent(Intent.ACTION_VIEW, event.uriString.toUri()))

                    is BaseEvent.StartActivity.ActionSend ->
                        startActivity(
                            Intent(Intent.ACTION_SEND).apply {
                                putExtra(Intent.EXTRA_TEXT, event.extraText)
                                type = "text/plain"
                            }
                        )

                    is BaseEvent.StartActivity.AppDetails ->
                        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${event.packageName}".toUri()))
                }

            is BaseEvent.ToastMessage ->
                Toast.makeText(requireContext(), textToString(event.text), Toast.LENGTH_LONG).show()

            is BaseEvent.PurchaseProduct ->
                (requireActivity() as? BillingActivityInterface)?.purchaseProduct(event.productId)
        }
    }
}

/**
 * Navigates only from the fragment's own destination: another navigation may have already left it,
 * e.g. after a double tap.
 */
private fun Fragment.navigateSafely(event: BaseEvent.Navigate, ownBackStackEntryId: String?) {
    val navController = findNavController()
    if (navController.currentBackStackEntry?.id != ownBackStackEntryId) return
    navController.navigate(event.route) {
        event.popUpTo?.let { popUpToClass ->
            @Suppress("UNCHECKED_CAST")
            popUpTo(popUpToClass as KClass<Any>) { inclusive = event.isPopUpToInclusive }
            // Navigating to the screen that the others are closed up to goes back to it, not to a copy of it
            launchSingleTop = true
        }
    }
}
