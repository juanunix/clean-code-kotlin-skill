# Chapter 16 — Refactoring `SerialDate` (Kotlin walkthrough)

> Martin takes a real, widely-used class — `org.jfree.date.SerialDate` by David
> Gilbert — and walks a **full code review + refactoring** end to end. The
> guiding sequence: **First make it work. Then make it right.** You can only
> safely "make it right" once tests prove it works.

`SerialDate` represents a calendar date as a day-number (like a serial number),
independent of `java.util.Date`'s quirks. It works, and it's good code — but
Martin finds plenty to improve. Here is the same review, in Kotlin terms.

## Step 0 — First make it work: build a safety net

Before changing anything, raise the test coverage. The original ships with
*some* tests; Martin writes many more (and a coverage tool reveals the gaps).
You cannot refactor what you cannot verify.

```kotlin
@Test fun `isLeapYear is true for years divisible by 4 but not 100`() {
    assertTrue(DayDate.isLeapYear(2024))
    assertFalse(DayDate.isLeapYear(1900))   // divisible by 100, not 400
    assertTrue(DayDate.isLeapYear(2000))    // divisible by 400
}

@Test fun `addMonths rolls the year over correctly`() {
    val date = SpreadsheetDate(31, Month.DECEMBER, 2025)
    val result = date.plusMonths(1)
    assertEquals(SpreadsheetDate(31, Month.JANUARY, 2026), result)
}
```

> "Get the boundary conditions tested" (T5): month rollovers, leap years,
> last-day-of-month clamping — exactly where date code breaks.

## Step 1 — Make it right: the review, by category

### Comments (chapter 4)

- Delete the **changelog / journal** comment block at the top — git owns history
  (C1/C5).
- Delete **redundant** Javadoc that just restates the signature
  (`/** The day. */ val day`).
- Keep only **informative** comments (the description of *what a serial date is*
  belongs as a class KDoc). → `03-comments.md`

### Replace `int` constants with real enums (G25, type safety)

The original uses `int` constants for months and days-of-week (`public static
final int JANUARY = 1; …`). Kotlin: model them as `enum class`, which removes a
whole category of "is 13 a valid month?" bugs and makes APIs self-documenting.

```kotlin
// ❌ original: stringly/inty-typed, easy to pass a wrong number
fun plusMonths(months: Int): DayDate
val MONDAY = 1

// ✅ enums carry the domain; the type forbids invalid values
enum class Month(val index: Int, val lastDay: Int) {
    JANUARY(1, 31), FEBRUARY(2, 28), MARCH(3, 31), APRIL(4, 30),
    MAY(5, 31), JUNE(6, 30), JULY(7, 31), AUGUST(8, 31),
    SEPTEMBER(9, 30), OCTOBER(10, 31), NOVEMBER(11, 30), DECEMBER(12, 31);

    companion object {
        fun fromIndex(index: Int): Month =
            entries.firstOrNull { it.index == index }
                ?: throw IllegalArgumentException("Invalid month index: $index")
    }
}

enum class Day { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY }
```

### Names (chapter 2)

- The class name `SerialDate` describes the *implementation* (a serial number),
  not the concept. Martin renames it to **`DayDate`** — name the abstraction,
  not the mechanism (N2). The concrete impl keeps the mechanism name:
  `SpreadsheetDate`.
- Fix abbreviations and unclear parameter names; one verb per concept (N1/G11).

```kotlin
abstract class DayDate {                 // ✅ the abstraction
    abstract val ordinalDay: Int         // days since the epoch
    abstract val month: Month
    abstract val year: Int
    // …
}

class SpreadsheetDate : DayDate() { /* the serial-number implementation */ }
```

### Kill dead & unused code (G9)

Remove unused methods, unreachable branches, and constants nobody references.
Martin deletes a surprising amount. Dead code rots and misleads. → `14-smells...`

### Eliminate the misplaced statics → move behavior onto the type (G18/G17)

Free-floating `static` helpers (`stringToWeekday`, `isLeapYear`,
`lastDayOfMonth`) belong with the data they operate on. In Kotlin, attach them
to the enum or as members so the responsibility sits where a reader expects it.

```kotlin
// ✅ behavior lives next to the data it concerns (Feature Envy fixed, G14)
fun Month.lastDayIn(year: Int): Int =
    if (this == Month.FEBRUARY && DayDate.isLeapYear(year)) 29 else lastDay
```

### Encapsulate conditionals; remove magic numbers (G25/G28)

```kotlin
// ❌ magic numbers in leap-year math
year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)

// ✅ named, encapsulated
object DayDate {
    fun isLeapYear(year: Int): Boolean {
        val divisibleBy4 = year % 4 == 0
        val divisibleBy100 = year % 100 == 0
        val divisibleBy400 = year % 400 == 0
        return if (divisibleBy100) divisibleBy400 else divisibleBy4
    }
}
```

### Tighten the abstraction: abstract methods, not exposed internals

`DayDate` should expose *what a date can do* (compare, add months, find the
nearest weekday) and hide *how it's stored*. Make the storage `protected`/private
in `SpreadsheetDate`; the public surface is abstract operations. → `05-objects...`

```kotlin
abstract class DayDate : Comparable<DayDate> {
    abstract fun plusDays(days: Int): DayDate
    abstract fun plusMonths(months: Int): DayDate
    abstract fun plusYears(years: Int): DayDate
    abstract val dayOfWeek: Day

    fun isInRange(d1: DayDate, d2: DayDate): Boolean {
        val (low, high) = listOf(d1, d2).sorted().let { it[0] to it[1] }
        return this in low..high
    }

    override fun compareTo(other: DayDate): Int = ordinalDay - other.ordinalDay
    protected abstract val ordinalDay: Int
}
```

## The sequence that matters

1. **Make it work** — raise coverage, pin behavior, especially boundaries.
2. **Make it right** — comments, names, enums-for-ints, dead-code removal,
   relocate statics, encapsulate conditionals, tighten the abstraction.
3. Do it in **tiny steps**, tests green after each. Never a big-bang rewrite.

> "It is not enough for code to work." Working `SerialDate` was *good* code; the
> review still made it materially cleaner. Every codebase you inherit is an
> invitation to leave it better than you found it.

## The lessons

- **Tests are the precondition for refactoring**, not an afterthought
  (chapter 9). Cover boundaries before you touch anything.
- Prefer **types over primitives**: enums and value classes delete whole bug
  categories (G25/primitive obsession).
- **Name the abstraction, not the implementation** (`DayDate`, not
  `SerialDate`).
- Put behavior **where the data is**; eliminate stray statics and dead code.
- A working module is still worth reviewing — professionalism means making
  "right" follow "works."

## Checklist

- [ ] Raised coverage (esp. boundaries) **before** refactoring?
- [ ] Replaced `int`/`String` constants with `enum class` / value types?
- [ ] Renamed types/methods to the abstraction, not the mechanism?
- [ ] Deleted dead code, journal comments, redundant docs?
- [ ] Moved stray `static` helpers onto the type that owns the data?
- [ ] Encapsulated conditionals, named the magic numbers?
- [ ] Public surface is abstract operations; storage hidden?
- [ ] Every change verified by green tests, one small step at a time?
