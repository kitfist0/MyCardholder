package my.cardholder.ui.navigation

import androidx.lifecycle.SavedStateHandle
import kotlin.reflect.KProperty1

/*
 * A screen's argument, read by the property of its route that it is passed as. Unlike
 * SavedStateHandle.toRoute, it needs no android.os.Bundle, so view models read their
 * arguments the same way in unit tests.
 */

fun <T : Any> SavedStateHandle.requireArgument(property: KProperty1<*, T>): T {
    return checkNotNull(get<T>(property.name)) { "Missing argument ${property.name}" }
}

fun <T : Any> SavedStateHandle.argument(property: KProperty1<*, T>, defaultValue: T): T {
    return get<T>(property.name) ?: defaultValue
}
