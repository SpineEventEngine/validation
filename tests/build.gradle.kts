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

@file:Suppress("RemoveRedundantQualifierName")

import io.spine.dependency.lib.Jackson
import io.spine.dependency.lib.Protobuf
import io.spine.dependency.local.Base
import io.spine.dependency.local.Compiler
import io.spine.dependency.local.CoreJvmCompiler
import io.spine.dependency.local.ToolBase
import io.spine.dependency.local.Validation.javaBundleModule
import io.spine.dependency.local.Validation.runtimeModule
import io.spine.dependency.local.Validation.gradlePluginModule
import io.spine.dependency.local.Logging
import io.spine.gradle.report.license.LicenseReporter

buildscript {
    forceCodegenPlugins()
    configurations.all {
        resolutionStrategy {
            force(
                io.spine.dependency.lib.JetBrainsAnnotations.lib,
            )
        }
    }
}

plugins {
    java
    kotlin("jvm")
}
LicenseReporter.generateReportIn(project)

allprojects {
    // No need to generate documentation for these test environments.
    disableDocumentationTasks()

    configurations {
        all {
            resolutionStrategy {
                Jackson.forceArtifacts(project, this@all, this@resolutionStrategy)
                Jackson.DataFormat.forceArtifacts(project, this@all, this@resolutionStrategy)
                Jackson.DataType.forceArtifacts(project, this@all, this@resolutionStrategy)

                force(
                    Jackson.annotations,
                    Jackson.bom,
                    Protobuf.javaLib,
                    ToolBase.jvmTools,
                    ToolBase.gradlePluginApi,
                    ToolBase.psiJava,

                    Logging.lib,

                    // Older published artifacts, such as Time, request a snapshot of
                    // Base, which Gradle ranks above a milestone or a release candidate
                    // of the same release.
                    Base.lib,
                    Base.annotations,
                )
            }
        }
    }
}

/**
 * The list of `java-tests` subprojects to which we apply McJava Gradle Plugin.
 *
 * Subprojects of `java-tests` which are not listed here will get Compiler Gradle Plugin applied.
 */
val applyCoreJvmCompiler = setOf(
    "extensions",
    "consumer-dependency",
    "runtime",
    "validating"
)

subprojects {
    applyPlugins()

    dependencies {
        implementation(Base.lib)
        implementation(project(":jvm-runtime"))
    }

    configureTaskDependencies()
}

fun Project.applyPlugins() {
    apply(plugin = "java")
    apply(plugin = "com.google.protobuf")
    if (project.name in applyCoreJvmCompiler) {
        apply(plugin = CoreJvmCompiler.pluginId)
    } else {
        apply(plugin = Compiler.pluginId)
    }

    val forcedCompiler = listOf(
        Compiler.fatCli,
        Compiler.protocPlugin
    )

    configurations.all {
        resolutionStrategy {
            dependencySubstitution {
                // Use the current version of Java validation code generation instead of
                // the version used in `mc-java`.
                substitute(module(javaBundleModule)).using(project(":java"))

                // Use the current version of Java runtime in the generated code of tests.
                substitute(module(runtimeModule)).using(project(":jvm-runtime"))

                // Use the Validation Gradle plugin from this project instead of
                // the version used in CoreJvm Compiler.
                substitute(module(gradlePluginModule)).using(project(":gradle-plugin"))
            }
            forcedCompiler.forEach { force(it) }
        }
    }
}

// Temporarily disable this task for this parent Gradle project.
// The tasks in its children still should execute fine.
// See more [here](https://github.com/jk1/Gradle-License-Report/issues/337).
val generateLicenseReport = tasks.getByName("generateLicenseReport")
generateLicenseReport.enabled = false
