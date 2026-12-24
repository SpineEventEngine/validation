---
name: plugin-portal-first-upload
description: The `io.spine.validation` plugin reaches the Gradle Plugin Portal only from a non-snapshot version, so publishing the re-published `2.0.0-M1` is the first time the Portal sees its declaration — check that `config`'s Portal validation step and the `spine-event-engine` account's CI credentials are in place before that publish.
metadata:
  type: project
  since: 2026-12-22
---

`gradle-plugin` applies `com.gradle.plugin-publish`, with `publishPlugins` disabled for any
version containing `snapshot`, as in tool-base and core-jvm-compiler. So CI's `publish` on
the snapshot track never contacts the Portal. The first `2.0.0-M1` was published before the
module applied the plugin, then unpublished for its empty `validation-java-bundle`, so the
re-published `2.0.0-M1` is the first upload of `io.spine.validation`. The Portal checks
a declaration only when it is sent: tool-base's `2.0.0-M1` reached both Maven repositories,
then the Portal rejected the forbidden tag `gradle`, and the version was left unattested
(tool-base#210). `config` #864 adds safeguards: `checkPluginTags` in `check`, and a workflow
step that runs `publishPlugins --validate-only` with the Portal keys before any upload. It
is newer than `3efbd9fc`, the `config` commit pinned at the first `2.0.0-M1`; the
re-published one pins `63904746`, which has it. The `pluginMaven` publication also carries
an `html-docs` JAR, which no Spine plugin had sent to the Portal before. `plugin-publish`
2.2.1 lists the built JARs of `pluginMaven` in the validation request, skipping the SBOM
(`spdx.json`), and `publishPlugins` depends on the `html-docs` JAR so it is built. It is
not confirmed that the Portal checks the classifiers at validation.

The Portal account is [`spine-event-engine`][portal-account]. It owns the published
`io.spine.*` plugins, such as `io.spine.compiler` and `io.spine.root`, so it already
publishes under the `io.spine` namespace. Still, the Portal reviews a newly published plugin
by hand, usually only its first version, so expect `io.spine.validation` to wait for
acceptance after its first upload; `publishPlugins` reports that, and the Portal emails the
account. CI gets the Portal keys from `.github/keys/gradle-plugin-portal.secret.properties.gpg`,
the same bytes as in core-jvm-compiler and in tool-base, which publishes `io.spine.root`
with them. `publishing.yml` decrypts that file and appends the result to `gradle.properties`,
where `publishPlugins` reads `gradle.publish.key` and `gradle.publish.secret`. The decryption
key is the organization secret `GRADLE_PORTAL_CREDENTIALS_KEY`, which `publish.yml` passes on
through `secrets: inherit`. Every `config` commit pinned since `3efbd9fc` decrypts and
appends the file. This repository has no Portal secret of its own.

**Why:** A Portal rejection after the Maven uploads leaves an immutable, unattested version.
Locally, `--validate-only` stops at "Missing publishing keys": only CI has them.

**How to apply:** Before merging the re-published `2.0.0-M1`, make sure a committed
`./config/pull` has brought `PluginPortal.kt` and the "Validate the publication to the Gradle
Plugin Portal" step of `publishing.yml`, and that `publish.yml` pins a `config` commit that
has them. If the Portal rejects the `html-docs` JAR in that step, nothing is uploaded yet:
drop that artifact from `pluginMaven` in `gradle-plugin/build.gradle.kts`. If it rejects
the JAR only on upload, the Maven repositories may already have the version: drop the
artifact and publish the next version. Also, before merging that version, check the
credentials: `gh api repos/SpineEventEngine/validation-compiler/actions/organization-secrets` must
list `GRADLE_PORTAL_CREDENTIALS_KEY` (the command shows names only), and the `.gpg` file
must still match the one in tool-base.

[portal-account]: https://plugins.gradle.org/u/spine-event-engine
