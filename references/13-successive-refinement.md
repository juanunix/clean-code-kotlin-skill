# Chapter 14 — Successive Refinement (Kotlin walkthrough)

> Clean code is not written by following a set of rules in one pass. **You don't
> become a software craftsman by learning a list of heuristics. Professionalism
> and craftsmanship come from values that drive disciplines.** Code is made
> clean by *successive refinement*: get it working, then relentlessly improve it
> while the tests stay green.

The book's case study takes a command-line argument parser (`Args`) from an
ugly first draft to a clean design **one tiny refactoring at a time**. Here is
the same discipline, in Kotlin.

## The starting point — it works, but it's a mess

A first draft that parses flags like `-l -p 8080 -d /tmp`. It compiles and
passes a couple of tests, but everything is tangled into one method with mixed
responsibilities, primitive maps, and ad-hoc error handling.

```kotlin
// ❌ DRAFT: one big method, mixed concerns, stringly-typed, fragile
class Args(schema: String, args: Array<String>) {
    private val booleans = mutableMapOf<Char, Boolean>()
    private val strings = mutableMapOf<Char, String>()
    private val ints = mutableMapOf<Char, Int>()
    var valid = true; private set

    init {
        for (element in schema.split(",")) {
            val c = element.trim()[0]
            when {
                element.endsWith("*") -> strings[c] = ""
                element.endsWith("#") -> ints[c] = 0
                else -> booleans[c] = false
            }
        }
        var i = 0
        while (i < args.size) {
            val arg = args[i]
            if (arg.startsWith("-")) {
                val c = arg[1]
                when {
                    booleans.containsKey(c) -> booleans[c] = true
                    strings.containsKey(c)  -> strings[c] = args[++i]
                    ints.containsKey(c)     -> ints[c] = args[++i].toInt()  // can crash
                    else -> valid = false
                }
            }
            i++
        }
    }

    fun getBoolean(c: Char) = booleans[c] ?: false
    fun getString(c: Char) = strings[c] ?: ""
    fun getInt(c: Char) = ints[c] ?: 0
}
```

Smells: parsing + schema-building + storage all in one `init`; three parallel
maps (duplication); `toInt()` can throw `NumberFormatException`; `valid` flag is
a primitive error code; adding a new type (e.g. `Double`) means editing five
places.

## The refinement, step by step

**Each step keeps all tests green.** Run them after every change.

### Step 1 — Cover it with tests first

Before refactoring anything, pin the current behavior:

```kotlin
@Test fun `parses a boolean flag`() {
    val args = Args("l", arrayOf("-l"))
    assertTrue(args.getBoolean('l'))
}
@Test fun `parses string and int flags`() {
    val args = Args("p#,d*", arrayOf("-p", "8080", "-d", "/tmp"))
    assertEquals(8080, args.getInt('p'))
    assertEquals("/tmp", args.getString('d'))
}
```

### Step 2 — Replace the parallel maps with one abstraction (kill duplication)

The three maps are the same concept ("a marshaled argument value") three times.
Extract an interface and one implementation per type — now a *new type is a new
class* (Open/Closed), not an edit in five places.

```kotlin
interface ArgumentMarshaler {
    fun set(value: String?)
}

class BooleanMarshaler : ArgumentMarshaler {
    var value = false; private set
    override fun set(value: String?) { this.value = true }
}

class StringMarshaler : ArgumentMarshaler {
    var value = ""; private set
    override fun set(value: String?) { this.value = value.orEmpty() }
}

class IntMarshaler : ArgumentMarshaler {
    var value = 0; private set
    override fun set(value: String?) {
        this.value = value?.toIntOrNull()
            ?: throw ArgsException(ErrorCode.INVALID_INTEGER, value)
    }
}
```

### Step 3 — Separate the responsibilities (SRP)

Pull schema parsing, argument parsing, and value access apart so each has one
reason to change:

```kotlin
class Args(schema: String, args: Array<String>) {
    private val marshalers = SchemaParser(schema).parse()      // one concern
    private val argsFound: Set<Char> = ArgumentParser(marshalers, args).parse() // another

    fun getBoolean(c: Char) = (marshalers[c] as? BooleanMarshaler)?.value ?: false
    fun getString(c: Char)  = (marshalers[c] as? StringMarshaler)?.value ?: ""
    fun getInt(c: Char)     = (marshalers[c] as? IntMarshaler)?.value ?: 0
    fun has(c: Char) = c in argsFound
}
```

### Step 4 — Replace the `valid` error-code with real exceptions (ch. 7)

```kotlin
enum class ErrorCode { UNEXPECTED_ARGUMENT, MISSING_STRING, INVALID_INTEGER, MISSING_INTEGER }

class ArgsException(
    val code: ErrorCode,
    val argId: Char? = null,
    val parameter: String? = null,
) : Exception() {
    override val message: String get() = when (code) {
        ErrorCode.UNEXPECTED_ARGUMENT -> "Argument -$argId unexpected."
        ErrorCode.MISSING_STRING      -> "Could not find string for -$argId."
        ErrorCode.INVALID_INTEGER     -> "Argument -$argId expects an integer but was '$parameter'."
        ErrorCode.MISSING_INTEGER     -> "Could not find integer for -$argId."
    }
}
```

Now the happy path returns clean values, and callers `try`/`catch` *one*
exception type with a good message — no `valid` flag threaded through.

### Step 5 — Express intent; minimize (ch. 12)

Rename, inline trivial helpers, delete dead code, make functions single-purpose.
Stop when the code says exactly what it does and nothing is duplicated — not
when some metric says so.

## The lesson

> It is not enough for code to work. **Code that works is often badly broken.**
> The programmer who is satisfied with merely working code is not professional.

- Working ≠ clean. Always budget time to refine *after* it works.
- Refinement is a sequence of **tiny, test-protected steps**, never a big
  rewrite — keep the bar green the whole way.
- The mess accumulates fast and is nearly impossible to clean later ("we'll fix
  it after the release" — you won't). Keep it clean **continuously**.
- The skills that drive this are exactly the previous chapters: names,
  functions, SRP, error handling, no duplication, tests.

## Checklist

- [ ] Did you pin behavior with tests *before* refactoring?
- [ ] Is each refactoring step small, with tests green after it?
- [ ] Did duplication (parallel maps/branches) collapse into one abstraction?
- [ ] Responsibilities separated (parse vs. store vs. access)?
- [ ] Error codes replaced by exceptions / results with context?
- [ ] Did you actually stop and clean up *after* it worked — not ship the draft?
