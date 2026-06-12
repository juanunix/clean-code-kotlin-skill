# Chapter 11 — Systems (Kotlin)

> Clean code at the function and class level isn't enough; the **system** —
> how objects are constructed and wired together — must be clean too.
> *"Complexity kills."*

## 1. Separate construction from use

The **startup** process (building objects and wiring dependencies) is a
different concern from **runtime** (using them). Mixing them buries setup logic
inside business logic.

❌ Lazy initialization tangles construction into use, hides a dependency, and
hard-codes a concrete type:

```kotlin
class OrderService {
    private var gateway: PaymentGateway? = null

    fun pay(order: Order) {
        if (gateway == null) {                       // construction…
            gateway = StripePaymentGateway(StripeClient(System.getenv("KEY")))
        }
        gateway!!.charge(order.total, order.card)     // …mixed with use
    }
}
```

✅ Receive fully-formed dependencies; the class only *uses* them:

```kotlin
class OrderService(
    private val gateway: PaymentGateway,   // already built, injected
) {
    fun pay(order: Order) = gateway.charge(order.total, order.card)
}
```

## 2. Move construction to `main` / a composition root

Centralize all wiring in one place at startup (the "main" / composition root).
Everything downstream just *receives* what it needs and never news up its own
collaborators.

```kotlin
fun main() {
    // ── Composition root: the ONLY place that knows concrete types ──
    val config = AppConfig.fromEnv()
    val httpClient = OkHttpClient()
    val gateway: PaymentGateway = StripePaymentGateway(StripeClient(config.stripeKey))
    val repo: OrderRepository = PostgresOrderRepository(dataSource(config))

    val orderService = OrderService(gateway)
    val app = Application(orderService, repo)

    app.run()
}
```

The rest of the application receives objects it needs and remains ignorant of
`main` — it has no idea how it was assembled.

## 3. Dependency Injection

DI is "separation of construction from use" applied systematically: an object
should not be responsible for instantiating its own dependencies; a separate
authority hands them over (constructor injection is the cleanest form).

- **Manual DI** (the composition root above) is perfectly clean and explicit —
  start here.
- **Factories** hand off construction when the *moment* of creation must be
  controlled by the application (e.g. create a `LineItem` per loop iteration).
  Use the ABSTRACT FACTORY pattern so the using code stays decoupled from the
  concrete type:

  ```kotlin
  interface LineItemFactory {
      fun create(sku: Sku, quantity: Int): LineItem
  }
  ```

- **DI frameworks** (Koin, Dagger/Hilt, Kotlin-Inject) automate wiring for large
  graphs. Keep the magic at the boundary — domain code stays plain constructor
  injection.

  ```kotlin
  // Koin example: declarations live at the boundary, not in domain classes
  val appModule = module {
      single { OkHttpClient() }
      single<PaymentGateway> { StripePaymentGateway(StripeClient(get())) }
      single<OrderRepository> { PostgresOrderRepository(get()) }
      single { OrderService(get()) }
  }
  ```

## 4. Scale up by separating concerns; don't Big Design Up Front

Systems should **grow incrementally**. You can't get a system "right" up front;
you grow it, refactoring continuously, *provided concerns are well separated.*
A clean system lets you add a concern (logging, transactions, security) without
rewriting the domain — ideally as cross-cutting decorators rather than code
sprinkled through every class.

```kotlin
// A decorator adds a cross-cutting concern without touching the domain class
class LoggingPaymentGateway(
    private val delegate: PaymentGateway,
    private val log: Logger,
) : PaymentGateway by delegate {
    override suspend fun charge(amount: Money, card: Card): ChargeResult {
        log.info("Charging $amount")
        return delegate.charge(amount, card).also { log.info("Result: $it") }
    }
}
```

Kotlin's interface delegation (`by`) makes decorators almost free — you only
override the method you want to wrap.

## 5. Use the simplest thing that can possibly work

Standards/frameworks help when they fit, but don't adopt heavy infrastructure
just because it exists. Use the simplest mechanism — manual DI, plain
functions, a small decorator — and add structure only when the system's growth
demands it. **Optimize decision-making by deferring decisions to the last
responsible moment**, when you have the most information.

## Checklist

- [ ] Construction/wiring separated from runtime use?
- [ ] All wiring lives in a composition root (`main`/module), not scattered?
- [ ] Classes receive dependencies (constructor injection), never `new` their own?
- [ ] Concrete types known only at the boundary; domain depends on abstractions?
- [ ] Cross-cutting concerns added via decorators/delegation, not copy-paste?
- [ ] Architecture grown incrementally, not over-engineered up front?
