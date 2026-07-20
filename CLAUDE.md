# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

Academic project (ESGI 4th year, functional programming course). The template ships boilerplate only; the graded deliverable is an **ASCII drawing DSL interpreter** ("AsciiDraw") — see `énoncé (markdown).md` for the full spec. The program reads text commands (`canvas`, `point`, `line`, `rect`, `fill`, `clear`, `setchar`, `render`, `quit`), builds an immutable canvas state, and renders an ASCII grid to the terminal.

## Architecture & design docs

Design lives in `docs/` — read it before writing code:

- **`docs/DAT.md`** — technical architecture: components, data model (ADTs), execution flow, coordinate convention, error handling, test strategy, target file tree.
- **`docs/adr/0000-index.md`** — decision log (ADRs). Each structural choice (functional core/imperative shell, canvas representation, error handling, parsing, read loop, input sources) has a dedicated ADR with rationale and rejected alternatives.
- **`TODO.md`** — implementation roadmap: the ordered steps to build the program (phase 0 skeleton → model → pure core → I/O shell → Main → integration), each linked to its DAT/ADR reference. **Whenever you finish implementing a step, tick its checkbox (`- [ ]` → `- [x]`) in `TODO.md`.**

Scope of the docs: base program (levels 1–4). Bonus (`undo`) is out of scope; adding it later means a new ADR, not a rewrite.

## Commands

Run inside the `sbt` interactive shell (faster: JVM stays warm) or prefixed with `sbt` from the OS shell.

- `sbt` — interactive shell
- `run` — runs `fr.esgi.al.funprog.Main` (main class fixed in `build.sbt`; forked JVM with stdin connected)
- `compile` — compiles (also runs scalafmt and WartRemover — see below)
- `test` — runs all MUnit tests
- `testOnly example.HelloSuite` — run a single test suite
- `testOnly *StringSuite -- --tests=Chaine` — run tests whose name matches a filter within a suite
- `console` — Scala 3 REPL with project deps on the classpath

## Hard constraints (violating these = grade of zero)

Quick-reference guardrail; full list and rationale in `docs/DAT.md` §2 and the ADRs.

Banned in the drawing program's source: `return`, `while`, `null`, regex; `var` and mutable collections (`scala.collection.mutable.*`, `ArrayBuffer`, …); `throw` (use `Try`/`Either`, `exit` only at the boundary); non-exhaustive `if`/`match`; new libraries beyond `project/Dependencies.scala`; changing `build.sbt` compiler options.

## Build enforces strictness automatically

`build.sbt` fires these on `compile`, so code a normal Scala project tolerates fails here: `-Werror` (every warning an error — unused imports/locals/params, `-Wnonunit-statement`, `-Wvalue-discard`), `-Yexplicit-nulls`, WartRemover `Warts.all` as errors, scalafmt on compile. Mechanics detailed in `docs/DAT.md` §2.2.

**Practical consequence: iterate with small compiles.** A change that looks fine can fail on an unused import or a discarded value.

## Layout

Current template state (target package tree is in `docs/DAT.md` §10):

- `src/main/scala/progfun/Main.scala` — entry point `@main def Main` in package `fr.esgi.al.funprog` (note: dir is `progfun`, package is `fr.esgi.al.funprog`; the main class name in `build.sbt` must keep matching the package). Currently a placeholder.
- `project/Dependencies.scala` — the only allowed deps: `better-files` (file I/O), `munit` (test), `scalactic`.

## Tests

Strategy is in `docs/DAT.md` §9. Mechanics: MUnit — a suite is a class extending `munit.FunSuite`; tests are `test("name") { … }` bodies using `assertEquals` / `assert` (and `assertNotEquals`, `assertNoDiff`, `fail`, `compileErrors`). Put the pure logic behind testable functions so the drawing core can be tested without I/O.
