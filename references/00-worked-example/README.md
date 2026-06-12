# Worked Example — `clean-orders`

A small but complete Gradle + Kotlin project that applies **every chapter** of
the skill at once. It's a tiny e-commerce *checkout* domain: price a cart, apply
a discount policy, charge a card, persist the order — each piece written the
clean way and cross-referenced to the chapter it demonstrates.

This is a **reference artifact**, not part of a build. Copy the tree into a real
project (or open it standalone) to compile and run it.

## Run it

```bash
./gradlew run            # execute Main.kt (sample checkout)
./gradlew test           # run the suite (JUnit 5 + kotlin.test + coroutines-test)
./gradlew check          # quality gate: ktlintCheck + detekt + test
./gradlew ktlintFormat   # auto-fix formatting (chapter 5)
```

> The Gradle wrapper (`gradlew`) and `application` plugin aren't bundled here to
> keep the artifact small; add `id("application")` + `mainClass` if you want
> `./gradlew run`. `test`, `ktlintCheck` and `detekt` work as-is once dropped
> into a project with a wrapper.

## Layered architecture (chapter 11 — dependencies point inward)

```
app  ──uses──▶  domain  ◀──implements──  infra
 │                                          │
 └── depends on abstractions it owns (PaymentGateway, OrderRepository)
     infra provides the concrete adapters; main wires them together
```

- **`domain/`** — pure business model. No frameworks, no I/O. Fully testable.
- **`app/`** — use cases + the boundary interfaces the app *owns*.
- **`infra/`** — adapters implementing those interfaces (fakes here; a real
  project swaps in Stripe/Postgres without touching `domain` or `app`).

## File → chapter map

| File | Demonstrates | Chapters |
|------|--------------|----------|
| `domain/Money.kt` | `BigDecimal` for money, immutable value object, validated factory | 6, 7, 17 (G26) |
| `domain/Percentage.kt` | Validated `value class`, fail-fast `require` | 6, 7 |
| `domain/Ids.kt` | Typed ids kill primitive obsession | 6, 17 |
| `domain/Card.kt` | Boundary concept kept in our own clean type | 8 |
| `domain/Customer.kt` | `data class` + behavior near data (no feature envy) | 6, 17 (G14) |
| `domain/Cart.kt` | Immutable collection, read-only view, "subtotal" stated once | 6, 12, 13 |
| `domain/DiscountPolicy.kt` | Strategy + Open/Closed + Null Object + composition | 6, 7, 10 |
| `domain/Order.kt` | Immutable record / DTO | 6 |
| `app/Boundaries.kt` | Owned abstractions, sealed `ChargeResult` | 7, 8, 10, 11 |
| `app/Checkout.kt` | Small functions, one level of abstraction, guard clauses, sealed result, DI | 3, 7, 10, 11 |
| `app/Main.kt` | Composition root: construction separated from use | 11 |
| `infra/InMemoryOrderRepository.kt` | Wrapped third-party collection, thread-safe | 8, 13 |
| `infra/FakePaymentGateway.kt` | Adapter / fake behind an interface | 8, 9 |
| `infra/LoggingPaymentGateway.kt` | Decorator via `by` delegation (cross-cutting concern) | 10, 11 |
| `test/TestData.kt` | Test-data builders = a domain-specific test language | 9 |
| `test/MoneyTest.kt` | One concept per test, boundary cases, backtick names | 9, 17 (T-series) |
| `test/CheckoutTest.kt` | Given-When-Then, injected `Clock`, fakes, FIRST | 9, 11 |
| `build.gradle.kts` + `detekt.yml` + `.editorconfig` | Enforced formatting/lint/static analysis | 5, 17 |

## The before / after that motivates it

Everything above is the **after**. Here is the kind of code it replaces — the
"works, but badly broken" first draft (chapter 14):

```kotlin
// ❌ BEFORE: one God-method; primitives everywhere; Double money; null/flags;
//    construction mixed with use; untestable (real Stripe + System clock inside).
class OrderManager {
    fun checkout(items: List<Array<Any>>, custType: Int, active: Boolean, card: String): Int {
        if (items.isEmpty()) return -1                       // magic error code
        var total = 0.0
        for (it in items) total += (it[1] as Double) * (it[2] as Int)  // Double money
        if (active && custType != 0) total = total * 0.85    // magic 0.85, custType==?
        val stripe = StripeClient(System.getenv("KEY"))      // construction in logic
        val ok = stripe.charge((total * 100).toInt(), card)  // boolean result
        if (!ok) return -2                                   // another error code
        Database.save(items, total)                          // static, untestable
        return 0
    }
}
```

Smells fixed (with the chapter that fixes each):

- `Array<Any>` / `custType: Int` / `card: String` → typed value objects & enums
  (6, 17 primitive obsession)
- `Double` money + `0.85` / `* 100` magic numbers → `Money`/`Percentage`/`BigDecimal`
  (17 G25/G26)
- `return -1/-2` error codes → sealed `CheckoutResult` (7)
- flag arg `active` + `custType != 0` → `customer.isEligibleForLoyaltyDiscount()`
  (3 no flags, 17 G28 encapsulate conditional)
- `new StripeClient(...)` inside the method → constructor-injected
  `PaymentGateway` (10 DIP, 11 separate construction from use)
- `Database.save` static → injected `OrderRepository` (8, 10)
- one 20-line God-method → small functions at one level of abstraction (3)
- untestable → `CheckoutTest` with a fixed `Clock` and fakes (9)

Read `13-successive-refinement.md` for how you'd get from the *before* to the
*after* in tiny, test-protected steps.
