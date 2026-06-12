# Chapter 8 — Boundaries (Kotlin)

> We rarely control all the software in our systems. Keeping the boundaries of
> our code clean keeps third-party changes from rippling through everything.

## 1. Don't pass third-party interfaces around

A bare `Map` (or any general third-party type) passed across your app leaks its
full, mutable, untyped API to every caller. Wrap it.

```kotlin
// ❌ a raw MutableMap travels everywhere; every caller can clear() it
val sensors: MutableMap<String, Sensor> = HashMap()
sensors[id]                              // returns Sensor? — caller must cast/guess

// ✅ wrap it; expose only the operations you actually want
class Sensors {
    private val sensors = mutableMapOf<String, Sensor>()

    fun add(id: String, sensor: Sensor) { sensors[id] = sensor }
    fun getById(id: String): Sensor? = sensors[id]
}
```

The boundary type (`Sensors`) hides the `Map`, gives you type safety, and means
a change to the underlying collection touches **one** class.

## 2. Wrap / adapt every third-party dependency

Put an interface *you* own in front of any external SDK (HTTP client, payment
gateway, analytics, database driver). Your code depends on your abstraction;
the adapter depends on the vendor. This is the Dependency Inversion Principle
applied to boundaries.

```kotlin
// Your abstraction — phrased in YOUR domain, not the vendor's
interface PaymentGateway {
    suspend fun charge(amount: Money, card: Card): ChargeResult
}

// The adapter is the ONLY place that knows about Stripe
class StripePaymentGateway(
    private val stripe: StripeClient,
) : PaymentGateway {
    override suspend fun charge(amount: Money, card: Card): ChargeResult =
        try {
            val intent = stripe.paymentIntents.create(
                amount = amount.cents,
                currency = amount.currency.code,
                source = card.token,
            )
            ChargeResult.Success(intent.id)
        } catch (e: StripeException) {
            ChargeResult.Failure(e.message ?: "Stripe error")
        }
}
```

Benefits: you can swap Stripe for another provider by writing one new adapter;
you can fake `PaymentGateway` in tests; vendor exceptions/types never escape the
boundary.

## 3. Learning tests — explore third-party code with tests, not in production

Before integrating an unfamiliar library, write small **learning tests** that
call it the way you intend to use it. They:

- teach you the API in isolation,
- document your assumptions, and
- become **regression detectors**: when you upgrade the dependency, re-run them
  and immediately see behavior changes.

```kotlin
class OkHttpLearningTest {
    @Test
    fun `client returns 200 and body for a known endpoint`() {
        val client = OkHttpClient()
        val request = Request.Builder().url("https://httpbin.org/get").build()

        client.newCall(request).execute().use { response ->
            assertEquals(200, response.code)
            assertNotNull(response.body)
        }
    }
}
```

The cost of learning tests is near zero (you have to learn the API anyway), and
they pay off at every upgrade.

## 4. Use clean boundaries for code that doesn't exist yet

When you depend on an API your team hasn't defined yet, **define the interface
you wish you had** and code against it. Develop behind a fake/adapter, then plug
in the real implementation once it lands (the ADAPTER pattern keeps the seam in
one place).

```kotlin
// We don't have the Transmitter API yet — define what WE need:
interface Transmitter {
    fun transmit(frequency: Double, stream: DataStream)
}

// Develop & test against a fake now…
class FakeTransmitter : Transmitter {
    val sent = mutableListOf<Pair<Double, DataStream>>()
    override fun transmit(frequency: Double, stream: DataStream) {
        sent += frequency to stream
    }
}

// …swap in the real adapter when the vendor API arrives:
class CommunicationsTransmitter(private val api: TransmitterApi) : Transmitter {
    override fun transmit(frequency: Double, stream: DataStream) =
        api.setFrequency(frequency).also { api.send(stream.bytes) }
}
```

## Summary

Depend on something **you control** at every boundary. Code at boundaries needs
clear separation and tests that define expectations. Prefer a small wrapper /
adapter over letting a vendor type sprawl across your codebase — when the vendor
changes, you'll have far less to fix.

## Checklist

- [ ] No raw third-party collection/type passed across modules?
- [ ] Every external SDK sits behind an interface you own (adapter)?
- [ ] Vendor exceptions/types are translated at the boundary, not leaked?
- [ ] Learning tests exist for the parts of the library you rely on?
- [ ] Yet-to-exist dependencies hidden behind an interface "you wish you had"?
