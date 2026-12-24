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

import io.spine.dependency.lib.AutoServiceKsp
import io.spine.dependency.local.CoreJvmCompiler
import io.spine.dependency.local.Validation
import io.spine.gradle.report.license.LicenseReporter

plugins {
    kotlin("jvm")
    id("com.google.devtools.ksp")
}
LicenseReporter.generateReportIn(project)

dependencies {
    implementation(project(":java"))
    implementation(Validation.runtime)
    ksp(AutoServiceKsp.processor)
}

configurations.all {
    resolutionStrategy.force(
        with(CoreJvmCompiler) {
            gradlePlugin(version)
        }
    )
}

// Set explicit dependency for the `kspKotlin` task to avoid the Gradle warning
// on missing explicit dependency.
project.afterEvaluate {
    val launchSpineCompiler = tasks.getByName("launchSpineCompiler")
    val kspKotlin = tasks.getByName("kspKotlin") {
        dependsOn(launchSpineCompiler)
    }
    tasks.getByName("compileKotlin") {
        dependsOn(kspKotlin)
    }
}
