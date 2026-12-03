---
slug: move-to-core-jvm-881
branch: claude/validation-dependency-migration-efb2c2
owner: claude
status: in-progress
started: 2026-12-03
---

## Goal

Validation builds green on the latest Spine SDK set: Base `.470`, CoreJvm `.881`,
Compiler `.088`, CoreJvm Compiler `.121`, Time `.254`. The shared `config` is
pulled to its latest `master`. The docs and the dependency reports carry the
bumped version.

## Context

- CoreJvm `.830` (SpineEventEngine/core-jvm#1754) made `@External` a no-op.
  The Compiler dropped it in SpineEventEngine/compiler#104. Validation already
  dropped it from its reactions and docs in #345 (`f6d0f5a119`).
- CoreJvm `.870` (SpineEventEngine/core-jvm#1769) removed `EntityVisibility`;
  Base `.470` deprecated `(entity).visibility`. An entity state is internal
  only with `(internal_type)`. Validation sets no visibility and uses no
  `Visibility` API. Its `context` views are projections, which were `FULL` and
  stay not internal.
- Compiler `.088` (SpineEventEngine/compiler#106) moves the Compiler CLI to
  CoreJvm `.881`. The CLI fat JAR bundles its own CoreJvm, so the CLI version,
  set by `Compiler.dogfoodingVersion`, decides which CoreJvm runs the
  Validation views and reactions at code-generation time.
- CoreJvm Compiler `.121` still requests Compiler `.087`; the explicit
  `Compiler` pins win by conflict resolution.
- `Validation.version` stays `.472`, the `validation-java-bundle` version that
  `core-jvm-plugins:.121` pins.

## Plan

- [x] `./config/pull`
- [x] Bump `local/` pins and `validationVersion` to `.474`
- [x] Full `./gradlew build dokkaGenerate`; fix what breaks (nothing broke)
- [x] Regenerate `docs/dependencies` (from the full build)
- [x] Re-embed the version in the docs (against the pinned submodules)
- [x] Move `spine-examples/hello-validation` to Validation `.474` and CoreJvm
  Compiler `.121`, then the `docs/_examples` pin (verified against `.474` from
  Maven Local; it publishes on merge)

## Log

- 2026-12-03 — config pulled; pins bumped; waiting for Compiler `.088` to be
  published (Publish run in progress).
- 2026-12-03 — Compiler `.088` published. Full build green: 987 tests,
  `:tests:time` 12/12. Codegen runs `compiler-cli-all:.088`. Runtime and
  bundle both `.472` in `pom.xml`. Docs re-embedded; `checkSamples` passes.
- 2026-12-03 — Examples moved in
  https://github.com/spine-examples/hello-validation/pull/3 (`c73fa4e`);
  `docs/_examples` pinned there. `:docs:buildAll` and `checkSamples` pass.
