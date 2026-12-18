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

import io.spine.dependency.boms.BomsPlugin
import io.spine.dependency.local.TestLib
import io.spine.dependency.local.Time
import io.spine.gradle.report.license.LicenseReporter

plugins {
    kotlin("jvm")
    id("module-testing")
}

apply<BomsPlugin>()
LicenseReporter.generateReportIn(project)

spine {
    compiler {
        plugins(
            // Suppress warnings in the generated code.
            "io.spine.tools.compiler.jvm.annotation.SuppressWarningsAnnotation\$Plugin",
            "io.spine.validation.java.JavaValidationPlugin",
        )
    }
}

dependencies {
    spineCompiler(project(":java"))
    @Suppress("AvoidDuplicateDependencies") // The subproject is used in different configurations.
    run {
        val testsExtensions = project(":tests:extensions")
        spineCompiler(testsExtensions)
        implementation(testsExtensions)
    }
    implementation(project(":tests:consumer-dependency"))
    implementation(Time.lib)
    testImplementation(TestLib.lib)
}

spineCompilerRemoteDebug(enabled = false)
