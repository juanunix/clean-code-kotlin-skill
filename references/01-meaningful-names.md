# Chapter 2 — Meaningful Names (Kotlin)

> A name should tell you **why it exists, what it does, and how it is used**.
> If a name needs a comment, the name does not reveal its intent.

## 1. Use intention-revealing names

❌ Cryptic — you have to decode it:

```kotlin
fun getThem(): List<IntArray> {
    val list1 = mutableListOf<IntArray>()
    for (x in theList) if (x[0] == 4) list1.add(x)
    return list1
}
```

✅ The names carry the meaning; the structure is identical but now it *reads*:

```kotlin
const val STATUS_VALUE = 0
const val FLAGGED = 4

fun flaggedCells(): List<Cell> =
    gameBoard.filter { cell -> cell.status == FLAGGED }
```

Even better in Kotlin, model the concept instead of an `IntArray`:

```kotlin
data class Cell(val status: Int) {
    val isFlagged: Boolean get() = status == FLAGGED
}

fun flaggedCells(): List<Cell> = gameBoard.filter { it.isFlagged }
```

## 2. Avoid disinformation

- Don't call something `accountList` unless it really is a `List`. Prefer
  `accounts`.
- Don't use names that vary in tiny ways (`XYZControllerForEfficientHandling`
  vs `XYZControllerForEfficientStorage`).
- Beware of lowercase `l` and uppercase `O` — they read as `1` and `0`.

```kotlin
val accounts: Set<Account>      // ✅ collection type not baked into the name
val accountGroup: List<Account> // ✅ only say "List" if it matters
```

## 3. Make meaningful distinctions

Noise words add nothing. `ProductInfo` / `ProductData` are indistinguishable;
`a1, a2, a3` carry no intent.

```kotlin
// ❌ noise words: Info, Data, the, an, variable, table
fun copyChars(a1: CharArray, a2: CharArray) { /* ... */ }

// ✅ roles are explicit
fun copyChars(source: CharArray, destination: CharArray) { /* ... */ }
```

## 4. Use pronounceable, searchable names

```kotlin
// ❌
val genymdhms: Long = 0  // generation date, year, month, day, hour, minute, second
val ldd = 7

// ✅ pronounceable + searchable; magic number gets a name
data class GenerationTimestamp(val instant: Instant)
const val WORK_DAYS_PER_WEEK = 7
```

Single-letter names are fine **only** for short-lived loop locals
(`for (i in 0 until n)`, `map { it.name }`). A constant like `7` should become a
named `const val` so it's greppable.

## 5. Don't encode types or scope (no Hungarian / prefixes)

Kotlin's type system and IDE make encodings obsolete.

```kotlin
// ❌ Java-ism carried into Kotlin
val strName: String = ""
val iCount: Int = 0
private val m_description: String = ""

// ✅
val name: String = ""
val count: Int = 0
private val description: String = ""
```

Don't prefix interfaces with `I`. Name the abstraction cleanly and let the
implementation carry the qualifier if needed:

```kotlin
interface PaymentGateway            // ✅  not IPaymentGateway
class StripePaymentGateway : PaymentGateway
```

## 6. Class names are nouns; method names are verbs

```kotlin
class Customer
class AddressParser
class WikiPage

fun postPayment()
fun deletePage()
fun save()

// Boolean-returning functions read as predicates:
val isEmpty: Boolean
fun hasError(): Boolean
```

Kotlin properties don't need `get`/`set` prefixes — expose a `val`/`var`
instead of `getName()`:

```kotlin
// ❌ Java accessor style
fun getName(): String = name

// ✅ Kotlin property
val name: String
```

## 7. Pick one word per concept, and don't pun

Choose `fetch` *or* `retrieve` *or* `get` for the same idea across the codebase —
not a different verb per class. Conversely, don't reuse one word for two
different concepts (e.g. `add` for both "concatenate" and "insert into list" —
use `append`/`insert`).

## 8. Use domain names

Prefer **solution-domain** names (terms a programmer knows: `JobQueue`,
`Visitor`, `Observer`) where they fit, and **problem-domain** names where the
code expresses business concepts (`Invoice`, `Ledger`, `ShippingPolicy`). The
right vocabulary lets a reviewer map code to the real world.

## 9. Add meaningful context — sparingly

A bare `state` is ambiguous; grouped into a class it's clear:

```kotlin
// ✅ context comes from the enclosing type, not a prefix
data class Address(
    val street: String,
    val city: String,
    val state: String,
    val zipCode: String,
)
```

Don't *over*-qualify: inside `GasStation`, a property is `address`, not
`gsAddress`.

---

## Kotlin-specific naming conventions

- `val` / `var` / function / parameter names: **lowerCamelCase**.
- Classes, interfaces, objects, type aliases, enum classes: **UpperCamelCase**.
- `const val` and top-level/`companion object` compile-time constants:
  **UPPER_SNAKE_CASE** (`const val MAX_RETRIES = 3`).
- Enum entries: typically **UPPER_SNAKE_CASE** (`enum class Color { RED, DARK_GRAY }`).
- Backing/private properties may use a leading underscore for the mutable
  backing field when exposing an immutable view — this is the *only* idiomatic
  prefix in Kotlin:

```kotlin
private val _items = mutableListOf<Item>()
val items: List<Item> get() = _items   // read-only public view
```

- Package names: all-lowercase, no underscores (`com.acme.billing`).
- Test function names may use backticks for full readability:
  ``fun `returns empty cart for a new customer`() { }``

## Checklist

- [ ] Could a new reader guess what this is *without* a comment?
- [ ] No type/scope encodings (`str`, `m_`, `I`-prefix, `List` in the name)?
- [ ] Numbers and magic strings replaced with named constants?
- [ ] One verb per concept across the codebase?
- [ ] Classes = nouns, functions = verbs, booleans = predicates (`is`/`has`)?
- [ ] Kotlin properties used instead of `getX()/setX()`?
