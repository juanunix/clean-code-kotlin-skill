package com.acme.orders.domain

/** Loyalty tiers. An enum, not an int constant (chapter 6 / chapter 16). */
enum class Tier { STANDARD, SILVER, GOLD }

/**
 * A customer. A [data class] is the right tool for a value-holder with no real
 * behavior (chapter 6: DTO/value), but the small predicate below keeps callers
 * from reaching into the fields and re-deriving the same condition everywhere
 * (chapter 17 G14 "feature envy").
 */
data class Customer(
    val id: CustomerId,
    val tier: Tier,
    val isActive: Boolean,
) {
    fun isEligibleForLoyaltyDiscount(): Boolean = isActive && tier != Tier.STANDARD
}
