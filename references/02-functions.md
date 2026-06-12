# Chapter 3 — Functions (Kotlin)

> The first rule of functions is that they should be **small**. The second rule
> is that they should be **smaller than that**.

## 1. Small — and do one thing

A function should do **one thing**, do it well, and do it only. A reliable test:
if you can extract another function from it with a name that is *not* merely a
restatement of its implementation, it was doing more than one thing.

❌ Three things — fetch, transform, format:

```kotlin
fun report(userId: Long): String {
    val user = database.query("SELECT * FROM users WHERE id = $userId")
    val total = user.orders.sumOf { it.price * it.quantity }
    return "Customer ${user.name} spent $${"%.2f".format(total)}"
}
```

✅ Each function lives at one level of abstraction:

```kotlin
fun report(userId: Long): String {
    val user = userRepository.findById(userId)
    return formatSpendingReport(user)
}

private fun formatSpendingReport(user: User): String =
    "Customer ${user.name} spent ${user.totalSpent().asCurrency()}"

private fun User.totalSpent(): Money =
    orders.fold(Money.ZERO) { acc, order -> acc + order.subtotal() }
```

## 2. One level of abstraction per function (the Step-down rule)

Code should read top-down like prose: every function is followed by those at the
next level of abstraction. Don't mix high-level policy (`processOrder`) with
low-level detail (`buffer.append('\n')`) in the same body.

## 3. Use descriptive names; be consistent

A long, descriptive name beats a short, enigmatic one — and beats a long
comment. Use the same phrases consistently: `includeSetupPage`,
`includeTeardownPage`, `includeSetupAndTeardownPages`.

## 4. Function arguments — fewer is better

Zero arguments (niladic) is ideal, one (monadic) or two (dyadic) are fine, three
(triadic) needs justification, more should be wrapped in an object.

### Replace overloads with default & named arguments

Kotlin removes most reasons to have many overloads or long argument lists:

```kotlin
// ❌ telescoping overloads (Java habit)
fun connect(host: String) = connect(host, 80, 30_000, false)
fun connect(host: String, port: Int) = connect(host, port, 30_000, false)
fun connect(host: String, port: Int, timeoutMs: Int) = /* ... */

// ✅ one function, defaults + named call sites read like prose
fun connect(
    host: String,
    port: Int = 80,
    timeoutMs: Int = 30_000,
    useTls: Boolean = false,
) { /* ... */ }

connect(host = "api.acme.com", useTls = true)
```

### Wrap "argument clumps" in a type

When arguments naturally travel together, they are a hidden concept:

```kotlin
// ❌
fun makeCircle(x: Double, y: Double, radius: Double): Circle

// ✅ the clump (x, y) is really a Point
data class Point(val x: Double, val y: Double)
fun makeCircle(center: Point, radius: Double): Circle
```

## 5. No flag arguments

A boolean argument loudly proclaims the function does more than one thing —
it does one thing if true, another if false.

```kotlin
// ❌
render(isSuite = true)

// ✅ split into two intention-revealing functions
fun renderForSuite()
fun renderForSingleTest()
```

If a flag is genuinely a value (not a branch selector), prefer an `enum`/sealed
type over `Boolean` so call sites are self-documenting:

```kotlin
enum class SortDirection { ASCENDING, DESCENDING }
fun sortBy(field: Field, direction: SortDirection)   // ✅ reads clearly
```

## 6. Command–Query Separation

A function should **either** change the state of an object (command) **or**
return information about it (query) — not both.

```kotlin
// ❌ sets AND tells you whether it worked — what does the caller read?
if (set("username", "bob")) { ... }

// ✅ query is separate from command
if (attributeExists("username")) {
    setAttribute("username", "bob")
}
```

## 7. Prefer exceptions / Result to returned error codes

Returning error codes forces the caller to handle them immediately and nests
deeply. (Full treatment in `06-error-handling.md`.)

```kotlin
// ❌ error-code style breeds nested ifs
if (deletePage(page) == E_OK) {
    if (registry.delete(page) == E_OK) { ... }
}

// ✅ happy path is linear; failures throw
fun delete(page: Page) {
    deletePage(page)
    registry.deleteReference(page)
    configKeys.delete(page)
}
```

### Extract try/catch bodies

Error handling *is* one thing. A function that has a `try` should have nothing
after the `catch`/`finally` block.

```kotlin
fun delete(page: Page) {
    try {
        deletePageAndAllReferences(page)
    } catch (e: Exception) {
        logError(e)
    }
}
```

## 8. Don't Repeat Yourself (DRY)

Duplication is the root of much evil in software. Kotlin gives you extension
functions, default args, higher-order functions, and `inline` helpers to factor
it out without ceremony.

```kotlin
// ✅ one place defines "retry with backoff"; callers stay tiny
inline fun <T> retry(times: Int = 3, block: () -> T): T {
    repeat(times - 1) {
        runCatching { return block() }
    }
    return block()
}
```

## 9. Structured programming — but pragmatic

Dijkstra's rule (one entry, one exit, no `break`/`continue`) matters most in
*large* functions. In small Kotlin functions, an early `return` for guard
clauses is cleaner than nesting:

```kotlin
// ✅ guard clauses flatten the happy path
fun discountFor(customer: Customer): Percentage {
    if (!customer.isActive) return Percentage.ZERO
    if (customer.tier != Tier.GOLD) return Percentage.ZERO
    return Percentage(15)
}
```

## 10. Prefer expressions over statements

Kotlin's `if`, `when`, and `try` are expressions. Single-expression functions
make "do one thing" visually obvious:

```kotlin
fun fizzbuzz(n: Int): String = when {
    n % 15 == 0 -> "FizzBuzz"
    n % 3 == 0  -> "Fizz"
    n % 5 == 0  -> "Buzz"
    else        -> n.toString()
}
```

## How to get there: write it dirty, then refactor

Nobody writes clean functions on the first try. Get it working with tests
green, then *massage* it: split functions, rename, eliminate duplication,
shrink argument lists — while the tests keep passing.

## Checklist

- [ ] Small enough to see the whole function at once (rule of thumb ≤ ~20 lines)?
- [ ] Does exactly one thing at one level of abstraction?
- [ ] ≤ 3 arguments, no boolean flags, clumps wrapped in types?
- [ ] Defaults/named args used instead of telescoping overloads?
- [ ] Command or query — not both?
- [ ] No duplicated logic (DRY)?
- [ ] Try/catch extracted; happy path reads top-to-bottom?
