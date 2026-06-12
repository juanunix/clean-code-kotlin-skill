# Chapter 5 — Formatting (Kotlin)

> Code formatting is about **communication**, and communication is the
> professional developer's first order of business.

You will write code today and it will be read, changed, and maintained long
after. Consistent formatting lowers the cost of every future read. **Agree on a
style as a team and let a tool enforce it** — never argue formatting in review.

## Vertical formatting — the newspaper metaphor

A source file should read like a newspaper article: the name at the top tells
you if you're in the right place, the topmost parts give high-level concepts and
algorithms, and detail increases as you go down.

- **Keep files small.** Most files should be well under ~500 lines; many of the
  best are 100–200. A 3000-line file is a code smell.
- **Vertical openness** — blank lines separate concepts. Put a blank line
  between functions, between the package/import block and the code, and between
  groups of related declarations.
- **Vertical density** — lines that are tightly related should appear together,
  with no gratuitous blank lines or comments breaking them up.
- **Vertical distance** — related things should be close:
  - Local variables declared as close as possible to their use.
  - Dependent functions: the caller above the callee (step-down rule).
  - Conceptually similar functions grouped together.

```kotlin
package com.acme.billing                 // ← who/where (top of the "article")

import java.time.Instant                 // ← imports, then a blank line

class InvoiceService(                     // ← high level first
    private val taxPolicy: TaxPolicy,
    private val clock: Clock,
) {
    fun issue(order: Order): Invoice {    // ← public policy near the top
        val lines = order.toInvoiceLines()
        val tax = taxPolicy.taxFor(lines)
        return Invoice(lines, tax, clock.now())
    }

    private fun Order.toInvoiceLines(): List<InvoiceLine> =   // ← detail below
        items.map { InvoiceLine(it.name, it.price, it.quantity) }
}
```

## Horizontal formatting

- **Keep lines short.** Kotlin's official guideline is a **100-column** limit.
  You should rarely need to scroll right.
- **Horizontal openness** — spaces around binary operators and after commas;
  no space between a function name and its `(`.

  ```kotlin
  val total = price * quantity + shipping     // ✅
  fun area(width: Int, height: Int) = width * height
  ```

- **Indentation** — 4 spaces per level, no tabs (Kotlin convention). Don't
  collapse short blocks onto one line just to save space; keep the structure
  visible.
- **Break long call chains / parameter lists** one item per line, with the
  closing paren on its own line:

  ```kotlin
  val user = User(
      id = id,
      name = name,
      email = email,
      createdAt = clock.now(),
  )                                         // trailing comma → clean diffs

  val activeAdmins = users
      .filter { it.isActive }
      .filter { it.role == Role.ADMIN }
      .sortedBy { it.name }
  ```

## Team rules beat personal preference

A team's code should look like it was written by a single person. Pick the
Kotlin official style, encode it once, and enforce it mechanically.

## Let tooling enforce it (don't hand-format)

Add a formatter/linter so formatting is never a manual or review concern:

- **ktlint** (anti-bikeshed formatter + linter that follows the official style):

  ```bash
  ktlint --format     # auto-fix
  ```

- **detekt** for broader style/complexity rules.
- In Gradle, the `org.jlleitschuh.gradle.ktlint` plugin wires `ktlintCheck` /
  `ktlintFormat` into the build, and a pre-commit hook + CI gate keeps every
  commit clean. (See the companion `code-quality` skill for full setup.)
- Enable **"Reformat with `editorconfig`"** / official Kotlin style in the IDE
  and commit a `.editorconfig` so everyone is aligned.

Minimal `.editorconfig`:

```ini
[*.{kt,kts}]
indent_size = 4
max_line_length = 100
ij_kotlin_allow_trailing_comma = true
ij_kotlin_allow_trailing_comma_on_call_site = true
insert_final_newline = true
```

## Checklist

- [ ] File small enough to grasp (well under ~500 lines)?
- [ ] Reads top-down: high-level first, callers above callees?
- [ ] Blank lines separate concepts; related lines kept dense?
- [ ] Locals declared near first use?
- [ ] Lines ≤ 100 cols; long lists/chains broken one item per line?
- [ ] Formatting enforced by ktlint/detekt + `.editorconfig`, not by hand?
