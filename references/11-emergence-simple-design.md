# Chapter 12 — Emergence & Simple Design (Kotlin)

> Good design can **emerge** from following a few disciplined rules. Kent Beck's
> **four rules of simple design**, in priority order, get you most of the way to
> clean, well-designed code.

A design is "simple" if it, in order of importance:

1. **Runs all the tests.**
2. **Contains no duplication.**
3. **Expresses the intent of the programmer.**
4. **Minimizes the number of classes and methods.**

## Rule 1 — Runs all the tests

A design must produce a system that works as intended. And a system that is
*testable* pushes you toward better design: to make classes testable you give
them single responsibilities and inject their dependencies (SRP + DIP). **Making
our system testable pushes us toward smaller, more cohesive, decoupled code.**
So: write tests, run them continuously, and keep them green.

```kotlin
@Test fun `tax is 0 for exempt items`() =
    assertEquals(Money.ZERO, taxPolicy.taxFor(exemptItem()))
```

## Rules 2–4 — Refactor (with the tests as your safety net)

Once you have passing tests, you can refactor without fear. On *every* small
improvement, apply rules 2–4.

### Rule 2 — No duplication

Duplication is the primary enemy of a well-designed system: it's extra work,
extra risk, extra complexity. Eliminate even small, subtle duplication.

```kotlin
// ❌ duplicated bounds-handling logic
fun scaleToOneDimension(desired: Float, imageDim: Float) { /* …same guard… */ }
fun scaleToFit(width: Float, height: Float) { /* …same guard repeated… */ }

// ✅ extract the shared logic once (Template Method / a private helper)
private fun scaleClampingTo(max: Float, value: Float): Float =
    value.coerceAtMost(max)
```

Kotlin tools for removing duplication without boilerplate: **extension
functions**, **default arguments** (collapse overloads), **higher-order /
`inline` functions**, **generics**, and `data class` `copy`.

```kotlin
// One generic helper replaces N near-identical "find or throw" methods
fun <T> Iterable<T>.firstOr(error: () -> Nothing): (predicate: (T) -> Boolean) -> T =
    { predicate -> firstOrNull(predicate) ?: error() }
```

### Rule 3 — Expressive

Code is read far more than it's written. Make intent obvious:

- Good **names** (chapter 2).
- **Small functions and classes** (chapters 3, 10).
- Use **standard nomenclature** — pattern names (`Factory`, `Decorator`,
  `Strategy`) communicate design at a glance.
- Well-written **tests** are the best documentation of intent.

```kotlin
// ❌ correct but mute
fun p(o: Order) = o.i.sumOf { it.p * it.q } * 1.21

// ✅ says what it means
fun totalWithVat(order: Order): Money =
    order.lineItems.sumOf { it.subtotal() } * VAT_MULTIPLIER
```

The best way to get expressive code: **care.** Take the extra minute after it
works to make it readable, then leave it cleaner than you found it.

### Rule 4 — Minimal classes and methods

Eliminating duplication and being expressive can be taken too far, spawning
tiny, pointless classes and interfaces. This rule keeps the count down:
**don't be dogmatic.** Avoid pointless dogma like "an interface for every
class" or one-method classes for their own sake. This is the *lowest* priority —
never sacrifice tests, deduplication, or expressiveness to reduce the count.

```kotlin
// ❌ over-abstracted: an interface + impl + factory for a pure function
interface Adder { fun add(a: Int, b: Int): Int }
class RealAdder : Adder { override fun add(a: Int, b: Int) = a + b }

// ✅ just a function
fun add(a: Int, b: Int) = a + b
```

## How emergence works in practice

The loop is: **make it pass → refactor → repeat**, applying the four rules on
each cycle. Incremental refactoring under a strong test suite is how good design
*emerges* — you don't have to foresee it all up front. Knowledge of patterns and
principles lets you *recognize* the better design once the tests free you to
chase it.

## Checklist

- [ ] Do **all** the tests pass right now?
- [ ] Is every piece of knowledge expressed **exactly once** (no duplication)?
- [ ] Does the code clearly express intent (names, small units, standard terms)?
- [ ] No needless classes/interfaces created just to satisfy a rule?
- [ ] Did you refactor *after* green, leaving it cleaner than you found it?
