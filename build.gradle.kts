/*
 * Copyright 2026 CodeMatters, Lda.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
 * except in compliance with the License. You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under
 * the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language governing permissions
 * and limitations under the License.
 */

@file:Suppress("RemoveRedundantQualifierName") // To prevent IDEA replacing FQN imports.

import io.spine.dependency.lib.KotlinPoet
import io.spine.dependency.local.Logging
import io.spine.dependency.local.Spine
import io.spine.gradle.publish.PublishingRepos
import io.spine.gradle.publish.spinePublishing
import io.spine.gradle.repo.standardToSpineSdk
import io.spine.gradle.report.coverage.KoverConfig
import io.spine.gradle.report.license.LicenseReporter
import io.spine.gradle.report.pom.PomGenerator
import io.spine.gradle.testing.enableSpineCompilerCoverage
import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension

buildscript {
    standardSpineSdkRepositories()
    configurations.all {
        resolutionStrategy {
            force(
                // Make sure we have the right Protobuf Runtime.
                io.spine.dependency.lib.Protobuf.javaLib,
                // Floor artifacts request the pre-refresh versions of these.
                io.spine.dependency.kotlinx.Coroutines.bom,
                io.spine.dependency.kotlinx.AtomicFu.lib,
                io.spine.dependency.lib.Caffeine.lib,
                io.spine.dependency.lib.JetBrainsAnnotations.lib,
                io.spine.dependency.local.Logging.grpcContext,
                // The dogfooding ToolBase plugins request an older snapshot of Base,
                // which Gradle ranks above a milestone or a release candidate of the
                // same release. Without the force, it would replace the Base that the
                // other plugins on this classpath need.
                io.spine.dependency.local.Base.lib,
                io.spine.dependency.local.Base.annotations,
            )
        }
    }
    dependencies {
        // Use newer KSP in the classpath to avoid the "too old" warnings.
        classpath(io.spine.dependency.build.Ksp.run { artifact(gradlePlugin) })

        // Make sure we have the right Protobuf Runtime by adding it explicitly.
        classpath(io.spine.dependency.lib.Protobuf.javaLib)

        // For `io.spine.generated-sources` plugin.
        classpath(io.spine.dependency.local.ToolBase.protobufSetupPlugins)

        classpath(io.spine.dependency.kotlinx.DateTime.lib)

        // For `io.spine.artifact-meta` plugin.
        classpath(io.spine.dependency.local.ToolBase.jvmToolPluginDogfooding)
    }
}

plugins {
    base
    idea
    `gradle-doctor`
    id("project-report")
}

spinePublishing {
    artifactPrefix = "spine-validation-"
    toolArtifactPrefix = "validation-"
    modules = setOf(
        "context",
        "java",
        "java-settings",
        "java-bundle",
        "jvm-runtime",
    )
    modulesWithCustomPublishing = setOf(
        "java-bundle",
        "gradle-plugin",
    )
    destinations = with(PublishingRepos) {
        setOf(
            gitHub("validation"),
            cloudArtifactRegistry
        )
    }
}

allprojects {
    apply(from = "$rootDir/version.gradle.kts")
    repositories.standardToSpineSdk()
    group = Spine.toolsGroup
    version = extra["validationVersion"]!!
}

KoverConfig.applyTo(rootProject)

// Exclude the Protobuf test fixtures of `:context-tests` from the aggregated
// coverage report. That module applies Kover so its in-process compilation tests
// credit `:context` production classes, but its fixtures generate into the
// `io.spine.tools.validation.given` package. `KoverConfig` only excludes
// generated classes discovered under `main` source sets, not `testFixtures`, so
// these generated fixtures are filtered out here to keep them out of the figures
// Codecov ingests.
extensions.configure<KoverProjectExtension> {
    reports {
        filters {
            excludes {
                classes("io.spine.tools.validation.given.**")
            }
        }
    }
}

// Attach the JaCoCo agent to the forked Spine Compiler JVMs so that the
// out-of-process execution of code-generation plugins (the `java` and `context`
// modules' renderers and generators) is credited to the root coverage report.
// A no-op for modules that run no `launch*SpineCompiler` task.
subprojects {
    enableSpineCompilerCoverage()
}

LicenseReporter.mergeAllReports(project)
PomGenerator.applyTo(project)
