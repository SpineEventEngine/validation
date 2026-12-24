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

import io.spine.tools.meta.MavenArtifact
import io.spine.tools.meta.Module
import io.spine.tools.validation.gradle.ValidationSdk.javaCodegenBundle

/**
 * Artifacts of the Spine Validation SDK.
 */
@Suppress("ConstPropertyName")
internal object ValidationSdk {

    private const val toolsGroup = "io.spine.tools"
    private const val infix = "validation"

    /**
     * The Maven artifact containing the `io.spine:spine-validation-runtime` module.
     *
     * The library is developed in its own repository, so its version may differ from
     * the version of the Validation Gradle plugin.
     *
     * @see javaCodegenBundle
     */
    val runtime: MavenArtifact = Meta.dependency(
        Module("io.spine", "spine-$infix-runtime")
    )

    /**
     * The former Maven module of the [runtime] library, in the `group:name` form.
     *
     * The libraries published before the runtime was renamed depend on this module.
     */
    const val formerRuntimeModule: String = "io.spine:spine-$infix-jvm-runtime"

    /**
     * The Maven artifact containing the `io.spine.tools:validation-java-bundle` module.
     */
    val javaCodegenBundle: MavenArtifact = Meta.dependency(
        Module(toolsGroup, "$infix-java-bundle")
    )

    /**
     * The fully qualified name of the Validation Java Compiler plugin.
     */
    const val javaCompilerPlugin: String =
        "io.spine.tools.validation.java.JavaValidationPlugin"
}
