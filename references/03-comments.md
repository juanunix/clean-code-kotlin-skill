# Chapter 4 — Comments (Kotlin)

> Comments are, at best, a **necessary evil**. They compensate for our failure
> to express ourselves in code. Every time you write a comment, feel the failure.

Comments don't make up for bad code — they lie as the code drifts away from
them. The first move is almost always: **express it in code instead of a
comment.**

## Replace a comment with code

```kotlin
// ❌
// Check to see if the employee is eligible for full benefits
if (employee.flags and HOURLY_FLAG != 0 && employee.age > 65) { ... }

// ✅ the predicate names itself — no comment needed
if (employee.isEligibleForFullBenefits()) { ... }
```

## Good comments (the ones worth keeping)

These earn their place because the code genuinely cannot say it:

- **Legal / license headers** required by your org.
- **Informative**, when a format is unavoidable:

  ```kotlin
  // matches kk:mm:ss EEE, MMM dd, yyyy
  val timeMatcher = Regex("""\d{2}:\d{2}:\d{2} \w{3}, \w{3} \d{2}, \d{4}""")
  ```

- **Explanation of intent** — *why*, not *what*:

  ```kotlin
  // We sort descending because the UI shows newest first and the list is small.
  return events.sortedByDescending { it.timestamp }
  ```

- **Warning of consequences**:

  ```kotlin
  // Not thread-safe; each call creates a fresh SimpleDateFormat on purpose.
  ```

- **Amplification** of something easy to overlook, and **`TODO`** markers (which
  the IDE tracks and which should be cleaned up regularly):

  ```kotlin
  // TODO(jira-1234): remove the legacy fallback once all clients are on v2.
  ```

- **KDoc on public API** — documenting a published library/module surface is a
  legitimate, expected use (see below).

## Bad comments (delete on sight)

- **Redundant** — restates the code:

  ```kotlin
  // ❌ adds nothing
  i++ // increment i
  ```

- **Mandated** — a doc comment on every trivial getter just because a rule says so.
- **Journal / changelog** comments — that's what version control is for.
- **Noise**:

  ```kotlin
  // ❌
  /** The day of the month. */
  val dayOfMonth: Int
  ```

- **Position markers** (`// //////// Actions ////////`), closing-brace comments,
  attributions (`/* added by Rick */`) — all noise; git blame knows.
- **Commented-out code** — the single worst offender. Others fear deleting it
  because "it must be there for a reason." **Delete it.** Version control
  remembers it forever.

  ```kotlin
  // ❌ delete this entirely
  // doSomethingOld()
  // legacyValidate(input)
  doSomethingNew()
  ```

- **Misleading / out-of-date** comments — actively harmful; they make readers
  trust a falsehood.
- **Too much information** / historical essays unrelated to the code.

## Don't comment-out — let the type system and `when` document

A lot of Java comments exist to explain control flow. In Kotlin, exhaustive
`when` over a `sealed` hierarchy *is* the documentation, and the compiler keeps
it honest:

```kotlin
sealed interface PaymentResult {
    data class Approved(val authCode: String) : PaymentResult
    data class Declined(val reason: String) : PaymentResult
    data object Pending : PaymentResult
}

fun message(result: PaymentResult): String = when (result) {
    is PaymentResult.Approved -> "Approved: ${result.authCode}"
    is PaymentResult.Declined -> "Declined: ${result.reason}"
    PaymentResult.Pending     -> "Awaiting confirmation"
    // no `else`: add a new subtype and the compiler forces you to handle it
}
```

## KDoc — comment the public surface well

For published APIs, write KDoc (Markdown). Document *contracts* (params, return,
thrown exceptions, threading), not the obvious:

```kotlin
/**
 * Transfers [amount] from [source] to [destination] atomically.
 *
 * @param amount must be positive; the currencies of both accounts must match.
 * @return the resulting balance of [source].
 * @throws InsufficientFundsException if [source] cannot cover [amount].
 */
fun transfer(source: Account, destination: Account, amount: Money): Money
```

KDoc tags worth knowing: `@param`, `@return`, `@throws`/`@exception`,
`@property` (for `val`/`var` declared in the constructor), `@constructor`,
`@sample`, `@see`, `[Links]` to other symbols.

## Checklist

- [ ] Can this comment be replaced by a better name or an extracted function?
- [ ] Does it explain **why**, not restate **what**?
- [ ] Any commented-out code, changelog, or position-marker noise to delete?
- [ ] Is every comment still **true** for the current code?
- [ ] Public API documented with KDoc contracts (params/return/throws)?
