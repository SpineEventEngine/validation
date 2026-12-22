---
name: plugin-portal-first-upload
description: The `io.spine.validation` plugin reaches the Gradle Plugin Portal only from a non-snapshot version, so the first one after `2.0.0-M1` is the first time the Portal sees its declaration — check `config`'s Portal validation step is in place before that publish.
metadata:
  type: project
  since: 2026-12-22
---

`gradle-plugin` applies `com.gradle.plugin-publish`, with `publishPlugins` disabled for any
version containing `snapshot`, as in tool-base and core-jvm-compiler. So CI's `publish` on
the snapshot track never contacts the Portal. `2.0.0-M1` was published before the module
applied the plugin, so the first non-snapshot version after it is the first upload of
`io.spine.validation`. The Portal checks a declaration only when it is sent: tool-base's
`2.0.0-M1` reached both Maven repositories, then the Portal rejected the forbidden tag
`gradle`, and the version was left unattested (tool-base#210). `config` #864 adds safeguards:
`checkPluginTags` in `check`, and a workflow step that runs `publishPlugins --validate-only`
with the Portal keys before any upload. It is newer than `3efbd9fc`, the `config` commit
pinned at `2.0.0-M1`. The `pluginMaven` publication also carries an `html-docs` JAR, which
no Spine plugin had sent to the Portal before. `plugin-publish` 2.2.1 lists the built JARs
of `pluginMaven` in the validation request, skipping the SBOM (`spdx.json`), and
`publishPlugins` depends on the `html-docs` JAR so it is built. It is not confirmed that
the Portal checks the classifiers at validation.

**Why:** A Portal rejection after the Maven uploads leaves an immutable, unattested version.
Locally, `--validate-only` stops at "Missing publishing keys": only CI has them.

**How to apply:** Before merging the first non-snapshot version, make sure a committed
`./config/pull` has brought `PluginPortal.kt` and the "Validate the publication to the Gradle
Plugin Portal" step of `publishing.yml`, and that `publish.yml` pins a `config` commit that
has them. If the Portal rejects the `html-docs` JAR in that step, nothing is uploaded yet:
drop that artifact from `pluginMaven` in `gradle-plugin/build.gradle.kts`. If it rejects
the JAR only on upload, the Maven repositories may already have the version: drop the
artifact and publish the next version.
