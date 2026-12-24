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
import io.spine.dependency.lib.AutoServiceKsp
import io.spine.dependency.local.Compiler
import io.spine.dependency.local.Validation

buildscript {
    standardSpineSdkRepositories()
    configurations {
        all {
            resolutionStrategy {
                force(
                    io.spine.dependency.local.Logging.grpcContext,
                    io.spine.dependency.lib.JetBrainsAnnotations.lib,
                )
            }
        }
    }
    dependencies {
        classpath(io.spine.dependency.local.CoreJvmCompiler.gradlePlugin)
    }
}

plugins {
    module
    id("com.google.devtools.ksp")
}

apply(plugin = "io.spine.core-jvm")
removeJvmRuntimeDependency()

dependencies {
    api(Compiler.jvm)
    api(project(":context"))
    api(project(":java-settings"))
    api(Validation.runtime)
    ksp(AutoServiceKsp.processor)
    compileOnly(AutoService.annotations)
}

afterEvaluate {
    val kspKotlin = tasks.getByName("kspKotlin")
    val launchSpineCompiler = tasks.getByName("launchSpineCompiler")
    kspKotlin.dependsOn(launchSpineCompiler)
}
