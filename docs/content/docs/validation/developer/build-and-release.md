---
title: Build, packaging, and release
description: How the multi-project build is wired and how Spine Validation artifacts are produced and shipped.
headline: Documentation
---

# Build, packaging, and release

This page describes how the Gradle multi-project build is wired, what each
publishable module produces, and how the resulting artifacts reach downstream
consumers. It is the contributor-side counterpart to “[Adding Validation to your
build](../user/01-getting-started/adding-to-build.md)” in the User's Guide:
where that page shows how a *consumer* applies the plugin, this page shows how
the plugin and its dependencies are *produced*.

For day-to-day commands (`./gradlew build`, `./gradlew dokka`, …) see
[`running-builds.md`][running-builds] in the shared agent guidelines; this page
focuses on the structure rather than the commands.

## The multi-project layout

The repository is a single Gradle build. Subprojects are declared in
[`settings.gradle.kts`][settings] and split into three groups:

| Group          | Modules                               | Role                                                                             |
|----------------|---------------------------------------|----------------------------------------------------------------------------------|
| Core library   | `:context`, `:java`                   | The validation model and the Java code generator.                                |
| Distribution   | `:java-bundle`, `:gradle-plugin`      | Packaging layer that turns the core library into something a consumer can apply. |
| Tests and docs | `:context-tests`, `:tests:*`, `:docs` | Compilation tests, integration suites, and the documentation site.               |

Every published JVM subproject applies the [`module`][module-convention]
convention plugin from `buildSrc/`, which sets up Java + Kotlin compilation,
the Detekt and PMD analyzers, the Dokka and Javadoc tasks, the Spine BOMs, and
`maven-publish`. The [`fat-jar`][fat-jar-convention] convention layers shadow
JAR packaging on top of `module` for `:java-bundle` (see below). The `:tests:*`
modules do not publish, so they apply `id("module-testing")` instead — a
lighter convention that wires up JUnit, Kotest, and Truth as test dependencies
and registers the test tasks without bringing in the publishing machinery.

The single source of truth for the project version is
[`version.gradle.kts`][version-gradle], which exposes `validationVersion`
through Gradle's `extra` properties:

<embed-code
  file="$root/version.gradle.kts"
  start="validationVersion"
  end="validationVersion">
</embed-code>
```kotlin
extra.set("validationVersion", "2.0.0-M2-SNAPSHOT.001")
```

The root build script applies this file under `allprojects { … }` and assigns
`validationVersion` to `project.version` for every subproject, so a single bump
in `version.gradle.kts` moves every artifact this repository publishes — there
is no per-module version state to keep in sync.

The runtime library, `spine-validation-runtime`, is not a part of this build. It is
developed in the [`validation-runtime`][validation-runtime] repository and has its own
version, which this repository pins as `Validation.runtimeVersion` under `buildSrc/`.

## Publishable modules

The core library and the distribution layer publish; the test modules and
`:docs` do not. The publishing setup lives in [`build.gradle.kts`][root-build]:

<embed-code
  file="$root/build.gradle.kts"
  start="spinePublishing \{"
  end="^}">
</embed-code>
```kotlin
spinePublishing {
    artifactPrefix = "spine-validation-"
    toolArtifactPrefix = "validation-"
    modules = setOf(
        "context",
        "java",
        "java-settings",
        "java-bundle",
    )
    modulesWithCustomPublishing = setOf(
        "java-bundle",
        "gradle-plugin",
    )
    destinations = with(PublishingRepos) {
        setOf(
            gitHub("validation-compiler"),
            cloudArtifactRegistry
        )
    }
}
```

Two artifact prefixes coexist because `:java-bundle` and `:gradle-plugin` belong
to the `io.spine.tools` group and use the `validation-` prefix, while the rest
of the modules publish under the `io.spine` group with the `spine-validation-`
prefix. The `MavenArtifact` declarations in
[`ValidationSdk.kt`][validation-sdk] inside `:gradle-plugin` reflect both
conventions:

<embed-code
  file="$root/gradle-plugin/src/main/kotlin/io/spine/tools/validation/gradle/ValidationSdk.kt"
  start="val runtime: MavenArtifact"
  end="^    \)">
</embed-code>
```kotlin
val runtime: MavenArtifact = Meta.dependency(
    Module("io.spine", "spine-$infix-runtime")
)
```

<embed-code
  file="$root/gradle-plugin/src/main/kotlin/io/spine/tools/validation/gradle/ValidationSdk.kt"
  start="val javaCodegenBundle: MavenArtifact"
  end="^    \)">
</embed-code>
```kotlin
val javaCodegenBundle: MavenArtifact = Meta.dependency(
    Module(toolsGroup, "$infix-java-bundle")
)
```

`modulesWithCustomPublishing` lists the two modules whose publication is set up
inside the module itself rather than by the root convention. Their stories are
worth a closer look.

## Why `:java-bundle` exists

The Spine Compiler loads each compiler plugin from a single classpath entry on
its *user classpath*. If `:java` was published as a normal Maven artifact, every
consumer would have to resolve its full transitive dependency graph onto the
Compiler user classpath, where Gradle's resolution rules no longer apply and
version mismatches are not easy to diagnose. `:java-bundle` solves this by
shipping `:java` and its non-shared dependencies as one shadow JAR.

The `:java-bundle` build applies the [`fat-jar`][fat-jar-convention]
convention, a [Shadow][shadow]-based wrapper that configures `tasks.shadowJar`
to exclude everything that the Spine Compiler's own classloader already
provides — Gradle internals, Kotlin stdlib, IntelliJ Platform annotations,
third-party plugin declarations — and publishes the resulting JAR as a
`MavenPublication` named `fatJar`:

<embed-code
  file="$root/buildSrc/src/main/kotlin/fat-jar.gradle.kts"
  start="^publishing \{"
  end="^}">
</embed-code>
```kotlin
publishing {
    publications {
        create("fatJar", MavenPublication::class) {
            artifact(tasks.shadowJar)
        }
    }
}
```

The `:java-bundle` build script
([`java-bundle/build.gradle.kts`][java-bundle-build]) further excludes groups of
dependencies that the Compiler backend already exposes — Protobuf, Guava, ASM,
Roaster, Compiler modules, JavaPoet, and the Spine `Base`, `Logging`, `Time`,
`Reflect`, and `CoreJvm` libraries. These exclusions are not optional: pulling
two copies of these libraries into the compiler classloader produces hard-to-
diagnose `LinkageError`s during code generation.

## Why `:gradle-plugin` is separate from `:java-bundle`

The Gradle plugin and the bundle play different roles, and conflating them would
force every consumer to put compiler-internal classes on Gradle's *build*
classpath:

- **`:gradle-plugin`** runs *during Gradle configuration*. It is loaded into
  Gradle's classloader when the consumer applies `id("io.spine.validation")`.
  Its job is to register the bundle on the Spine Compiler's user classpath, add
  the runtime as an `implementation` dependency, and apply the Protobuf and
  Spine Compiler Gradle plugins so the consumer does not have to. The relevant
  source is [`ValidationGradlePlugin.kt`][validation-gradle-plugin].
- **`:java-bundle`** runs *inside the Spine Compiler*, not inside Gradle. It is
  invoked through the user classpath the plugin set up.

Because the two layers run in different classloaders, they need different
dependency closures. `:gradle-plugin` depends only on Gradle and Spine Compiler
APIs needed for configuration; `:java-bundle` carries the renderers,
the model, and the Spine Compiler libraries needed to *execute* code generation.

`:gradle-plugin` declares its own publication through `gradlePlugin { … }` and
uses the `io.spine.artifact-meta` plugin to record the resolved coordinates of
the bundle and the runtime as metadata on the published plugin JAR. The
[`Meta`][gradle-plugin-meta] object inside the plugin reads that metadata at
apply time and turns it into the `MavenArtifact` instances seen above. As a
result, the version of the bundle and runtime that a consumer pulls in is
fixed by the version of `:gradle-plugin` they apply — there is no separate
coordination step.

## The build pipeline at a glance

```mermaid
flowchart LR
    ctx["<b><code>:context</code></b><br/>views, reactions, model"]
    java["<b><code>:java</code></b><br/>renderers, SPI"]
    bundle["<b><code>:java-bundle</code></b><br/>shadow JAR"]
    runtime["<b><code>spine-validation-runtime</code></b><br/>runtime library"]
    plugin["<b><code>:gradle-plugin</code></b><br/><code>io.spine.validation</code>"]
    maven["Maven repositories<br/>(GitHub, GCAR)"]
    portal["Gradle Plugin Portal<br/>(milestones and releases)"]
    consumer["Consumer project"]

    runtime -. dependency of .-> ctx
    ctx --> java
    java --> bundle
    bundle --> maven
    plugin --> maven
    plugin --> portal
    plugin -. records coords of .-> bundle
    plugin -. records coords of .-> runtime
    maven --> consumer
    portal --> consumer
```

For consumers, the important release contract is this: they apply the plugin
from Spine's Maven repositories or, for a milestone or a release, from the Gradle
Plugin Portal. That plugin version selects the recorded bundle and runtime
coordinates, which are resolved from Spine's repositories.

## Publication destinations

The publication targets are configured in the `spinePublishing { destinations }`
block above. The library artifacts and the Gradle plugin go to:

- The repository's [GitHub Packages registry][github-packages-validation]
  (`gitHub("validation-compiler")` resolves to `maven.pkg.github.com/SpineEventEngine/validation-compiler`).
- Spine's Google Cloud Artifact Registry (`cloudArtifactRegistry`).

`java-gradle-plugin` publishes the Gradle plugin together with its plugin
marker artifact, `io.spine.validation:io.spine.validation.gradle.plugin`.
Gradle looks up this marker when a consumer writes `id("io.spine.validation")`
in their `plugins { … }` block.

The [build script][gradle-plugin-build] of `:gradle-plugin` also applies
`com.gradle.plugin-publish`, so `publish` uploads the plugin to the
[Gradle Plugin Portal][plugin-portal] as well. The Portal does not accept
snapshots, so the upload is skipped for a `SNAPSHOT` version and happens only for
milestones and releases. The Spine dependencies of the plugin, such as
`validation-java-settings` and the Spine Compiler artifacts, are published only to
Spine's repositories, so consumers add these repositories to `pluginManagement` for
any version, as shown in
“[Adding Validation to your build](../user/01-getting-started/adding-to-build.md)”.

Publication is automated by the [`publish.yml`][publish-workflow] GitHub Actions
workflow, which runs on every push to `master` after PR checks have already
verified the build:

<embed-code
  file="$root/.github/workflows/publish.yml"
  start="^on:"
  end="name: Publish to Maven repositories">
</embed-code>
```yaml
on:
  push:
    branches: [master]

jobs:
  publish:
    name: Publish to Maven repositories
```

The workflow is a thin caller. The job itself — checkout, credentials, the Gradle
publication, and the attestation — is the reusable `publishing.yml` workflow
hosted by the `config` repository, which `publish.yml` references at the commit
of `config` this repository pins. The job runs `./gradlew publish` with `-x test`,
relying on the per-PR build to keep publication fast. Every merge to `master`
emits a new version of the artifacts for downstream consumers to refresh against.

## Downstream consumers

Two kinds of downstream consumer pick up Validation artifacts:

- **Application projects** apply `id("io.spine.validation")` in their
  `plugins { … }` block. They never reference `:java-bundle` or `spine-validation-runtime`
  directly — the Gradle plugin adds both. The bundle has the version of the plugin,
  while the version of the runtime is the one pinned when the plugin was built.
  The consumer-side flow is documented in
  “[Adding Validation to your build](../user/01-getting-started/adding-to-build.md)”.

- **Tooling projects** that bundle the Validation Compiler into their own
  Spine Compiler distribution. The most prominent example is the
  [CoreJvm Compiler][core-jvm-compiler]: it depends on `:java-bundle` and
  `spine-validation-runtime` directly so the validation pipeline runs as part of the
  CoreJvm code-generation flow without the consumer needing to apply
  `io.spine.validation` separately. The `Validation.javaBundle(version)` and
  `Validation.runtime` references in
  [`gradle-plugin/build.gradle.kts`][gradle-plugin-build] declare the
  coordinates that downstream tooling can resolve.

Keep the coordinates of the bundle and the runtime stable: renaming either forces
a coordinated release across every downstream tool that resolves it by name.
The runtime was renamed when it moved to its own repository. Up to `2.0.0-M1`, it was
published as `spine-validation-jvm-runtime`. Libraries built with those versions still
bring the old artifact, so this build replaces it with the current one. See
`substituteJvmRuntime()` under `buildSrc/`.

## What's next

- “[Key modules](key-modules.md)” — one-line descriptions of every module shown
  on this page, plus the test modules.
- “[Architecture](architecture.md)” — the compile-time/runtime split that
  motivates the `:java`/`:java-bundle`/`spine-validation-runtime` separation.
- “[Testing strategy](testing-strategy.md)” — what each `:tests:*` module
  exists to verify, and how they are wired into the build.

[validation-runtime]: https://github.com/SpineEventEngine/validation-runtime
[settings]: https://github.com/SpineEventEngine/validation-compiler/blob/master/settings.gradle.kts
[root-build]: https://github.com/SpineEventEngine/validation-compiler/blob/master/build.gradle.kts
[version-gradle]: https://github.com/SpineEventEngine/validation-compiler/blob/master/version.gradle.kts
[module-convention]: https://github.com/SpineEventEngine/validation-compiler/blob/master/buildSrc/src/main/kotlin/module.gradle.kts
[fat-jar-convention]: https://github.com/SpineEventEngine/validation-compiler/blob/master/buildSrc/src/main/kotlin/fat-jar.gradle.kts
[java-bundle-build]: https://github.com/SpineEventEngine/validation-compiler/blob/master/java-bundle/build.gradle.kts
[gradle-plugin-build]: https://github.com/SpineEventEngine/validation-compiler/blob/master/gradle-plugin/build.gradle.kts
[validation-sdk]: https://github.com/SpineEventEngine/validation-compiler/blob/master/gradle-plugin/src/main/kotlin/io/spine/tools/validation/gradle/ValidationSdk.kt
[validation-gradle-plugin]: https://github.com/SpineEventEngine/validation-compiler/blob/master/gradle-plugin/src/main/kotlin/io/spine/tools/validation/gradle/ValidationGradlePlugin.kt
[gradle-plugin-meta]: https://github.com/SpineEventEngine/validation-compiler/blob/master/gradle-plugin/src/main/kotlin/io/spine/tools/validation/gradle/Meta.kt
[publish-workflow]: https://github.com/SpineEventEngine/validation-compiler/blob/master/.github/workflows/publish.yml
[shadow]: https://gradleup.com/shadow/
[github-packages-validation]: https://github.com/SpineEventEngine/validation-compiler/packages
[plugin-portal]: https://plugins.gradle.org/
[core-jvm-compiler]: https://github.com/SpineEventEngine/core-jvm-compiler
[running-builds]: https://github.com/SpineEventEngine/agents/blob/master/guidelines/running-builds.md
