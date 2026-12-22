---
name: plugin-portal-first-upload
description: The `io.spine.validation` plugin reaches the Gradle Plugin Portal only from a non-snapshot version, so the first milestone or release is the first time the Portal sees its declaration — check `config`'s Portal validation step is in place before that publish.
metadata:
  type: project
  since: 2026-12-22
---

`gradle-plugin` applies `com.gradle.plugin-publish`, and its `publishPlugins` task is disabled
for any version containing `snapshot` (as in tool-base and core-jvm-compiler), so CI's
`publish` on the snapshot track never contacts the Portal. The first `2.0.0-M<N>` or release
is the first upload of `io.spine.validation`. The Portal checks a declaration only when it is
sent: tool-base's `2.0.0-M1` reached both Maven repositories, then the Portal rejected the
forbidden tag `gradle`, which left the version unattested (tool-base#210).

`config` (#864, after the `3efbd9fc` pin of `2.0.0-M1`) adds the safeguards: `checkPluginTags`
in `check`, and a workflow step running `publishPlugins --validate-only` with the Portal keys
before any upload. The publication also carries an `html-docs` JAR and an SBOM.
`plugin-publish` skips the SBOM (`spdx.json`) and sends the `html-docs` JAR. Its protocol
accepts any classifier of a `jar`, but no Spine plugin had sent one to the Portal before.

**Why:** A Portal rejection after the Maven uploads leaves an immutable, unattested version.
Locally, `--validate-only` stops at "Missing publishing keys": only CI has them.

**How to apply:** Before merging the first non-snapshot version, make sure `./config/pull`
brought `PluginPortal.kt` and the "Validate the publication to the Gradle Plugin Portal" step
of `publishing.yml`. Check that `publish.yml` pins a `config` commit that has them. If the
Portal rejects the `html-docs` JAR there, nothing is uploaded yet: drop that artifact from
`pluginMaven` in `gradle-plugin/build.gradle.kts`.
