package my.cardholder.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import my.cardholder.R

/** Content of a bottom sheet, the same paddings as in the XML bottom sheets */
@Composable
fun BottomSheetColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.bottom_sheet_root_vertical_padding)),
        content = content,
    )
}

/** @param iconRes an untinted image shown before the text, e.g. a logo */
@Composable
fun BottomSheetTitle(
    text: String,
    @DrawableRes iconRes: Int? = null,
) {
    BottomSheetTitle(text = AnnotatedString(text), iconRes = iconRes)
}

/** @param iconRes an untinted image shown before the text, e.g. a logo */
@Composable
fun BottomSheetTitle(
    text: AnnotatedString,
    @DrawableRes iconRes: Int? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.bottom_sheet_view_padding)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (iconRes != null) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
            )
            Spacer(Modifier.width(dimensionResource(R.dimen.bottom_sheet_button_drawable_padding)))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}

@Composable
fun BottomSheetButton(
    text: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    enabled: Boolean = true,
    textColor: Color = LocalContentColor.current,
    // As colorControlNormal of the XML bottom sheets
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.bottom_sheet_button_height))
            .clickable(enabled = enabled, onClick = onClick)
            // The disabled content alpha of Material
            .alpha(if (enabled) 1f else 0.38f)
            .padding(horizontal = dimensionResource(R.dimen.bottom_sheet_view_padding)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = iconTint,
        )
        Spacer(Modifier.width(dimensionResource(R.dimen.bottom_sheet_button_drawable_padding)))
        // One line, as the button has the fixed height of the XML bottom sheet buttons
        Text(
            text = text,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
