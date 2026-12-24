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

package io.spine.tools.validation.gradle

import com.google.protobuf.gradle.ProtobufPlugin
import io.spine.tools.compiler.gradle.api.addUserClasspathDependency
import io.spine.tools.compiler.gradle.api.compilerSettings
import io.spine.tools.compiler.gradle.api.compilerWorkingDir
import io.spine.tools.compiler.gradle.plugin.Extension
import io.spine.tools.compiler.gradle.plugin.LaunchSpineCompiler
import io.spine.tools.compiler.params.Directories.SETTINGS_SUBDIR
import io.spine.tools.gradle.DslSpec
import io.spine.tools.gradle.lib.LibraryPlugin
import io.spine.tools.gradle.lib.spineExtension
import io.spine.tools.gradle.task.SpineTaskGroup
import io.spine.tools.meta.MavenArtifact
import org.gradle.api.Project
import org.gradle.api.artifacts.Dependency
import org.gradle.api.plugins.BasePlugin.CLEAN_TASK_NAME
import org.gradle.api.tasks.TaskProvider
import org.gradle.kotlin.dsl.apply
import io.spine.tools.compiler.gradle.plugin.Plugin as CompilerGradlePlugin

/**
 * Gradle plugin that configures the Spine Compiler to run the Validation Compiler.
 */
public class ValidationGradlePlugin : LibraryPlugin<ValidationExtension>(
    DslSpec(ValidationExtension.NAME, ValidationExtension::class)
) {
    override fun apply(project: Project) {
        super.apply(project)
        // Add the Protobuf Gradle Plugin so that the user doesn't need to add it manually.
        // The version of the plugin is defined by our dependency but can be forced
        // to a newer one in the user's project.
        project.apply<ProtobufPlugin>()

        // Apply the Compiler Gradle Plugin so that we can manipulate the compiler settings.
        // We do not want the user to add it manually either.
        project.apply<CompilerGradlePlugin>()
        project.configureValidation()
    }
}

private fun Project.configureValidation() {
    val javaBundle = ValidationSdk.javaCodegenBundle
    addUserClasspathDependency(javaBundle)
    afterEvaluate {
        // Add the Validation Java Compiler only if `spine/validation/enabled` is true.
        if (validationExtension.enabled.get()) {
            (compilerSettings as Extension).run {
                // Put the Validation Java Compiler first in the list of the plugins.
                // Other plugins may rely on the validation code.
                val ordered = listOf(ValidationSdk.javaCompilerPlugin) + plugins.get()
                plugins.set(ordered)
            }
            // Write the settings in a dedicated task rather than in an action of
            // `LaunchSpineCompiler`. Gradle fingerprints the inputs of a task before
            // running any of its actions, so a file written by such an action is
            // missing from the fingerprint, and `LaunchSpineCompiler` is out of date
            // on the next build.
            // The dependency is explicit because the settings directory input of
            // `LaunchSpineCompiler` does not carry the tasks that write to it.
            val writeSettings = registerWriteSettingsTask()
            tasks.withType(LaunchSpineCompiler::class.java).configureEach { task ->
                task.dependsOn(writeSettings)
            }
        }
    }
    // We add the dependency on runtime anyway for the following reasons:
    //  1. We do not want users to change their Gradle build files when they turn on or off
    //     code generation for the validation code.
    //
    //  2. We have run-time validation rules that are going to be used in parallel with
    //     the generated code. This includes current and new implementation for validation
    //     rules for the already existing generated Protobuf code.
    //
    addDependency("implementation", ValidationSdk.runtime)
    replaceFormerRuntime()
}

/**
 * Tells Gradle that the current module of the Validation runtime replaces the former one.
 *
 * Adding the dependency on the [current module][ValidationSdk.runtime] is not enough.
 * A library published before the runtime was renamed still brings
 * the [former module][ValidationSdk.formerRuntimeModule] transitively.
 * Gradle identifies a module by its group and name, so it sees two unrelated modules rather
 * than two versions of the same one. There is no version conflict to resolve, and Gradle
 * keeps both.
 *
 * The two modules contain the same classes. The JVM loads the class that comes first on
 * the classpath, so the project could silently run the code of the former runtime.
 * When the versions differ, this may lead to errors such as [NoSuchMethodError].
 *
 * The declaration makes Gradle keep only the current module. It has an effect only if both
 * modules are in the dependency graph. It applies only to this project, and does not get
 * into the published POM. So, the projects that do not apply the plugin have to declare
 * the replacement themselves.
 *
 * This function can be removed when the libraries depending on the former module are
 * no longer supported.
 */
private fun Project.replaceFormerRuntime() {
    val runtime = ValidationSdk.runtime
    dependencies.modules { modules ->
        modules.module(ValidationSdk.formerRuntimeModule) { former ->
            former.replacedBy(
                "${runtime.group}:${runtime.name}",
                "The Validation runtime was renamed."
            )
        }
    }
}

/**
 * Registers the [WriteValidationSettings] task, which writes the settings file
 * for the `io.spine.tools.validation.java.JavaValidationRenderer` consumer
 * into the settings directory of the Spine Compiler.
 */
private fun Project.registerWriteSettingsTask(): TaskProvider<WriteValidationSettings> =
    tasks.register(WriteValidationSettings.NAME, WriteValidationSettings::class.java) { task ->
        task.group = SpineTaskGroup.name
        task.description = "Writes the settings of the Validation Compiler" +
                " for the Spine Compiler"
        task.suppressUnsignedFieldsWarnings.set(
            validationExtension.java.suppressWarnings.unsignedFields
        )
        // Obtain the directory lazily so that it reflects the final build directory.
        task.settingsDirectory.fileProvider(provider {
            compilerWorkingDir.dir(SETTINGS_SUBDIR).asFile
        })
        // `clean` deletes the build directory, which holds the settings file,
        // so the file must be written after `clean`.
        task.mustRunAfter(CLEAN_TASK_NAME)
    }

/**
 * The extension added by [ValidationGradlePlugin].
 */
private val Project.validationExtension: ValidationExtension
    get() = spineExtension<ValidationExtension>()

private fun Project.addDependency(configuration: String, artifact: MavenArtifact) {
    val dependency = findDependency(artifact) ?: artifact.coordinates
    dependencies.add(configuration, dependency)
}

private fun Project.findDependency(artifact: MavenArtifact): Dependency? {
    val dependencies = configurations.flatMap { c -> c.dependencies }
    val found = dependencies.firstOrNull { d ->
        artifact.group == d.group // `d.group` could be `null`.
                && artifact.name == d.name
    }
    return found
}
