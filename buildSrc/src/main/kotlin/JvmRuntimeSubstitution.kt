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
 * The libraries published before the runtime was renamed, such as Time, still bring
 * [Validation.jvmRuntimeModule] transitively. For Gradle, it is unrelated to the current
 * module. Without this substitution, the same classes would come from both.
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
 * [substituteJvmRuntime] is not enough for a published module: it affects the resolution
 * of dependencies, while the POM lists them as they are declared.
 *
 * The plugin adds the dependency in its `afterEvaluate` block. So, call this function
 * after applying the plugin.
 */
fun Project.removeJvmRuntimeDependency() {
    afterEvaluate {
        configurations.getByName("implementation").dependencies.removeIf {
            "${it.group}:${it.name}" == Validation.jvmRuntimeModule
        }
    }
}
