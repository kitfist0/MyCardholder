package my.cardholder.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import my.cardholder.R
import my.cardholder.data.model.Card
import my.cardholder.data.model.Card.Companion.getColorInt
import my.cardholder.data.model.isSquare

/**
 * A card in a list to choose one from: a small card of its color with the kind of its barcode,
 * its name and, with [showContent], its number
 */
@Composable
fun CardRow(
    card: Card,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showContent: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.size(width = 55.dp, height = 35.dp),
            shape = RoundedCornerShape(6.dp),
            color = Color(card.getColorInt()),
            shadowElevation = 1.dp,
        ) {
            Box {
                Icon(
                    painter = painterResource(if (card.format.isSquare()) R.drawable.ic_qr_code else R.drawable.ic_barcode),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(4.dp)
                        .size(20.dp)
                        .background(Color.White),
                    tint = Color.Black,
                )
            }
        }
        Column(modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = card.name,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (showContent) {
                Text(
                    text = card.content,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
