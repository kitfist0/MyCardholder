package my.cardholder.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import my.cardholder.R

/**
 * Theme of the Compose screens, the same as Theme.MyCardholder of the XML screens.
 * Colors are read from colors.xml, so both themes keep one palette while the migration goes on.
 *
 * @param dynamicColor wallpaper colors, pass [DynamicColorsManager.isEnabled]; ignored before Android 12
 */
@Composable
fun CardholderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> darkCardholderColorScheme()
        else -> lightCardholderColorScheme()
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}

/** Colors left out here are Material 3 defaults, as in Theme.MyCardholder */
@Composable
private fun lightCardholderColorScheme(): ColorScheme = lightColorScheme(
    primary = colorResource(R.color.cardholder_color_primary_day),
    onPrimary = colorResource(R.color.cardholder_color_on_primary_day),
    primaryContainer = colorResource(R.color.cardholder_color_primary_container_day),
    onPrimaryContainer = colorResource(R.color.cardholder_color_on_primary_container_day),
    secondary = colorResource(R.color.cardholder_color_secondary_day),
    secondaryContainer = colorResource(R.color.cardholder_color_secondary_container_day),
    onSecondaryContainer = colorResource(R.color.cardholder_color_on_secondary_container_day),
    error = colorResource(R.color.cardholder_color_error_day),
    errorContainer = colorResource(R.color.cardholder_color_error_container_day),
    background = colorResource(R.color.cardholder_color_background_day),
    onBackground = colorResource(R.color.cardholder_color_on_background_day),
    surface = colorResource(R.color.cardholder_color_surface_day),
    onSurface = colorResource(R.color.cardholder_color_on_surface_day),
    surfaceVariant = colorResource(R.color.cardholder_color_surface_variant_day),
    onSurfaceVariant = colorResource(R.color.cardholder_color_on_surface_variant_day),
    surfaceContainerLowest = colorResource(R.color.cardholder_color_surface_container_lowest_day),
    surfaceContainerLow = colorResource(R.color.cardholder_color_surface_container_low_day),
    surfaceContainer = colorResource(R.color.cardholder_color_surface_container_day),
    surfaceContainerHigh = colorResource(R.color.cardholder_color_surface_container_high_day),
    surfaceContainerHighest = colorResource(R.color.cardholder_color_surface_container_highest_day),
    surfaceDim = colorResource(R.color.cardholder_color_surface_dim_day),
    surfaceBright = colorResource(R.color.cardholder_color_surface_bright_day),
    inverseSurface = colorResource(R.color.cardholder_color_inverse_surface_day),
    inverseOnSurface = colorResource(R.color.cardholder_color_inverse_on_surface_day),
    outline = colorResource(R.color.cardholder_color_outline_day),
    outlineVariant = colorResource(R.color.cardholder_color_outline_variant_day),
)

@Composable
private fun darkCardholderColorScheme(): ColorScheme = darkColorScheme(
    primary = colorResource(R.color.cardholder_color_primary_night),
    onPrimary = colorResource(R.color.cardholder_color_on_primary_night),
    primaryContainer = colorResource(R.color.cardholder_color_primary_container_night),
    onPrimaryContainer = colorResource(R.color.cardholder_color_on_primary_container_night),
    secondary = colorResource(R.color.cardholder_color_secondary_night),
    secondaryContainer = colorResource(R.color.cardholder_color_secondary_container_night),
    onSecondaryContainer = colorResource(R.color.cardholder_color_on_secondary_container_night),
    error = colorResource(R.color.cardholder_color_error_night),
    errorContainer = colorResource(R.color.cardholder_color_error_container_night),
    background = colorResource(R.color.cardholder_color_background_night),
    onBackground = colorResource(R.color.cardholder_color_on_background_night),
    surface = colorResource(R.color.cardholder_color_surface_night),
    onSurface = colorResource(R.color.cardholder_color_on_surface_night),
    surfaceVariant = colorResource(R.color.cardholder_color_surface_variant_night),
    onSurfaceVariant = colorResource(R.color.cardholder_color_on_surface_variant_night),
    surfaceContainerLowest = colorResource(R.color.cardholder_color_surface_container_lowest_night),
    surfaceContainerLow = colorResource(R.color.cardholder_color_surface_container_low_night),
    surfaceContainer = colorResource(R.color.cardholder_color_surface_container_night),
    surfaceContainerHigh = colorResource(R.color.cardholder_color_surface_container_high_night),
    surfaceContainerHighest = colorResource(R.color.cardholder_color_surface_container_highest_night),
    surfaceDim = colorResource(R.color.cardholder_color_surface_dim_night),
    surfaceBright = colorResource(R.color.cardholder_color_surface_bright_night),
    inverseSurface = colorResource(R.color.cardholder_color_inverse_surface_night),
    inverseOnSurface = colorResource(R.color.cardholder_color_inverse_on_surface_night),
    outline = colorResource(R.color.cardholder_color_outline_night),
    outlineVariant = colorResource(R.color.cardholder_color_outline_variant_night),
)

@Preview(name = "Light")
@Composable
private fun CardholderThemeLightPreview() {
    CardholderTheme(darkTheme = false) { ThemePreviewContent() }
}

@Preview(name = "Dark")
@Composable
private fun CardholderThemeDarkPreview() {
    CardholderTheme(darkTheme = true) { ThemePreviewContent() }
}

@Composable
private fun ThemePreviewContent() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("MyCardholder", style = MaterialTheme.typography.titleLarge)
            Text("Body text", style = MaterialTheme.typography.bodyMedium)
            Button(onClick = {}) { Text("Button") }
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.medium) {
                Text("Primary container", modifier = Modifier.padding(12.dp))
            }
        }
    }
}
