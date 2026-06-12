package com.acme.orders.domain

/**
 * A tokenized payment card. We never hold the PAN — only an opaque token issued
 * by the payment provider (chapter 8: the vendor's concept, kept at our boundary
 * in our own clean type).
 */
@JvmInline
value class Card(val token: String) {
    init {
        require(token.isNotBlank()) { "Card token must not be blank" }
    }

    /**
     * The last four digits shown to humans; we never display the full token.
     * Defined once here so callers don't repeat `takeLast(4)` (chapter 12 DRY;
     * chapter 17 G25: the magic `4` becomes a named constant).
     */
    val lastFour: String get() = token.takeLast(LAST_FOUR_DIGITS)

    companion object {
        private const val LAST_FOUR_DIGITS = 4
    }
}
