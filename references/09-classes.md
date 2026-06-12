# Chapter 10 — Classes (Kotlin)

> With functions we ask "is it small?" With classes we ask "does it have a
> single responsibility?"

## 1. Class organization

A standard top-down order keeps classes readable: public constants → properties
→ public functions → the private helpers each public function calls (right
below it, step-down rule). In Kotlin:

```kotlin
class InvoiceService(
    private val taxPolicy: TaxPolicy,   // dependencies first (constructor)
    private val clock: Clock,
) {
    companion object {
        private const val MAX_LINE_ITEMS = 200
    }

    fun issue(order: Order): Invoice {           // public API near the top
        require(order.items.size <= MAX_LINE_ITEMS)
        return Invoice(order.toLines(), taxFor(order), clock.now())
    }

    private fun taxFor(order: Order): Money =    // helpers below their caller
        taxPolicy.taxFor(order.toLines())
}
```

## 2. Classes should be small — measured in *responsibilities*

For functions we count lines; for classes we count **responsibilities**. The
name should describe the responsibility; if you can't name it without "and",
"or", "if", "Manager", "Processor", or "Super", it probably has too many.

## 3. The Single Responsibility Principle (SRP)

A class should have **one, and only one, reason to change**.

❌ A "God class" mixing version reporting, JDBC plumbing, and SQL building:

```kotlin
class SuperDashboard {
    fun getCustomizerLanguageVersion(): Int { /* version concern */ }
    fun saveToFile(path: String) { /* persistence concern */ }
    fun setNumberOfObjects(n: Int) { /* component-tracking concern */ }
    fun renderHtml(): String { /* presentation concern */ }
    // ...changes for FOUR different reasons
}
```

✅ Split by reason-to-change; each class is small and focused:

```kotlin
class Version(val major: Int, val minor: Int, val build: Int)

class DashboardRenderer(private val components: Components) {
    fun renderHtml(): String { /* only presentation */ }
}

class DashboardStore(private val file: File) {
    fun save(dashboard: Dashboard) { /* only persistence */ }
}
```

> The goal isn't fewer classes — it's a system of **many small, single-purpose
> classes** rather than a few large multipurpose ones. A toolbox with many
> well-labeled small drawers beats a few drawers you dump everything into.

## 4. Cohesion — keep it high

A class is cohesive when its methods each use many of its instance properties.
When a subset of methods uses a disjoint subset of fields, that subset is
**screaming to become its own class.** Watch for it after you split big
functions and find some locals want to become fields — that's the signal to
extract a class.

```kotlin
// ❌ low cohesion: connection fields vs. formatting fields are two clusters
class ReportClient {
    private val socket: Socket = TODO()
    private val sinceTimestamp: Instant = TODO()
    fun connect() { /* uses socket */ }
    fun format(rows: List<Row>): String { /* uses sinceTimestamp */ }
}

// ✅ high cohesion: each class's fields are used across its methods
class ReportConnection(private val socket: Socket) { fun connect() { /* ... */ } }
class ReportFormatter(private val since: Instant) { fun format(rows: List<Row>): String { /* ... */ } }
```

## 5. Organizing for change — Open/Closed Principle

Classes should be **open for extension, closed for modification**. Adding a new
feature should mean adding a new class, not editing a stable one. A sealed
hierarchy + polymorphism localizes change:

```kotlin
sealed interface Sql {
    fun generate(): String
}
class SelectSql(private val table: String, private val cols: List<String>) : Sql {
    override fun generate() = "SELECT ${cols.joinToString()} FROM $table"
}
class InsertSql(private val table: String, private val row: Row) : Sql {
    override fun generate() = "INSERT INTO $table ..."
}
// New statement type → new class. Existing classes are untouched (and untested-again).
```

## 6. Isolating from change — Dependency Inversion (DIP)

Depend on **abstractions**, not concrete details. Concrete dependencies are the
biggest source of risk; inject interfaces so you can substitute implementations
(and test doubles).

```kotlin
// ❌ class is welded to a concrete external service → can't test, can't swap
class Portfolio {
    fun value(): Money = TokyoStockExchange.currentTotal()   // static, concrete
}

// ✅ depends on an abstraction it owns; the real source is injected
interface StockExchange {
    fun price(symbol: Symbol): Money
}

class Portfolio(private val exchange: StockExchange) {
    private val holdings = mutableMapOf<Symbol, Int>()

    fun value(): Money =
        holdings.entries.fold(Money.ZERO) { acc, (symbol, qty) ->
            acc + exchange.price(symbol) * qty
        }
}

// In tests, inject a fixed fake:
class FixedExchange(private val prices: Map<Symbol, Money>) : StockExchange {
    override fun price(symbol: Symbol) = prices.getValue(symbol)
}
```

This is what makes the system testable, and a testable system is a system you
can keep clean.

## Kotlin-specific notes

- Prefer **constructor injection** for dependencies (primary constructor with
  `private val`).
- Use `data class` for value-holders, **not** for classes with real behavior.
- Use `object` for stateless singletons/strategies; `sealed` for closed
  type hierarchies you `when` over.
- Keep visibility tight: default to `private`/`internal`; expose the minimum.
- Favor **composition over inheritance**; use `by` delegation to compose
  behavior without deep hierarchies:

  ```kotlin
  class CachingRepository(
      private val delegate: UserRepository,
  ) : UserRepository by delegate {
      private val cache = mutableMapOf<UserId, User>()
      override fun findById(id: UserId) = cache.getOrPut(id) { delegate.findById(id) }
  }
  ```

## Checklist

- [ ] Can you name the class's single responsibility without "and"/"Manager"?
- [ ] One reason to change (SRP)?
- [ ] High cohesion — methods share the instance's fields?
- [ ] New features add classes rather than editing stable ones (OCP)?
- [ ] Depends on injected abstractions, not concrete/static services (DIP)?
- [ ] Composition (`by`) preferred over inheritance; visibility minimal?
