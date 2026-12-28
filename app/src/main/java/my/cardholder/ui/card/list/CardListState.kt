package my.cardholder.ui.card.list

import my.cardholder.data.model.CardAndCategory

sealed class CardListState {
    /** Until the cards are loaded, so that the empty list isn't shown meanwhile */
    data object Loading : CardListState()

    data object Empty : CardListState()

    data class Success(
        val cardsAndCategories: List<CardAndCategory>,
        val spanCount: Int,
    ) : CardListState()
}
