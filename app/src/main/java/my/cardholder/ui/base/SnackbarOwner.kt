package my.cardholder.ui.base

import my.cardholder.util.Text

/** A screen that shows the snackbars of [BaseEvent.SnackMessage] and [BaseEvent.ShowOkSnack] */
interface SnackbarOwner {
    fun showSnack(text: Text)
    fun showOkSnack(text: Text, actionCode: Int)
}
