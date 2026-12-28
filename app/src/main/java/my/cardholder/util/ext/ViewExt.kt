package my.cardholder.util.ext

import android.content.Context
import android.graphics.BitmapFactory
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.navigation.fragment.FragmentNavigator
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputLayout
import my.cardholder.util.LogoLoader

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

fun View.setupUniqueTransitionName(uniqueSuffix: Long) {
    ViewCompat.setTransitionName(this, transitionName.format(uniqueSuffix))
}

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

fun List<View>.toNavExtras(): FragmentNavigator.Extras {
    val sharedElements = this.associateWith { view -> view.transitionName }
    return FragmentNavigator.Extras.Builder()
        .addSharedElements(sharedElements)
        .build()
}

fun ImageView.setBitmapFromAssets(fileName: String) {
    runCatching {
        val inputStream = context.assets.open(fileName)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        inputStream.close()
        setImageBitmap(bitmap)
    }
}

fun ImageView.loadLogoImage(
    logoUrl: String?,
    @DrawableRes defaultDrawableRes: Int,
) {
    setImageResource(defaultDrawableRes)
    logoUrl?.ifEmpty { null }
        ?.let {
            val sizePx = dpToPx(128)
            val paddingPx = dpToPx(8)
            val cornerRadiusPx = dpToPx(16)
            LogoLoader(context).load(
                imageUrl = logoUrl,
                sizePx = sizePx,
                paddingPx = paddingPx,
                cornerRadiusPx = cornerRadiusPx,
                onSuccess = { setImageDrawable(it) },
                onError = { setImageResource(defaultDrawableRes) }
            )
        }
}

fun RecyclerView.updateSpanCountIfRequired(count: Int) {
    (layoutManager as? GridLayoutManager)?.apply {
        if (spanCount != count) {
            spanCount = count
            // Item decorations may depend on the number of columns (e.g. stacked cards).
            this@updateSpanCountIfRequired.invalidateItemDecorations()
        }
    }
}

fun TextInputLayout.showSoftInput() {
    requestFocus()
    (context?.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
        ?.showSoftInput(editText, InputMethodManager.SHOW_IMPLICIT)
}
