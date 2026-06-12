# Chapter 15 — JUnit Internals (Kotlin walkthrough)

> In this chapter Martin **reviews and refactors code written by others** — the
> `ComparisonCompactor` from JUnit, by Kent Beck and Erich Gamma. The point is
> humility and craft: *"It is unprofessional to criticize without a positive,
> respectful attitude. The authors did a great job. But no module is immune from
> improvement, and each of us has the responsibility to make code a little
> better than we found it."* (the Boy Scout Rule applied to **someone else's**
> good code).

`ComparisonCompactor` takes two strings that differ and produces a compact diff
message, e.g. `expected:<...ba[z]...> but was:<...ba[r]...>`.

## The starting point — already decent, but improvable

A faithful Kotlin port of the original, with the smells Martin points out marked:

```kotlin
// ❌ Smells: f-prefixed fields, negative conditional names,
//    member vars used as hidden temporal coupling, unencapsulated conditionals
class ComparisonCompactor(
    private val fContextLength: Int,
    private val fExpected: String?,
    private val fActual: String?,
) {
    companion object {
        private const val ELLIPSIS = "..."
        private const val DELTA_END = "]"
        private const val DELTA_START = "["
    }

    private var fPrefix = 0
    private var fSuffix = 0

    fun compact(message: String?): String {
        if (fExpected == null || fActual == null || areStringsEqual()) {
            return Assert.format(message, fExpected, fActual)
        }
        findCommonPrefix()
        findCommonSuffix()
        val expected = compactString(fExpected)
        val actual = compactString(fActual)
        return Assert.format(message, expected, actual)
    }

    private fun compactString(source: String): String {
        var result = DELTA_START + source.substring(fPrefix, source.length - fSuffix + 1) + DELTA_END
        if (fPrefix > 0) result = computeCommonPrefix() + result
        if (fSuffix > 0) result = result + computeCommonSuffix()
        return result
    }

    private fun findCommonPrefix() {
        fPrefix = 0
        val end = minOf(fExpected!!.length, fActual!!.length)
        while (fPrefix < end) {
            if (fExpected[fPrefix] != fActual[fPrefix]) break
            fPrefix++
        }
    }

    private fun findCommonSuffix() {
        var expectedSuffix = fExpected!!.length - 1
        var actualSuffix = fActual!!.length - 1
        while (actualSuffix >= fPrefix && expectedSuffix >= fPrefix) {
            if (fExpected[expectedSuffix] != fActual[actualSuffix]) break
            expectedSuffix--; actualSuffix--
        }
        fSuffix = fExpected.length - expectedSuffix
    }

    private fun computeCommonPrefix(): String =
        (if (fPrefix > fContextLength) ELLIPSIS else "") +
            fExpected!!.substring(maxOf(0, fPrefix - fContextLength), fPrefix)

    private fun computeCommonSuffix(): String {
        val end = minOf(fExpected!!.length - fSuffix + fContextLength, fExpected.length)
        return fExpected.substring(fExpected.length - fSuffix + 1, end) +
            (if (fExpected.length - fSuffix + 1 < fExpected.length - fContextLength) ELLIPSIS else "")
    }

    private fun areStringsEqual() = fExpected == fActual
}
```

## The refactorings Martin applies (each keeps the tests green)

### 1. Drop the `f` prefixes (N6 — avoid encodings)

`fExpected` → `expected`, `fPrefix` → `prefixIndex`. The `f` member-prefix is a
Java-era encoding that modern IDEs make pointless. → `01-meaningful-names.md`

### 2. Hidden temporal coupling → make dependencies physical (G22/G31)

`compact()` *must* call `findCommonPrefix()` **before** `findCommonSuffix()`
(the suffix search reads `prefixIndex`). The original hides this order in member
variables. Make the dependency explicit by passing values, and rename so the
order reads naturally (`findCommonPrefixAndSuffix`).

```kotlin
private fun findCommonPrefixAndSuffix() {
    findCommonPrefix()                       // must run first…
    var expectedIndex = expected.length - 1
    var actualIndex = actual.length - 1
    while (actualIndex >= prefixIndex && expectedIndex >= prefixIndex) {
        if (expected[expectedIndex] != actual[actualIndex]) break
        expectedIndex--; actualIndex--
    }
    suffixIndex = expected.length - expectedIndex   // …because this reads prefixIndex
}
```

### 3. Encapsulate conditionals & remove negatives (G28/G29)

Replace inline boolean soup with named predicates that read positively:

```kotlin
private fun shouldNotCompact(): Boolean =
    expected == null || actual == null || areStringsEqual()

// caller, with the negative inverted at the call site:
fun formatCompactedComparison(message: String?): String =
    if (canBeCompacted()) compactMessage(message)
    else Assert.format(message, expected, actual)

private fun canBeCompacted(): Boolean = !shouldNotCompact()
```

### 4. One thing per function (G30) — split `compact`

The original `compact` both *decides* whether to compact and *does* the
compaction. Split it: `formatCompactedComparison` (policy) delegates to
`compactExpectedAndActual` (mechanism), each at one level of abstraction.

### 5. Make member variables honest

`compactExpected`/`compactActual` were computed into locals but conceptually are
results of the object's work. Promote the *real* state, demote the rest to
locals — the analysis "should this be a field or a local?" is the cohesion
question from chapter 10.

### 6. Name to describe return value, not mechanism (N7/G20)

`computeCommonSuffix()` actually returns *suffix + ellipsis*. Rename to match
what the reader gets back, or split so each function's name is exactly true.

## The cleaned-up result (shape)

```kotlin
class ComparisonCompactor(
    private val contextLength: Int,
    private val expected: String?,
    private val actual: String?,
) {
    private var prefixIndex = 0
    private var suffixIndex = 0

    fun formatCompactedComparison(message: String?): String {
        if (!canBeCompacted()) return Assert.format(message, expected, actual)
        findCommonPrefixAndSuffix()
        return Assert.format(message, compactExpected(), compactActual())
    }

    private fun canBeCompacted(): Boolean =
        expected != null && actual != null && expected != actual

    private fun compactExpected() = compact(expected!!)
    private fun compactActual()   = compact(actual!!)

    private fun compact(source: String): String =
        buildString {
            append(startingEllipsis()).append(startContext())
            append(DELTA_START).append(delta(source)).append(DELTA_END)
            append(endContext()).append(endingEllipsis())
        }
    // …helpers each at one level of abstraction…
}
```

## The lessons

- **Refactor respectfully.** Even excellent code by world-class authors can be
  improved; that's the craft, not an insult.
- **Leave it cleaner than you found it** — every module you touch should improve
  a little (Boy Scout Rule).
- The improvements are nothing exotic: better **names**, **one-thing**
  functions, **encapsulated** and **positive** conditionals, and making **hidden
  temporal couplings explicit**. The previous chapters *are* the toolkit.
- Tests stay green through every step — that's what makes aggressive refactoring
  safe. → `08-unit-tests.md`, `13-successive-refinement.md`

## Checklist

- [ ] Removed type/scope encodings (`f`/`m_`/`I`-) from names?
- [ ] Made required call-ordering explicit instead of hiding it in fields?
- [ ] Extracted and positively-named the conditionals?
- [ ] Each function does one thing at one level of abstraction?
- [ ] Function names describe what they return / do, not how?
- [ ] All tests still green after every individual change?
