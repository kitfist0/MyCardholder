package my.cardholder.ui.navigation

import kotlinx.serialization.Serializable
import my.cardholder.data.model.Card
import my.cardholder.data.model.Category

/*
 * Type-safe routes of the app's screens and sheets. Their properties are the screens' arguments,
 * which their view models read with requireArgument and argument.
 */

@Serializable
data object CardListRoute

@Serializable
data object CardSearchRoute

/** [cardId] is an existing card to scan a new barcode for; [Card.NEW_CARD_ID] adds a new card instead */
@Serializable
data class CardScanRoute(val cardId: Long = Card.NEW_CARD_ID)

/** [cardId] is an existing card to scan a new barcode for; [Card.NEW_CARD_ID] adds a new card instead */
@Serializable
data class PermissionRoute(val cardId: Long = Card.NEW_CARD_ID)

/** [cardId] is an existing card to scan a new barcode for; [Card.NEW_CARD_ID] adds a new card instead */
@Serializable
data class CardCropRoute(val imageUri: String, val cardId: Long = Card.NEW_CARD_ID)

/** [openCardEdit] is for a card added manually, which is empty until it is edited */
@Serializable
data class CardDisplayRoute(val cardId: Long, val openCardEdit: Boolean = false)

@Serializable
data class CardEditRoute(val cardId: Long)

@Serializable
data class CardCommentRoute(val cardId: Long)

@Serializable
data class CardContentRoute(val cardId: Long)

@Serializable
data object CardLogoRoute

@Serializable
data class CardZoomRoute(val cardId: Long)

@Serializable
data class DeleteCardRoute(val cardId: Long)

@Serializable
data class CardBackupRoute(val showOnlyImportButtons: Boolean = false)

@Serializable
data object CategoryListRoute

/** [categoryId] is [Category.NEW_CATEGORY_ID] for a new category */
@Serializable
data class CategoryEditRoute(val categoryId: Long)

@Serializable
data class DeleteCategoryRoute(val categoryId: Long)

@Serializable
data object SettingsRoute

@Serializable
data object CloudLoginRoute

@Serializable
data object CloudLogoutRoute

@Serializable
data class LogoutConfirmationRoute(val accountName: String)

@Serializable
data object PaymentOptionsRoute

@Serializable
data object PaymentDetailsRoute

@Serializable
data class PaymentErrorRoute(val errorText: String)

@Serializable
data object InfoRoute

@Serializable
data object SpecsRoute

@Serializable
data object CoffeeRoute
