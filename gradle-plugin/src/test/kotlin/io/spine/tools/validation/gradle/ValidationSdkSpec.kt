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

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Verifies the Maven coordinates and the compiler-plugin class name exposed by
 * [ValidationSdk], which the Validation Gradle plugin uses to wire user projects.
 */
@DisplayName("`ValidationSdk` should")
internal class ValidationSdkSpec {

    @Test
    fun `expose the runtime artifact`() {
        ValidationSdk.runtime.group shouldBe "io.spine"
        ValidationSdk.runtime.name shouldBe "spine-validation-runtime"
    }

    @Test
    fun `expose the runtime artifact of the pinned version`() {
        val expected = requireNotNull(System.getProperty("validation.runtime.version")) {
            "The build script must pass the version of the runtime to this test."
        }
        ValidationSdk.runtime.version shouldBe expected
    }

    @Test
    fun `expose the Java codegen bundle artifact`() {
        ValidationSdk.javaCodegenBundle.group shouldBe "io.spine.tools"
        ValidationSdk.javaCodegenBundle.name shouldBe "validation-java-bundle"
    }

    @Test
    fun `expose the fully qualified name of the Java compiler plugin`() {
        ValidationSdk.javaCompilerPlugin shouldBe
                "io.spine.tools.validation.java.JavaValidationPlugin"
    }
}
