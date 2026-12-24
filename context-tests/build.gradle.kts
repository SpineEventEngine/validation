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

import io.spine.dependency.artifact
import io.spine.dependency.lib.Protobuf
import io.spine.dependency.local.Compiler
import io.spine.dependency.local.Logging
import io.spine.dependency.local.Validation
import io.spine.dependency.test.JUnit.Jupiter
import io.spine.gradle.report.license.LicenseReporter

plugins {
    kotlin("jvm")
    id("module-testing")
    protobuf
    `java-test-fixtures`
    prototap
    // Apply Kover so that the in-process compilation tests of this module credit
    // coverage to the `:context` (and other) production classes they exercise.
    // `KoverConfig` at the root folds this module into the aggregated report.
    id("org.jetbrains.kotlinx.kover")
}
LicenseReporter.generateReportIn(project)

configurations.all { substituteJvmRuntime() }

dependencies {
    val contextProject = project(":context")
    implementation(contextProject)
    implementation(Validation.runtime)

    testImplementation(Logging.testLib)?.because("We need `tapConsole`.")
    testImplementation(Compiler.testlib)
    // The Java-side renderer (`JavaValidationPlugin`) and its settings
    // (`JavaValidationRendererSettings`) are needed by `UnsignedFieldWarningSpec`
    // to drive the warning emitted by
    // `JavaValidationRenderer` -> `BoundedFieldGenerator` end-to-end.
    testImplementation(project(":java"))
    testImplementation(project(":java-settings"))

    testFixturesImplementation(Compiler.api)
    testFixturesImplementation(Compiler.testlib)
    testFixturesImplementation(Jupiter.artifact { params })
    testFixturesImplementation(contextProject)
}

protobuf {
    protoc { artifact = Protobuf.compiler }
}
