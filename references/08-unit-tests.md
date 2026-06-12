# Chapter 9 — Unit Tests (Kotlin)

> Test code is just as important as production code. It must be kept as clean.
> Dirty tests are worse than no tests: they rot, and when they rot, the system
> rots with them.

## The Three Laws of TDD

1. You may not write production code until you have written a **failing** unit
   test.
2. You may not write more of a unit test than is sufficient to fail (a
   compilation failure counts).
3. You may not write more production code than is sufficient to pass the
   currently failing test.

These laws lock you into short red→green→refactor cycles, and you end up with
tests that cover essentially all your code.

## Keep tests clean — they enable change

The tests are what let you change production code fearlessly. If your tests are
dirty, you fear changing them, then you fear changing the code, and the whole
thing ossifies. **Clean tests are the key to a malleable system.**

The most important quality of a test is **readability**: clarity, simplicity,
and density of expression.

## The Build–Operate–Check (Given–When–Then) pattern

Structure each test in three visible parts:

```kotlin
@Test
fun `applies gold-tier discount to an active customer`() {
    // Given (build)
    val customer = Customer(tier = Tier.GOLD, isActive = true)
    val cart = Cart(items = listOf(item(price = 100.0)))

    // When (operate)
    val total = checkout.total(cart, customer)

    // Then (check)
    assertEquals(Money(85.0), total)
}
```

## One assert / one concept per test

Aim for a single concept per test. Multiple physical asserts are fine **if they
verify the same concept**; don't cram unrelated behaviors into one test.

```kotlin
// ❌ two concepts in one test → which one broke?
@Test fun userTest() {
    assertTrue(user.isActive)
    assertEquals("bob", user.name)
    assertEquals(0, user.orders.size)   // unrelated concern
}

// ✅ one concept each, names describe the behavior
@Test fun `new user starts active`() = assertTrue(newUser().isActive)
@Test fun `new user has no orders`() = assertTrue(newUser().orders.isEmpty())
```

Use Kotlin **backtick test names** to describe behavior in plain language —
they read as specifications.

## F.I.R.S.T.

- **Fast** — tests run quickly, so you run them often. Push slow I/O (DB,
  network) behind fakes.
- **Independent** — tests don't depend on each other or on order; no shared
  mutable state between them.
- **Repeatable** — same result every run, on any environment (no reliance on
  wall-clock, timezone, network). Inject a `Clock` instead of calling
  `Instant.now()`.
- **Self-validating** — a boolean pass/fail, no manual log inspection.
- **Timely** — written **just before** the production code they cover (TDD), so
  the code stays testable.

```kotlin
// ✅ Repeatable: time is injected, not read from the wall clock
class TokenService(private val clock: Clock) {
    fun isExpired(token: Token) = token.expiresAt <= clock.instant()
}

@Test fun `token is expired once its instant has passed`() {
    val fixedClock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC)
    val service = TokenService(fixedClock)

    val expired = Token(expiresAt = Instant.parse("2025-12-31T23:59:59Z"))

    assertTrue(service.isExpired(expired))
}
```

## Build a domain-specific testing language

Refactor repeated setup into expressive helper/builder functions so tests read
at the level of the domain, not the plumbing:

```kotlin
// Test data builder with sensible defaults; override only what matters
fun customer(
    tier: Tier = Tier.STANDARD,
    isActive: Boolean = true,
) = Customer(id = CustomerId(1), tier = tier, isActive = isActive)

@Test fun `inactive customers get no discount`() {
    val total = checkout.total(cartOf(price = 100.0), customer(isActive = false))
    assertEquals(Money(100.0), total)
}
```

## Tooling notes (Kotlin)

- **kotlin.test** gives a multiplatform-friendly assertion API
  (`assertEquals`, `assertTrue`, `assertFailsWith`).
- **JUnit 5** is the common JVM runner; `@Test`, `@BeforeEach`,
  `@ParameterizedTest`, `@Nested` for grouping.
- **Coroutines:** use `runTest { }` from `kotlinx-coroutines-test` and inject a
  `TestDispatcher` instead of `Dispatchers.Default`/`IO`.
- **Assertions:** libraries like AssertK / Kotest give fluent, readable
  assertions. **MockK** is the idiomatic Kotlin mocking library — but prefer
  hand-written **fakes** over mocks where practical; they're more readable and
  less brittle.
- **Exceptions:**

  ```kotlin
  assertFailsWith<InsufficientFundsException> { account.withdraw(Money(1_000)) }
  ```

```kotlin
@Test
fun `withdraw beyond balance is rejected`() = runTest {
    val account = Account(balance = Money(10))
    assertFailsWith<InsufficientFundsException> {
        account.withdraw(Money(50))
    }
}
```

## Checklist

- [ ] Written test-first (or at least alongside) the production code?
- [ ] Reads as Given–When–Then; one concept per test?
- [ ] Behavior-describing name (backticks) instead of `test1`?
- [ ] F.I.R.S.T.: fast, independent, repeatable (injected clock/dispatcher),
      self-validating?
- [ ] Setup factored into builders so the test reads at domain level?
- [ ] Tests kept as clean as production code (no rot, no duplication)?
