package my.cardholder.ui.base

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import my.cardholder.billing.BillingActivityInterface
import my.cardholder.util.ext.getString
import kotlin.reflect.KClass

/**
 * Handles the [BaseEvent]s of the [viewModel] of the destination of [entry]: those of a screen
 * while it is started, those of a sheet while it is shown, also while it hides after being closed,
 * e.g. the toast of an operation canceled by closing it.
 *
 * @param snackbarHostState the host of the screen's snackbars, if it shows any; sheets show none
 * @param isSheet whether the destination is shown in a bottom sheet
 */
@Composable
fun BaseEventsEffect(
    viewModel: BaseViewModel,
    navController: NavController,
    entry: NavBackStackEntry,
    snackbarHostState: SnackbarHostState?,
    isSheet: Boolean = false,
) {
    val context = LocalContext.current
    // Unlike the context, gives the strings of the current configuration
    val resources by rememberUpdatedState(LocalResources.current)
    val activity = LocalActivity.current
    val lifecycleOwner = LocalLifecycleOwner.current
    // Snackbars wait for their action, so they are shown apart from the handling of the next events
    val snackbarScope = rememberCoroutineScope()
    LaunchedEffect(viewModel, lifecycleOwner) {
        val handleEvents: suspend () -> Unit = {
            viewModel.baseEvents.collect { event ->
                when (event) {
                    is BaseEvent.Navigate ->
                        navController.navigateSafely(event, entry)

                    is BaseEvent.NavigateUp ->
                        navController.navigateUp()

                    is BaseEvent.SnackMessage ->
                        snackbarScope.showSnack(requireSnackbarHost(snackbarHostState), resources.getString(event.text))

                    is BaseEvent.ShowOkSnack ->
                        snackbarScope.showOkSnack(
                            snackbarHostState = requireSnackbarHost(snackbarHostState),
                            message = resources.getString(event.text),
                            actionLabel = resources.getString(android.R.string.ok),
                            onOkClick = { viewModel.onOkSnackButtonClicked(event.actionCode) },
                        )

                    is BaseEvent.StartActivity.ActionView ->
                        context.startActivity(Intent(Intent.ACTION_VIEW, event.uriString.toUri()))

                    is BaseEvent.StartActivity.ActionSend ->
                        context.startActivity(
                            Intent(Intent.ACTION_SEND).apply {
                                putExtra(Intent.EXTRA_TEXT, event.extraText)
                                type = "text/plain"
                            }
                        )

                    is BaseEvent.StartActivity.AppDetails ->
                        context.startActivity(
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${event.packageName}".toUri())
                        )

                    is BaseEvent.ToastMessage ->
                        Toast.makeText(context, resources.getString(event.text), Toast.LENGTH_LONG).show()

                    is BaseEvent.PurchaseProduct ->
                        (activity as? BillingActivityInterface)?.purchaseProduct(event.productId)
                }
            }
        }
        if (isSheet) {
            handleEvents()
        } else {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { handleEvents() }
        }
    }
}

private fun requireSnackbarHost(snackbarHostState: SnackbarHostState?): SnackbarHostState {
    return checkNotNull(snackbarHostState) { "The destination shows no snackbars" }
}

private fun CoroutineScope.showSnack(snackbarHostState: SnackbarHostState, message: String) {
    launch {
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar(message, duration = SnackbarDuration.Long)
    }
}

private fun CoroutineScope.showOkSnack(
    snackbarHostState: SnackbarHostState,
    message: String,
    actionLabel: String,
    onOkClick: () -> Unit,
) {
    launch {
        snackbarHostState.currentSnackbarData?.dismiss()
        val result = snackbarHostState.showSnackbar(
            message = message,
            actionLabel = actionLabel,
            duration = SnackbarDuration.Indefinite,
        )
        if (result == SnackbarResult.ActionPerformed) {
            onOkClick()
        }
    }
}

/**
 * Navigates only from the destination's own entry: another navigation may have already left it,
 * e.g. after a double tap.
 */
private fun NavController.navigateSafely(event: BaseEvent.Navigate, entry: NavBackStackEntry) {
    if (currentBackStackEntry?.id != entry.id) return
    navigate(event.route) {
        event.popUpTo?.let { popUpToClass ->
            @Suppress("UNCHECKED_CAST")
            popUpTo(popUpToClass as KClass<Any>) { inclusive = event.isPopUpToInclusive }
            // Navigating to the screen that the others are closed up to goes back to it, not to a copy of it
            launchSingleTop = true
        }
    }
}
