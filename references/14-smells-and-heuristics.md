# Chapter 17 — Smells and Heuristics (Kotlin)

A review catalogue distilled from Robert C. Martin's list. Use it **smell-first**:
spot the smell, then jump to the chapter that fixes it. Each item keeps Martin's
original code (e.g. `G25`) so you can cross-reference the book.

---

## Comments (C)

- **C1 Inappropriate information** — changelog/author/ticket data belongs in
  git, not comments.
- **C2 Obsolete comment** — delete or update; a stale comment misleads.
- **C3 Redundant comment** — `i++ // increment i` adds nothing.
- **C4 Poorly written comment** — if you write one, make it good and brief.
- **C5 Commented-out code** — **delete it.** git remembers. → `03-comments.md`

## Environment (E)

- **E1 Build requires more than one step** — `./gradlew build` and you're done.
- **E2 Tests require more than one step** — one command runs the whole suite.

## Functions (F)

- **F1 Too many arguments** — 0–2 ideal; wrap clumps in a `data class`; use
  default/named args.
- **F2 Output arguments** — don't mutate a parameter to return data; return a
  value (prefer immutable).
- **F3 Flag arguments** — a `Boolean` param means the function does two things;
  split it or use an `enum`.
- **F4 Dead function** — delete uncalled methods. → `02-functions.md`

## General (G) — the big list

- **G1 Multiple languages in one file** — keep SQL/HTML/regex out of logic.
- **G2 Obvious behavior is unimplemented** — follow the Principle of Least
  Surprise; `Day.valueOf("Monday")` should just work.
- **G3 Incorrect behavior at the boundaries** — test every edge/corner case; don't
  rely on intuition.
- **G4 Overridden safeties** — don't suppress warnings, ignore failing tests, or
  `@Suppress` without cause.
- **G5 Duplication** — the #1 smell. Same code → extract function; same `when`
  on type → polymorphism/sealed; similar algorithm → TEMPLATE METHOD/STRATEGY.
  → `11-emergence-simple-design.md`
- **G6 Code at the wrong level of abstraction** — high-level constants/details
  leaking into a base interface; keep levels separated.
- **G7 Base classes depending on derivatives** — a base type should not know its
  subclasses.
- **G8 Too much information** — keep interfaces small; expose few methods. Tight,
  small interfaces = low coupling.
- **G9 Dead code** — code that never runs (unreachable branch, unused
  `catch`). Delete it.
- **G10 Vertical separation** — declare variables/functions close to their use.
- **G11 Inconsistency** — do similar things the same way; one verb per concept.
- **G12 Clutter** — remove empty constructors, unused vars, meaningless comments.
- **G13 Artificial coupling** — don't couple unrelated things (e.g. a constant
  parked in the wrong class).
- **G14 Feature envy** — a method that's more interested in another class's data
  than its own; move it there (Tell-Don't-Ask). → `05-objects...`
- **G15 Selector arguments** — same as flag args; `calc(true)` tells the reader
  nothing.
- **G16 Obscured intent** — dense/abbreviated code (Hungarian, magic numbers);
  make it expressive.
- **G17 Misplaced responsibility** — put code where a reader would *expect* it,
  not where it's convenient.
- **G18 Inappropriate static** — `static`/top-level when you might want
  polymorphism; favor instance methods you can override/inject.
- **G19 Use explanatory variables** — break expressions into well-named
  intermediates.
- **G20 Function names should say what they do** — if you must check the
  implementation to know, rename.
- **G21 Understand the algorithm** — actually understand it; don't poke until
  tests pass.
- **G22 Make logical dependencies physical** — if module A assumes something
  about B, ask B for it rather than hard-coding the assumption.
- **G23 Prefer polymorphism to if/else or switch** — one `when`-on-type may be
  ok; the *same* `when` repeated is a smell → sealed + dispatch.
- **G24 Follow standard conventions** — team style, enforced by tooling. →
  `04-formatting.md`
- **G25 Replace magic numbers with named constants** — `const val SECONDS_PER_DAY
  = 86_400`.
- **G26 Be precise** — don't assume; handle nulls, locks, rounding, currency
  explicitly. Use `BigDecimal`/value types for money, not `Double`.
- **G27 Structure over convention** — enforce design decisions with structure
  (sealed/abstract) that outvotes naming convention.
- **G28 Encapsulate conditionals** — extract `if (shouldBeDeleted(timer))` into a
  named predicate.
- **G29 Avoid negative conditionals** — `if (buffer.shouldCompact())` reads
  better than `if (!buffer.shouldNotCompact())`.
- **G30 Functions should do one thing.** → `02-functions.md`
- **G31 Hidden temporal couplings** — make call-order dependencies explicit (pass
  the result of step 1 into step 2) so they can't be reordered.
- **G32 Don't be arbitrary** — structure should communicate why it's that way.
- **G33 Encapsulate boundary conditions** — put `level + 1` in one named place,
  not sprinkled around.
- **G34 Functions should descend only one level of abstraction** — statements in
  a function should all be at the same level, one below the function name.
- **G35 Keep configurable data at high levels** — a constant/config value
  belongs at the top, passed down; don't bury it in a low-level function.
- **G36 Avoid transitive navigation** — Law of Demeter; don't write
  `a.b.c.doSomething()`. → `05-objects-and-data-structures.md`

## Names (N)

- **N1 Choose descriptive names** — ~90% of readability. → `01-meaningful-names.md`
- **N2 Names at the appropriate level of abstraction** — name the concept, not
  the implementation.
- **N3 Use standard nomenclature** — patterns (`Decorator`, `Factory`),
  `toString`, etc.
- **N4 Unambiguous names** — `doRename` over `r`.
- **N5 Long names for long scopes**; short names only for tiny scopes.
- **N6 Avoid encodings** — no Hungarian/`m_`/`I`-prefix.
- **N7 Names should describe side effects** — `getOrCreateOos()` not `getOos()`
  if it creates.

## Tests (T)

- **T1 Insufficient tests** — test everything that could plausibly break.
- **T2 Use a coverage tool** — Kover/JaCoCo show untested gaps.
- **T3 Don't skip trivial tests** — they document and they're cheap.
- **T4 An ignored test is a question about an ambiguity** — `@Ignore`/`@Disabled`
  records an open question.
- **T5 Test boundary conditions** — the middle is usually fine; edges aren't.
- **T6 Exhaustively test near bugs** — bugs cluster; when you find one, test
  around it thoroughly.
- **T7 Patterns of failure are revealing** — ordered, complete test cases expose
  patterns.
- **T8 Test coverage patterns can be revealing** — what's covered hints at why
  passing cases pass.
- **T9 Tests should be fast.** → `08-unit-tests.md`

---

## Kotlin-specific smells (additions to Martin's list)

- **`!!` (not-null assertion)** — a code smell; you're overriding the type
  system. Use `?.`, `?:`, `requireNotNull`, or restructure. → `06-error-handling.md`
- **`lateinit` overuse** — often hides a missing constructor injection; prefer
  passing the dependency in.
- **Platform types from Java** unchecked — annotate or wrap Java APIs so
  nullability is explicit at the boundary. → `07-boundaries.md`
- **`Double`/`Float` for money** — use `BigDecimal` or a `Money` value type (G26).
- **Mutable `var` / mutable collections exposed publicly** — expose `val` and
  read-only `List`/`Set`/`Map`; keep a private `_mutable` backing. → `05-...`
- **`data class` with behavior** — `data class` is for values; put real behavior
  in a regular class. → `09-classes.md`
- **`else` branch on a sealed `when`** — drop it so the compiler forces you to
  handle new subtypes. → `03-comments.md`
- **`GlobalScope` / `runBlocking` in production** — leaks/blocks; use structured
  concurrency and injected scopes/dispatchers. → `12-concurrency.md`
- **`companion object` as a junk drawer of statics** — prefer top-level
  functions or instance methods you can inject/override (G18).

## How to run a review with this file

1. Read the diff once for **duplication (G5)** and **naming (N1)** — they catch
   the most.
2. Scan functions for **size/one-thing (G30/F1/F3)** and **abstraction level
   (G34)**.
3. Check **error handling** (`!!`, swallowed exceptions, error codes).
4. Check **tests** (T-series): do they exist, are they fast, do they cover edges?
5. For each smell, link the author to the relevant reference file above.
