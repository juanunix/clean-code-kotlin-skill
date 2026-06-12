# Chapter 7 — Error Handling (Kotlin)

> Error handling is important, but if it obscures logic, it's wrong. Clean code
> handles errors **without burying the happy path**.

## 1. Use exceptions, not return codes

Return codes clutter the caller and are easy to forget. Throw instead, so the
happy path stays linear (see also `02-functions.md`).

```kotlin
// ❌ error-code style — every call wrapped in an if
if (handle.deleteRecord() == E_OK) { ... }

// ✅ throw; caller's happy path is uncluttered
handle.deleteRecord()   // throws on failure
```

## 2. Write your try-catch-finally first

When code can throw, write the `try/catch/finally` first — it defines a
transaction-like scope: whatever happens in the `try`, the program is left in a
consistent state. Then fill in the body, keeping tests green throughout.

## 3. Provide context with every exception

Pass enough information to locate the source and the operation. Don't throw bare
exceptions.

```kotlin
// ❌
throw IllegalStateException()

// ✅ message + cause + the operation that failed
throw OrderProcessingException(
    "Failed to charge order ${order.id} for ${order.total}",
    cause = e,
)
```

## 4. Define exceptions by how the caller catches them

Don't make callers catch ten different low-level exceptions. **Wrap** a noisy
third-party API in a single class that throws a common type. This both isolates
you from the dependency (a boundary, see `07-boundaries.md`) and simplifies
catching.

```kotlin
class LocalPort(private val innerPort: ACMEPort) {
    fun open() {
        try {
            innerPort.open()
        } catch (e: DeviceResponseException) {
            throw PortDeviceFailure(e)
        } catch (e: ATM1212UnlockedException) {
            throw PortDeviceFailure(e)
        } catch (e: GMXError) {
            throw PortDeviceFailure(e)
        }
    }
}
```

Define a small custom hierarchy with `sealed` so callers can branch
exhaustively when needed:

```kotlin
sealed class PaymentException(message: String, cause: Throwable? = null)
    : Exception(message, cause) {
    class InsufficientFunds(val shortfall: Money) : PaymentException("Short by $shortfall")
    class GatewayUnavailable(cause: Throwable)    : PaymentException("Gateway down", cause)
}
```

## 5. The Special Case pattern — avoid special-case handling

Instead of forcing every caller to handle an exceptional branch, return an
object that does the right thing.

```kotlin
// ❌ caller must special-case "no meals"
val total = try {
    expenseReport.total
} catch (e: MealExpensesNotFound) {
    perDiem
}

// ✅ a Null Object handles the special case internally
interface MealExpenses { fun total(): Money }
object PerDiemMealExpenses : MealExpenses {
    override fun total() = Money(21.00)
}

val total = employee.mealExpenses().total()   // caller has no branch
```

## 6. Don't return null — use Kotlin's type system

Returning `null` invites `NullPointerException`s and litters callers with
checks. Kotlin makes nullability explicit; prefer these, in order:

- **Empty collection** instead of null:

  ```kotlin
  fun activeUsers(): List<User> = users.filter { it.isActive }   // never null
  for (u in activeUsers()) { ... }                               // no null check
  ```

- **A nullable type only when "absent" is a real, meaningful state**, then
  handle it with safe-call/Elvis rather than `if (x != null)`:

  ```kotlin
  val name = repository.findById(id)?.name ?: "Unknown"
  ```

- **A sealed result type** when you must distinguish *why* it's absent.

## 7. Don't pass null

Passing `null` into methods is worse than returning it. Make parameters
**non-nullable** so the compiler forbids it, and validate at the boundary with
`require`/`requireNotNull` (throws `IllegalArgumentException`):

```kotlin
fun xProjection(start: Point, end: Point): Double {
    require(start.x.isFinite() && end.x.isFinite()) { "Coordinates must be finite" }
    return (end.x - start.x) * 1.5
}

fun load(id: UserId): User {
    val user = requireNotNull(repository.findById(id)) { "No user $id" }
    return user
}
```

Use `check`/`checkNotNull` for invariants about *state* (throws
`IllegalStateException`), and `error("...")` for unreachable branches.

## 8. Idiomatic Kotlin: model failure as a value when it's expected

For *expected* failures that callers must handle (validation, parsing, network),
returning a result value is often cleaner than throwing — it keeps failure in
the type and forces handling.

### Option A — a domain `sealed` result (most expressive)

```kotlin
sealed interface SignupResult {
    data class Success(val user: User) : SignupResult
    data class EmailTaken(val email: Email) : SignupResult
    data class Invalid(val errors: List<String>) : SignupResult
}

fun signup(form: SignupForm): SignupResult { /* ... */ }

when (val result = signup(form)) {
    is SignupResult.Success   -> redirectTo(result.user)
    is SignupResult.EmailTaken -> showError("Email already registered")
    is SignupResult.Invalid    -> showErrors(result.errors)
}
```

### Option B — `Result<T>` / `runCatching` for wrapping throwing code

```kotlin
fun parsePort(raw: String): Result<Port> = runCatching { Port(raw.toInt()) }

parsePort(input)
    .map { it.normalized() }
    .getOrElse { Port.DEFAULT }     // recover without try/catch noise
```

> Reserve **exceptions** for truly *exceptional*, unrecoverable conditions
> (programming errors, infrastructure failures). Use **sealed results /
> `Result`** for expected, recoverable outcomes that are part of the domain.

## Checklist

- [ ] Happy path readable without wading through error handling?
- [ ] Exceptions carry context (message + cause + operation)?
- [ ] Third-party exceptions wrapped into your own type?
- [ ] No `null` returned where an empty collection or sealed result fits?
- [ ] Parameters non-nullable; boundaries validated with `require`/`check`?
- [ ] Expected failures modeled as values (sealed type / `Result`), not thrown?
