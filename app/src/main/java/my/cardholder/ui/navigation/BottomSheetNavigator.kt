package my.cardholder.ui.navigation

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.FloatingWindow
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavDestinationBuilder
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.Navigator
import androidx.navigation.NavigatorState
import androidx.navigation.compose.LocalOwnersProvider
import androidx.navigation.get
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.reflect.KClass

/**
 * Shows destinations in Material 3 modal bottom sheets over the screen they are opened from,
 * as [androidx.navigation.compose.DialogNavigator] does in dialogs. Navigation Compose has no
 * such destinations of its own. Add it to the nav controller and show its sheets with [BottomSheetHost].
 */
@Navigator.Name("bottomSheet")
class BottomSheetNavigator : Navigator<BottomSheetNavigator.Destination>() {

    /** Whether the nav controller has attached it, in a state that the sheet host observes */
    private var isAttachedState by mutableStateOf(false)

    /** Empty until the navigator is attached, which happens when the nav host sets its graph */
    internal val backStack: StateFlow<List<NavBackStackEntry>>
        get() = if (isAttachedState) state.backStack else MutableStateFlow(emptyList())

    /** The sheets popped but still hiding */
    internal val transitionsInProgress: StateFlow<Set<NavBackStackEntry>>
        get() = if (isAttachedState) state.transitionsInProgress else MutableStateFlow(emptySet())

    override fun onAttach(state: NavigatorState) {
        super.onAttach(state)
        isAttachedState = true
    }

    override fun navigate(entries: List<NavBackStackEntry>, navOptions: NavOptions?, navigatorExtras: Extras?) {
        entries.forEach { entry -> state.push(entry) }
    }

    override fun createDestination(): Destination {
        return Destination(this) {}
    }

    override fun popBackStack(popUpTo: NavBackStackEntry, savedState: Boolean) {
        // The popped sheets stay in transition until they are hidden
        state.popWithTransition(popUpTo, savedState)
    }

    internal fun dismiss(entry: NavBackStackEntry) {
        popBackStack(entry, false)
    }

    internal fun onSheetHidden(entry: NavBackStackEntry) {
        state.markTransitionComplete(entry)
    }

    /** A floating window, so that the screen under the sheet stays started and visible */
    @NavDestination.ClassType(Composable::class)
    class Destination(
        navigator: BottomSheetNavigator,
        internal val content: @Composable (NavBackStackEntry) -> Unit,
    ) : NavDestination(navigator), FloatingWindow
}

class BottomSheetNavigatorDestinationBuilder(
    private val bottomSheetNavigator: BottomSheetNavigator,
    route: KClass<*>,
    private val content: @Composable (NavBackStackEntry) -> Unit,
) : NavDestinationBuilder<BottomSheetNavigator.Destination>(bottomSheetNavigator, route, emptyMap()) {

    override fun instantiateDestination(): BottomSheetNavigator.Destination {
        return BottomSheetNavigator.Destination(bottomSheetNavigator, content)
    }
}

/** A destination of route [T] shown in a bottom sheet */
inline fun <reified T : Any> NavGraphBuilder.bottomSheet(
    noinline content: @Composable (NavBackStackEntry) -> Unit,
) {
    destination(BottomSheetNavigatorDestinationBuilder(provider[BottomSheetNavigator::class], T::class, content))
}

/** Shows the sheets of [navigator], each one hiding with its animation when it is popped */
@Composable
fun BottomSheetHost(navigator: BottomSheetNavigator) {
    val saveableStateHolder = rememberSaveableStateHolder()
    val backStack by navigator.backStack.collectAsStateWithLifecycle()
    val transitionsInProgress by navigator.transitionsInProgress.collectAsStateWithLifecycle()
    val hidingSheets = transitionsInProgress.filter { entry -> entry !in backStack }
    (backStack + hidingSheets).forEach { entry ->
        key(entry.id) {
            BottomSheetEntry(
                entry = entry,
                isPopped = entry in hidingSheets,
                navigator = navigator,
                saveableStateHolder = saveableStateHolder,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BottomSheetEntry(
    entry: NavBackStackEntry,
    isPopped: Boolean,
    navigator: BottomSheetNavigator,
    saveableStateHolder: SaveableStateHolder,
) {
    val destination = entry.destination as BottomSheetNavigator.Destination
    // The sheets are short, so they open fully as the Material bottom sheets of the views did
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    if (isPopped) {
        // Popped by navigation, not by the user who has already hidden it
        LaunchedEffect(Unit) {
            sheetState.hide()
            navigator.onSheetHidden(entry)
        }
    }
    DisposableEffect(entry) {
        onDispose { navigator.onSheetHidden(entry) }
    }
    val dismissRequestListeners = remember { DismissRequestListeners() }
    ModalBottomSheet(
        onDismissRequest = {
            if (!isPopped) {
                dismissRequestListeners.notifyListeners()
                navigator.dismiss(entry)
            }
        },
        sheetState = sheetState,
        dragHandle = null,
    ) {
        // The entry is the view model store and lifecycle owner of the sheet content
        entry.LocalOwnersProvider(saveableStateHolder) {
            CompositionLocalProvider(LocalDismissRequestListeners provides dismissRequestListeners) {
                destination.content(entry)
            }
        }
    }
}

private class DismissRequestListeners {
    private val listeners = mutableListOf<() -> Unit>()

    fun add(listener: () -> Unit) = listeners.add(listener)

    fun remove(listener: () -> Unit) = listeners.remove(listener)

    fun notifyListeners() = listeners.toList().forEach { it() }
}

private val LocalDismissRequestListeners = staticCompositionLocalOf<DismissRequestListeners?> { null }

/**
 * Calls [onDismissRequest] when the user closes the sheet this is composed in, by a swipe, a tap
 * outside of it or back, just before it is popped. Navigating from the sheet does not call it.
 */
@Composable
fun BottomSheetDismissRequestEffect(onDismissRequest: () -> Unit) {
    val listeners = checkNotNull(LocalDismissRequestListeners.current) { "Not in a bottom sheet destination" }
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)
    DisposableEffect(listeners) {
        val listener = { currentOnDismissRequest() }
        listeners.add(listener)
        onDispose { listeners.remove(listener) }
    }
}
