package my.cardholder.ui.cloud.login

import my.cardholder.data.model.CloudProvider

data class CloudProviderState(
    val cloudProvider: CloudProvider,
    val isSelected: Boolean,
    val isAvailable: Boolean,
)

/** The providers stay shown while loading, as they were chosen before */
data class CloudLoginState(
    val cloudProviderStates: List<CloudProviderState> = emptyList(),
    val isLoading: Boolean = true,
)
