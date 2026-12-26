package my.cardholder.ui.cloud.logout

import my.cardholder.data.model.CloudProvider

sealed class CloudLogoutState {
    data class Default(
        val selectedCloudProvider: CloudProvider,
        val accountName: String,
    ) : CloudLogoutState()

    data object Loading : CloudLogoutState()
}
