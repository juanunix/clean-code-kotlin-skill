# Chapter 13 — Concurrency (Kotlin)

> Concurrency is a **decoupling strategy** — it separates *what* gets done from
> *when* it gets done. It can improve throughput and structure, but it is hard
> and bugs are often non-reproducible. Treat it with respect.

> The book's examples are Java threads/locks. In Kotlin, prefer **coroutines and
> structured concurrency** — they give you the same decoupling with far less
> room for the classic errors below.

## Myths and misconceptions to drop

- Concurrency does **not** always improve performance — only sometimes, and only
  with enough independent work.
- Designs **do** change when you make code concurrent; you can't bolt it on at
  the end.
- With a framework like coroutines you still must understand structure,
  cancellation, and shared state.

## Defense principles

### 1. Single Responsibility — keep concurrency code separate

Concurrency is its own concern with its own reasons to change. Keep
concurrency-management code *out of* business logic. Don't litter domain classes
with dispatchers and locks.

```kotlin
// ✅ business logic is pure & synchronous; the concurrency lives at the edge
class ReportGenerator {                       // no threads here — testable, pure
    fun generate(rows: List<Row>): Report = Report(rows.map { it.summarize() })
}

class ReportService(
    private val generator: ReportGenerator,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    suspend fun generateAsync(source: Source): Report = withContext(io) {
        generator.generate(source.fetchRows())   // concurrency isolated here
    }
}
```

### 2. Limit the scope of shared data — and prefer no shared data

Most concurrency bugs come from multiple threads touching the same mutable
state. Two rules:

- **Severely limit access** to any shared mutable data. Encapsulate it; keep
  critical sections tiny.
- **Better: avoid sharing mutable state entirely.** Give each coroutine its own
  copy and combine results at the end.

```kotlin
// ✅ no shared mutable state: each task returns a value; results combined after
suspend fun totalSizes(urls: List<Url>): Long = coroutineScope {
    urls.map { url -> async { fetchSize(url) } }   // independent work
        .awaitAll()
        .sum()                                      // combine, no shared counter
}
```

### 3. Make data immutable / use copies

Immutable objects can be shared freely without locks. Default to `val`, `data
class` with read-only collections, and derive new state via `copy` rather than
mutating in place. Use **persistent/immutable collections** (`kotlinx.collections.immutable`)
for shared structures.

### 4. Threads/coroutines should be as independent as possible

Write code so each unit acts as if it owns its world — no shared variables,
local data only. Independent tasks never need locks.

## When you must share mutable state

Use one disciplined mechanism, not ad-hoc `@Volatile` and manual locks:

```kotlin
// Mutex: a coroutine-friendly lock; keep the critical section minimal
class Counter {
    private val mutex = Mutex()
    private var count = 0
    suspend fun increment() = mutex.withLock { count++ }
    suspend fun value() = mutex.withLock { count }
}
```

Or serialize access through a single owner so there *is* no contention — an
actor-style `Channel`, or confine all mutations to a single-threaded dispatcher:

```kotlin
// Confine mutable state to one thread → no locks, no races
class StatsCollector {
    private val confine = newSingleThreadContext("stats")
    private val data = mutableListOf<Sample>()
    suspend fun add(sample: Sample) = withContext(confine) { data += sample }
}
```

## Structured concurrency & cancellation

- Launch concurrent work inside a `coroutineScope { }` (or a `CoroutineScope`
  tied to a lifecycle). The scope won't return until all children finish — no
  leaked coroutines.
- If one child fails, siblings are cancelled and the exception propagates — by
  default, no silently-swallowed failures.
- Always make blocking/IO suspend and run it on the right dispatcher
  (`Dispatchers.IO`); never block `Dispatchers.Default`.
- Respect cancellation: check `isActive` / use cancellable suspend points in
  long loops.

## Keep concurrency testable

- **Make threading code pluggable** — inject the `CoroutineDispatcher` so tests
  swap in a deterministic one.
- Test the business logic **synchronously**; test concurrency with
  `runTest { }` + `TestDispatcher` from `kotlinx-coroutines-test`.
- Run tests with more tasks than threads, repeatedly, on different
  configurations. Intermittent failures are **real bugs** — never dismiss one as
  "just a fluke."
- Get the non-threaded code working first; don't debug concurrency and logic at
  the same time.

```kotlin
@Test
fun `fetches all sizes concurrently`() = runTest {
    val service = SizeService(dispatcher = StandardTestDispatcher(testScheduler))
    val total = service.totalSizes(listOf(url("a"), url("b")))
    assertEquals(expected, total)
}
```

## Checklist

- [ ] Concurrency code separated from business logic (own classes/edge)?
- [ ] Shared mutable state eliminated, or scope severely limited?
- [ ] Data immutable (`val`, `data class`, immutable collections) where shared?
- [ ] Coroutines launched in a structured scope; cancellation respected?
- [ ] Dispatcher injected so threading is pluggable and tests are deterministic?
- [ ] Intermittent test failures investigated, never ignored?
