---
name: clean-code-kotlin
description: >-
  Apply the principles from Robert C. Martin's "Clean Code" to Kotlin code,
  chapter by chapter, with idiomatic, well-structured Kotlin examples. Use when
  the user asks to write, review, refactor or clean up Kotlin following Clean
  Code; mentions meaningful names, small functions, comments, formatting,
  objects vs data structures, error handling, boundaries, unit tests / TDD /
  FIRST, classes / SRP, systems / dependency injection, simple design /
  emergence, concurrency, or code smells & heuristics. Each chapter maps to a
  reference file with before/after Kotlin snippets and a checklist.
---

# Clean Code in Kotlin

A practical, chapter-by-chapter adaptation of Robert C. Martin's *Clean Code:
A Handbook of Agile Software Craftsmanship* to **idiomatic Kotlin**.

Use this skill to **write**, **review**, or **refactor** Kotlin so that it
reads well, is easy to change, and minimizes the cost of understanding. Every
chapter of the book has a dedicated reference file under `references/` with:

- the core rules of the chapter, condensed,
- **❌ before / ✅ after** Kotlin examples that are realistic and idiomatic
  (coroutines, sealed classes, data classes, extension functions, `Result`,
  null-safety — not Java-in-Kotlin),
- a short checklist to apply during review.

## The one rule that powers all the others

> **Leave the code cleaner than you found it** (the Boy Scout Rule).
> Clean code is not written once; it is *kept* clean through continuous small
> improvements. You don't need permission to rename a confusing variable or
> split an overgrown function while you're already in the file.

Clean code is **code that reads like well-written prose**: it reveals intent,
has no duplication, does one thing per unit, and surprises no one. The cost of
software is dominated by *reading* code, not writing it — optimize for the
reader.

## How to use this skill

1. **Writing new Kotlin** → skim the checklists below, then open the reference
   file for whatever you're working on (e.g. naming a class, designing an API,
   handling errors).
2. **Reviewing / refactoring** → go smell-first: open
   `references/14-smells-and-heuristics.md`, identify the smell, then jump to
   the chapter that fixes it.
3. **Teaching / explaining** → each reference file stands alone and can be read
   top to bottom.

Always prefer **idiomatic Kotlin** over a literal port of the book's Java:
favor immutability (`val`), null-safety over null checks, data/sealed classes
over getter/setter boilerplate, extension functions over utility classes,
`when` exhaustiveness over `instanceof` ladders, and coroutines over raw
threads.

## Chapter map

| # | Book chapter | Reference file | One-line takeaway |
|---|--------------|----------------|-------------------|
| 1 | Clean Code | *this file* | Optimize for the reader; follow the Boy Scout Rule. |
| 2 | Meaningful Names | `references/01-meaningful-names.md` | Names must reveal intent; no encodings, no noise. |
| 3 | Functions | `references/02-functions.md` | Small, do one thing, one level of abstraction, few args. |
| 4 | Comments | `references/03-comments.md` | The best comment is the one you didn't need to write. |
| 5 | Formatting | `references/04-formatting.md` | Format for readability; let a tool enforce it. |
| 6 | Objects & Data Structures | `references/05-objects-and-data-structures.md` | Hide data behind behavior, or expose it — not both. |
| 7 | Error Handling | `references/06-error-handling.md` | Exceptions/`Result` over codes; never return/pass null. |
| 8 | Boundaries | `references/07-boundaries.md` | Wrap third-party APIs; own your boundaries. |
| 9 | Unit Tests | `references/08-unit-tests.md` | TDD, one concept per test, keep tests F.I.R.S.T. |
| 10 | Classes | `references/09-classes.md` | Small, single responsibility, high cohesion. |
| 11 | Systems | `references/10-systems.md` | Separate construction from use; inject dependencies. |
| 12 | Emergence | `references/11-emergence-simple-design.md` | Kent Beck's 4 rules of simple design. |
| 13 | Concurrency | `references/12-concurrency.md` | Isolate and limit mutable shared state; use coroutines. |
| 14 | Successive Refinement | `references/13-successive-refinement.md` | Working ≠ clean; refine in tiny test-protected steps. |
| 15 | JUnit Internals | `references/15-junit-internals.md` | Refactor others' good code respectfully (Boy Scout). |
| 16 | Refactoring SerialDate | `references/16-refactoring-serialdate.md` | First make it work, then make it right. |
| 17 | Smells & Heuristics | `references/14-smells-and-heuristics.md` | A catalogue of what to look for in review. |

> Chapters 14–16 are long worked **case studies** rather than new rules: a
> step-by-step refactoring (`13`), a respectful review of JUnit's
> `ComparisonCompactor` (`15`), and an end-to-end refactor of `SerialDate`
> (`16`) — all re-expressed in Kotlin. The appendices (Concurrency II,
> cross-references) are distilled into `12` and `14`.

## Worked example — everything at once

`references/00-worked-example/` is a complete Gradle + Kotlin project (a
checkout domain) that applies **every chapter together**: layered
`domain`/`app`/`infra`, value objects, sealed results, dependency injection,
decorators, a composition root, F.I.R.S.T. tests with builders, and an enforced
ktlint/detekt/`.editorconfig` quality gate. Its `README.md` maps each file to
the chapters it demonstrates and shows the "God-method" *before* it replaces.
Point here when the user wants to see clean Kotlin assembled end-to-end, not one
rule in isolation.

## Master checklist (quick gate)

**Names** — Does each name tell you *why it exists, what it does, how it's used*
without a comment?
**Functions** — Under ~20 lines? Does one thing? One level of abstraction?
≤ 3 args, no boolean flags?
**Comments** — Could the code itself say this? Any commented-out / out-of-date
comments to delete?
**Errors** — Null-safety instead of `null` returns? Failures modeled with
exceptions, `Result`, or sealed types — never error codes?
**Classes** — One reason to change? Cohesive? Depends on abstractions, not
concretions?
**Tests** — Fast, isolated, repeatable, self-validating, written first/alongside?
One assert *concept* per test?
**Duplication** — Is this logic stated exactly once?
