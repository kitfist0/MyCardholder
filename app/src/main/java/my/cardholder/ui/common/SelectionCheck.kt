package my.cardholder.ui.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import my.cardholder.R

/**
 * The check at the end of a selectable card.
 * The check moves between the cards, so it fades and scales in and out.
 */
@Composable
fun SelectionCheck(visible: Boolean) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(),
        exit = fadeOut() + scaleOut(),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_done),
            contentDescription = null,
            modifier = Modifier.padding(start = 16.dp),
            // As colorControlNormal the icon is tinted with
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
