package my.cardholder.ui.settings

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.collections.indexOfFirst
import kotlin.collections.toMutableList
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import my.cardholder.BuildConfig
import my.cardholder.R
import my.cardholder.data.SettingsRepository
import my.cardholder.data.model.AppTheme
import my.cardholder.data.model.NumOfColumns
import my.cardholder.theme.DynamicColorsManager
import my.cardholder.ui.base.BaseViewModel
import my.cardholder.ui.navigation.CardBackupRoute
import my.cardholder.ui.navigation.CategoryListRoute
import my.cardholder.ui.navigation.CloudLoginRoute
import my.cardholder.ui.navigation.CloudLogoutRoute
import my.cardholder.ui.navigation.CoffeeRoute
import my.cardholder.ui.navigation.InfoRoute
import my.cardholder.ui.navigation.PaymentOptionsRoute

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    dynamicColorsManager: DynamicColorsManager,
) : BaseViewModel() {

    private companion object {
        const val OPTION_ON = "on"
        const val OPTION_OFF = "off"
    }

    private val _state = MutableStateFlow(
        SettingsState(
            headerState = SettingsState.HeaderState(false),
            settingsItems = SettingId.entries
                // Dynamic colors are supported since Android 12
                .filter { it != SettingId.DYNAMIC_COLORS || dynamicColorsManager.isAvailable }
                // The subscription screen is not connected to billing yet, so it is only for testing
                .filter { it != SettingId.SUPPORT || BuildConfig.DEBUG }
                .map {
                SettingsItem(
                    id = it,
                    iconRes = it.getImageRes(),
                )
            },
        )
    )
    val state = _state.asStateFlow()

    init {
        settingsRepository.cloudSyncEnabled
            .onEach { isEnabled ->
                val cloudName = if (isEnabled) {
                    settingsRepository.cloudProvider.first().cloudName
                } else {
                    null
                }
                _state.update {
                    it.copy(
                        headerState = SettingsState.HeaderState(isEnabled, cloudName)
                    )
                }
            }
            .launchIn(viewModelScope)

        settingsRepository.appTheme
            .onEach { theme ->
                updateState(
                    predicate = { item -> item.id == SettingId.THEME },
                    update = {
                        SettingsItem(
                            id = SettingId.THEME,
                            iconRes = when (theme) {
                                AppTheme.DARK -> R.drawable.ic_dark_mode
                                AppTheme.LIGHT -> R.drawable.ic_light_mode
                                AppTheme.SYSTEM -> R.drawable.ic_routine
                            },
                            options = AppTheme.entries.map {
                                SettingsItem.Option(
                                    id = it.name,
                                    title = it.name.lowercase(),
                                    selected = theme.name == it.name,
                                )
                            }
                        )
                    }
                )
            }
            .launchIn(viewModelScope)

        settingsRepository.dynamicColorsEnabled
            .onEach { isEnabled ->
                updateState(
                    predicate = { item -> item.id == SettingId.DYNAMIC_COLORS },
                    update = { item ->
                        item.copy(
                            iconRes = if (isEnabled) R.drawable.ic_palette else R.drawable.ic_palette_off,
                            options = listOf(OPTION_ON, OPTION_OFF).map { option ->
                                SettingsItem.Option(
                                    id = option,
                                    title = option,
                                    selected = (option == OPTION_ON) == isEnabled,
                                )
                            }
                        )
                    }
                )
            }
            .launchIn(viewModelScope)

        settingsRepository.numOfColumns
            .onEach { numOfColumns ->
                updateState(
                    predicate = { item -> item.id == SettingId.COLUMNS },
                    update = {
                        SettingsItem(
                            id = SettingId.COLUMNS,
                            iconRes = when (numOfColumns) {
                                NumOfColumns.ONE -> R.drawable.ic_list_single_column
                                NumOfColumns.TWO -> R.drawable.ic_list_multi_column
                                NumOfColumns.THREE -> R.drawable.ic_list_three_column
                            },
                            options = NumOfColumns.entries.map {
                                SettingsItem.Option(
                                    id = it.name,
                                    title = it.intValue.toString(),
                                    selected = numOfColumns.name == it.name,
                                )
                            }
                        )
                    }
                )
            }
            .launchIn(viewModelScope)
    }

    fun onHeaderClicked() {
        collapseItems()
        viewModelScope.launch {
            if (settingsRepository.cloudSyncEnabled.first()) {
                navigate(CloudLogoutRoute)
            } else {
                navigate(CloudLoginRoute)
            }
        }
    }

    /** Shows or hides the options of the item, or opens the item's screen if it has no options */
    fun onItemClicked(settingId: SettingId) {
        val item = _state.value.settingsItems.firstOrNull { it.id == settingId } ?: return
        if (item.options.isNotEmpty()) {
            _state.update {
                it.copy(expandedItemId = if (it.expandedItemId == settingId) null else settingId)
            }
        } else {
            collapseItems()
            openScreenOf(settingId)
        }
    }

    private fun openScreenOf(settingId: SettingId) {
        when (settingId) {
            SettingId.CATEGORIES ->
                navigate(CategoryListRoute)

            SettingId.BACKUP ->
                navigate(CardBackupRoute())

            SettingId.SUPPORT ->
                navigate(PaymentOptionsRoute)

            SettingId.COFFEE ->
                navigate(CoffeeRoute)

            SettingId.ABOUT ->
                navigate(InfoRoute)

            else -> {
            }
        }
    }

    fun onItemOptionClicked(settingId: SettingId, optionId: String) {
        collapseItems()
        when (settingId) {
            SettingId.THEME ->
                viewModelScope.launch {
                    settingsRepository.setAppTheme(AppTheme.valueOf(optionId))
                }

            SettingId.DYNAMIC_COLORS ->
                viewModelScope.launch {
                    settingsRepository.setDynamicColorsEnabled(optionId == OPTION_ON)
                }

            SettingId.COLUMNS ->
                viewModelScope.launch {
                    settingsRepository.setNumOfColumns(NumOfColumns.valueOf(optionId))
                }

            else -> {
            }
        }
    }

    private fun collapseItems() {
        _state.update { it.copy(expandedItemId = null) }
    }

    private fun updateState(
        predicate: (SettingsItem) -> Boolean,
        update: (SettingsItem) -> SettingsItem,
    ) {
        _state.update {
            val prevList = it.settingsItems
            val index = prevList.indexOfFirst(predicate)
            val newList = if (index != -1) {
                prevList.toMutableList().apply { this[index] = update(this[index]) }
            } else {
                prevList
            }
            it.copy(settingsItems = newList)
        }
    }
}
