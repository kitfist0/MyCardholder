package my.cardholder.ui.common

import androidx.annotation.DrawableRes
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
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

@Composable
fun BottomSheetTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.bottom_sheet_view_padding)),
        style = MaterialTheme.typography.titleSmall,
    )
}

@Composable
fun BottomSheetButton(
    text: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    color: Color = LocalContentColor.current,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.bottom_sheet_button_height))
            .clickable(onClick = onClick)
            .padding(horizontal = dimensionResource(R.dimen.bottom_sheet_view_padding)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = color,
        )
        Spacer(Modifier.width(dimensionResource(R.dimen.bottom_sheet_button_drawable_padding)))
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
