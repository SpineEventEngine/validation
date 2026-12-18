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

import io.spine.dependency.lib.AutoService
import io.spine.dependency.local.Base
import io.spine.dependency.local.Compiler
import io.spine.dependency.local.Logging
import io.spine.dependency.local.Time
import io.spine.dependency.local.Validation
import io.spine.dependency.test.JUnit
import io.spine.dependency.test.Kotest
import io.spine.dependency.test.Truth
import io.spine.gradle.report.license.LicenseReporter

plugins {
    `java-test-fixtures`
    kotlin("jvm")
    id("module-testing")
    id("io.spine.validation")
}
LicenseReporter.generateReportIn(project)

spine {
    validation.java.suppressWarnings.unsignedFields.set(true)
}

dependencies {
    testFixturesAnnotationProcessor(AutoService.processor)
    testFixturesCompileOnly(AutoService.annotations)

    val testFixtureDependencies = listOf(
        Base.lib,
        Time.lib,
        Logging.lib,
        Validation.runtime,
        Kotest.assertions
    ) + JUnit.artifacts.values + Truth.libs

    testFixtureDependencies.forEach {
        testFixturesImplementation(it)
    }

    testImplementation(Time.lib)
    testImplementation(Compiler.api)
}

// testSpineCompilerRemoteDebug(enabled = false)

/**
 * Sets a dependency for the KSP task to avoid the Gradle warning on a missing dependency.
 *
 * Note that this block uses [Task.mustRunAfter] because it does not require the task
 * existence to declare a dependency.
 */
afterEvaluate {
    tasks.named("kspTestFixturesKotlin") {
        mustRunAfter("launchTestFixturesSpineCompiler")
    }
}

tasks.getByName<Jar>("testFixturesJar") {
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
}
