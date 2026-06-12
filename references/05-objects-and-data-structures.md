# Chapter 6 — Objects and Data Structures (Kotlin)

> Objects hide their data behind abstractions and expose functions that operate
> on that data. Data structures expose their data and have no meaningful
> functions. They are **virtual opposites**.

## 1. Data abstraction — hide implementation, expose behavior

A class should not merely push its variables out through getters/setters. That
just exposes the implementation. Expose *abstract* operations instead.

```kotlin
// ❌ concrete: leaks that coordinates are rectangular
class Point(var x: Double, var y: Double)

// ✅ abstract: caller can't tell if it's stored as polar or rectangular
interface Point {
    val r: Double          // radius
    val theta: Double      // angle
    fun setPolar(r: Double, theta: Double)
}
```

Another example — fuel level:

```kotlin
// ❌ exposes gallons + capacity; caller must do the math everywhere
interface Vehicle {
    val fuelTankCapacityInGallons: Double
    val gallonsOfGasoline: Double
}

// ✅ exposes the abstract concept the caller actually wants
interface Vehicle {
    val percentFuelRemaining: Double
}
```

## 2. The data/object anti-symmetry

This is the central trade-off of the chapter:

- **Objects (OO)** make it easy to add **new types** without changing existing
  functions, but hard to add **new operations** (every type must change).
- **Data structures + procedures** make it easy to add **new operations**
  without touching the types, but hard to add **new types** (every procedure
  must change).

Choose deliberately. Use a **sealed hierarchy** (data-structure style with a
central `when`) when *operations* change more often than *types*:

```kotlin
sealed interface Shape {
    data class Circle(val radius: Double) : Shape
    data class Square(val side: Double) : Shape
    data class Rectangle(val width: Double, val height: Double) : Shape
}

// Adding a new OPERATION (perimeter) touches one place; types stay closed.
fun Shape.area(): Double = when (this) {
    is Shape.Circle    -> Math.PI * radius * radius
    is Shape.Square    -> side * side
    is Shape.Rectangle -> width * height
}
```

Use **polymorphism** (true objects) when *types* change more often than
operations:

```kotlin
interface Shape {
    fun area(): Double          // adding a new TYPE doesn't touch the others
}
class Circle(private val r: Double) : Shape {
    override fun area() = Math.PI * r * r
}
```

> Mature programmers know the world is not strictly OO. Pick the structure that
> makes the *likely* changes cheap.

## 3. Data Transfer Objects — `data class`

A DTO is a class with public data and no behavior — perfect for `data class`.
Kotlin generates `equals`/`hashCode`/`toString`/`copy` for free:

```kotlin
data class AddressDto(
    val street: String,
    val city: String,
    val state: String,
    val zip: String,
)
```

Use `copy` instead of mutation to derive new values immutably:

```kotlin
val corrected = address.copy(zip = "90210")
```

## 4. The Law of Demeter — don't talk to strangers

A method should only call methods on: its own object, objects it created,
objects passed as arguments, and its direct components. **Don't navigate deep
chains** ("train wrecks").

```kotlin
// ❌ train wreck — couples caller to the whole object graph
val outputDir = ctx.options.scratchDir.absolutePath

// ✅ tell, don't ask — let the object do the work
ctx.createScratchFileStream(classFileName)
```

Note: Demeter is about reaching through *objects* that hide structure. Chaining
on a **data structure** (or a fluent builder / Kotlin collection pipeline) is
fine — those exist to expose data:

```kotlin
val names = users.filter { it.isActive }.map { it.name }   // ✅ not a violation
```

## 5. Hybrids are the worst of both worlds

Avoid classes that are half object (with significant behavior) and half data
structure (with public/mutable fields and getters/setters for everything). They
make it hard to add either new functions or new data structures.

```kotlin
// ❌ hybrid: behavior + fully-exposed mutable state
class Account {
    var balance: Double = 0.0          // anyone can mutate
    fun applyInterest() { balance *= 1.05 }
}

// ✅ encapsulated object: state is private, operations are abstract
class Account(initial: Money) {
    private var balance: Money = initial
    val currentBalance: Money get() = balance
    fun applyInterest(rate: Percentage) { balance += balance * rate }
}
```

## 6. Value objects over primitives

Wrap primitives that carry domain meaning so the type system enforces
correctness (avoids "primitive obsession", a smell from chapter 17):

```kotlin
@JvmInline
value class Email(val value: String) {
    init { require("@" in value) { "Invalid email: $value" } }
}

@JvmInline value class UserId(val value: Long)

// Now you can't accidentally pass an OrderId where a UserId is required.
fun findUser(id: UserId): User
```

## Checklist

- [ ] Does the class expose **behavior**, or just getters/setters over its fields?
- [ ] Did you choose OO vs sealed-`when` based on what changes more often?
- [ ] DTOs are `data class`es; new values via `copy`, not mutation?
- [ ] No train-wreck chains through objects (Law of Demeter)?
- [ ] No hybrid classes (behavior + exposed mutable data)?
- [ ] Domain primitives wrapped in `value class`es where it adds safety?
