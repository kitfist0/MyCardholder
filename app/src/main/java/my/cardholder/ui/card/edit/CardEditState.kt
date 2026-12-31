package my.cardholder.ui.card.edit

import androidx.annotation.ColorInt
import my.cardholder.data.model.Card
import my.cardholder.data.model.Card.Companion.getColorInt
import my.cardholder.data.model.LogoSuggestion
import my.cardholder.data.model.SupportedFormat
import java.io.File

sealed class CardEditState {
    data object Loading : CardEditState()

    data class Success(
        val barcodeFile: File?,
        val cardName: String,
        val cardNameIsEmpty: Boolean = false,
        val cardContent: String,
        /** Null when the card has no category */
        val cardCategoryName: String?,
        val cardCategoryNames: List<String>,
        val cardComment: String,
        val cardColor: CardColor,
        val cardColors: List<CardColor> = CARD_COLORS,
        val cardLogo: String,
        /** Offered while the card has no logo */
        val logoSuggestions: List<LogoSuggestion> = emptyList(),
        val barcodeFormatName: String,
        val barcodeFormatNames: List<String> = SupportedFormat.entries.map { it.toString() },
    ) : CardEditState()
}

/** A color of a card: its [code], as it's saved and shown, and its [value] to draw it with */
data class CardColor(val code: String, @param:ColorInt val value: Int) {

    constructor(code: String) : this(code, getColorInt(code))
}

private val CARD_COLORS = Card.COLORS.map(::CardColor)
