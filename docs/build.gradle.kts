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

import io.spine.dependency.lib.Kotlin
import io.spine.dependency.local.CoreJvmCompiler
import io.spine.gradle.RunGradle
import io.spine.gradle.docs.UpdatePluginVersion
import io.spine.gradle.report.license.LicenseReporter
import org.gradle.api.publish.maven.tasks.PublishToMavenLocal

LicenseReporter.generateReportIn(project)

val updateValidationPluginVersion =
        tasks.register<UpdatePluginVersion>("updateValidationPluginVersion") {
    directory.set(file("$projectDir/_examples/"))
    val validationVersion = rootProject.extra["validationVersion"] as String
    version.set(validationVersion)
    pluginId.set("io.spine.validation")
    kotlinVersion.set(Kotlin.version)
}

val updateCoreJvmPluginVersion = tasks.register<UpdatePluginVersion>("updateCoreJvmPluginVersion") {
    directory.set(file("$projectDir/_examples/"))
    version.set(CoreJvmCompiler.version)
    pluginId.set("io.spine.core-jvm")
    kotlinVersion.set(Kotlin.version)
}

val updatePluginVersions = tasks.register("updatePluginVersions") {
    dependsOn(updateValidationPluginVersion, updateCoreJvmPluginVersion)
}

/**
 * Installs the Node.js dependencies required for building the site.
 */
val installDependencies = tasks.register<Exec>("installDependencies") {
    commandLine("$projectDir/_script/install-dependencies")
}

// Builds and runs the site locally.
tasks.register<Exec>("runSite") {
    dependsOn(installDependencies)
    commandLine("$projectDir/_script/hugo-serve")
}

// Builds the site without starting the server.
tasks.register<Exec>("buildSite") {
    dependsOn(installDependencies)
    commandLine("$projectDir/_script/hugo-build")
}

// Embeds the code samples into pages of the site.
tasks.register<Exec>("embedCode") {
    dependsOn(updatePluginVersions)
    commandLine("$projectDir/_script/embed-code")
}

// Verifies that the source code samples embedded into the pages are up-to-date.
tasks.register<Exec>("checkSamples") {
    dependsOn(updatePluginVersions)
    commandLine("$projectDir/_script/check-samples")
}

val publishAllToMavenLocal = tasks.register("publishAllToMavenLocal") {
    dependsOn(
        rootProject.allprojects.flatMap { p ->
            p.tasks.withType(PublishToMavenLocal::class.java).toList()
        }
    )
}

// The root directory for the example projects.
val examplesDir = "$projectDir/_examples"

// The conventional name for the tasks that build "everything" for the documentation.
// E.g., the example projects these tasks do `clean build`.
val buildAll = "buildAll"

val buildExamples = tasks.register<RunGradle>("buildExamples") {
    directory = examplesDir
    task(buildAll)
    dependsOn(publishAllToMavenLocal)
    dependsOn(updatePluginVersions)
}

tasks.register(buildAll) {
    dependsOn(publishAllToMavenLocal)
    dependsOn(buildExamples)
}
