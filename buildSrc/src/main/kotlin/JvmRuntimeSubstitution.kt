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

import io.spine.dependency.local.Validation
import org.gradle.api.Project
import org.gradle.api.artifacts.Configuration

/**
 * Replaces the former module of the Validation runtime with [Validation.runtime].
 *
 * The libraries published before the runtime was renamed still bring
 * [Validation.jvmRuntimeModule] transitively. For Gradle, it is unrelated to the current
 * module. Without this substitution, the same classes would come from both.
 *
 * The rule applies only to the configuration being resolved. It is not inherited by
 * the projects that depend on this one. So, call this function in every project
 * with code, either directly or via a convention plugin.
 *
 * Delete this function when no dependency of this build brings the former module.
 */
fun Configuration.substituteJvmRuntime() {
    resolutionStrategy.dependencySubstitution {
        substitute(module(Validation.jvmRuntimeModule))
            .using(module(Validation.runtime))
            .because("The Validation runtime is now published as `${Validation.runtimeModule}`.")
    }
}

/**
 * Removes the dependency on the former module of the Validation runtime, which
 * the CoreJvm Compiler Gradle plugin adds to the `implementation` configuration.
 *
 * The plugin comes with a version of Validation published before the runtime was renamed.
 * [substituteJvmRuntime] is not enough: it affects the resolution of dependencies, while
 * the POM of a published module and the dependency report of this build list them
 * as they are declared.
 *
 * The plugin adds the dependency in its `afterEvaluate` block, and Gradle runs such blocks
 * in the order of their registration. So, call this function after applying the plugin.
 *
 * Delete this function when the CoreJvm Compiler adds the current module.
 */
fun Project.removeJvmRuntimeDependency() {
    afterEvaluate {
        configurations.getByName("implementation").dependencies.removeIf {
            "${it.group}:${it.name}" == Validation.jvmRuntimeModule
        }
    }
}
