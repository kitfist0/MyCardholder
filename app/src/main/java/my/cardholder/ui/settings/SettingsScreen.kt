package my.cardholder.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.theme.CardholderTheme

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    snackbarHostState: SnackbarHostState,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onHeaderClick = viewModel::onHeaderClicked,
        onItemClick = viewModel::onItemClicked,
        onOptionClick = viewModel::onItemOptionClicked,
    )
}

@Composable
private fun SettingsContent(
    state: SettingsState,
    snackbarHostState: SnackbarHostState,
    onHeaderClick: () -> Unit,
    onItemClick: (SettingId) -> Unit,
    onOptionClick: (SettingId, optionId: String) -> Unit,
) {
    // No scaffold: the screen has no top bar, and the bottom navigation of the activity is below it
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Box(modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 4.dp),
            ) {
                item(key = "header") {
                    SettingsHeader(
                        headerState = state.headerState,
                        onClick = onHeaderClick,
                    )
                }
                items(state.settingsItems, key = { it.id }) { item ->
                    SettingsItemCard(
                        item = item,
                        expanded = item.id == state.expandedItemId,
                        onClick = { onItemClick(item.id) },
                        onOptionClick = { optionId -> onOptionClick(item.id, optionId) },
                    )
                }
            }
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun SettingsHeader(
    headerState: SettingsState.HeaderState,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Row(
            modifier = Modifier
                .height(90.dp)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (headerState.cloudSyncEnabled) {
                    headerState.cloudName.orEmpty()
                } else {
                    stringResource(R.string.settings_cloud_sync_switch_off_text)
                },
                modifier = Modifier.weight(1f),
                // As in the XML header, only the icon has the container's content color
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.width(16.dp))
            Icon(
                painter = painterResource(
                    if (headerState.cloudSyncEnabled) R.drawable.ic_cloud_on else R.drawable.ic_cloud_off
                ),
                contentDescription = null,
            )
        }
    }
}

@Composable
private fun SettingsItemCard(
    item: SettingsItem,
    expanded: Boolean,
    onClick: () -> Unit,
    onOptionClick: (optionId: String) -> Unit,
) {
    val containerColor by animateColorAsState(
        targetValue = if (expanded) {
            MaterialTheme.colorScheme.surfaceContainer
        } else {
            MaterialTheme.colorScheme.background
        },
        label = "settingsItemContainerColor",
    )
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "settingsItemArrowRotation",
    )
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor),
    ) {
        Column(modifier = Modifier.padding(vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(item.iconRes),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .size(24.dp),
                    // As colorControlNormal the icons are tinted with
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(item.id.getTitle()),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                )
                if (item.options.isNotEmpty()) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_down),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .size(24.dp)
                            .rotate(arrowRotation),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    item.options.forEach { option ->
                        SettingsOption(
                            option = option,
                            onClick = { onOptionClick(option.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsOption(
    option: SettingsItem.Option,
    onClick: () -> Unit,
) {
    Text(
        text = option.title,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 32.dp, vertical = 16.dp),
        fontWeight = if (option.selected) FontWeight.Bold else FontWeight.Normal,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Preview(name = "Light")
@Composable
private fun SettingsContentLightPreview() {
    CardholderTheme(darkTheme = false) {
        SettingsPreviewContent(cloudSyncEnabled = false, expandedItemId = null)
    }
}

@Preview(name = "Dark, sync on, theme expanded")
@Composable
private fun SettingsContentDarkPreview() {
    CardholderTheme(darkTheme = true) {
        SettingsPreviewContent(cloudSyncEnabled = true, expandedItemId = SettingId.THEME)
    }
}

@Composable
private fun SettingsPreviewContent(cloudSyncEnabled: Boolean, expandedItemId: SettingId?) {
    SettingsContent(
        state = SettingsState(
            headerState = SettingsState.HeaderState(
                cloudSyncEnabled = cloudSyncEnabled,
                cloudName = "Google Drive".takeIf { cloudSyncEnabled },
            ),
            settingsItems = SettingId.entries.map { id ->
                SettingsItem(
                    id = id,
                    iconRes = id.getImageRes(),
                    options = if (id == SettingId.THEME) {
                        listOf("light", "dark", "system").map {
                            SettingsItem.Option(id = it, title = it, selected = it == "system")
                        }
                    } else {
                        emptyList()
                    },
                )
            },
            expandedItemId = expandedItemId,
        ),
        snackbarHostState = remember { SnackbarHostState() },
        onHeaderClick = {},
        onItemClick = {},
        onOptionClick = { _, _ -> },
    )
}
