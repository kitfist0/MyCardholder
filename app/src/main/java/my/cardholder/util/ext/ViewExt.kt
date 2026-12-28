package my.cardholder.util.ext

import android.graphics.BitmapFactory
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

fun TextView.setStartEndCompoundDrawables(
    @DrawableRes startDrawableResId: Int? = null,
    @DrawableRes endDrawableResId: Int? = null,
) {
    val startDrawable = startDrawableResId?.let { ContextCompat.getDrawable(context, it) }
    val endDrawable = endDrawableResId?.let { ContextCompat.getDrawable(context, it) }
    setCompoundDrawablesRelativeWithIntrinsicBounds(startDrawable, null, endDrawable, null)
}

fun View.makeItFiftyPercentMoreTransparentIf(condition: Boolean) {
    alpha = if (condition) 0.5f else 1.0f
}

fun View.dpToPx(sizeDp: Int): Int = (sizeDp * resources.displayMetrics.density).toInt()

fun View.updateVerticalPaddingAfterApplyingWindowInsets(
    top: Boolean = true,
    bottom: Boolean = true,
) {
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, windowInsets ->
        val bars = windowInsets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
        view.updatePadding(
            top = if (top) bars.top else 0,
            bottom = if (bottom) bars.bottom else 0,
        )
        windowInsets
    }
}

fun ImageView.setBitmapFromAssets(fileName: String) {
    runCatching {
        val inputStream = context.assets.open(fileName)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        inputStream.close()
        setImageBitmap(bitmap)
    }
}
