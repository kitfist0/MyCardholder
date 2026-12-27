package my.cardholder.ui.settings

data class SettingsState(
    val headerState: HeaderState,
    val settingsItems: List<SettingsItem>,
    /** The item whose options are shown, only one at a time */
    val expandedItemId: SettingId? = null,
) {
    data class HeaderState(
        val cloudSyncEnabled: Boolean,
        val cloudName: String? = null,
    )
}
