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
import io.spine.tools.validation.settings.JavaValidationRendererSettings
import io.spine.tools.validation.settings.javaValidationRendererSettings
import io.spine.tools.validation.settings.suppressWarnings
import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Exercises the user-facing surface of [ValidationExtension] — specifically
 * the nested `java { suppressWarnings { unsignedFields } }` DSL added so users
 * can silence per-kind warnings from the Java target of the Validation Compiler.
 *
 * These tests cover the DSL alone (instantiation via `ObjectFactory`,
 * defaults, both property-setter and block-syntax forms). The downstream
 * write to the Spine Compiler settings directory is exercised via a focused
 * round-trip through the typed [JavaValidationRendererSettings] proto that
 * the Gradle plugin builds from these property values.
 */
@DisplayName("`ValidationExtension` should")
internal class ValidationExtensionSpec {

    private lateinit var project: Project
    private lateinit var extension: ValidationExtension

    @BeforeEach
    fun setUp() {
        project = ProjectBuilder.builder().build()
        extension = project.objects.newInstance(ValidationExtension::class.java)
    }

    @Test
    fun `default 'enabled' to true`() {
        extension.enabled.get() shouldBe true
    }

    @Test
    fun `expose a 'java' sub-extension with a 'suppressWarnings' block defaulting to off`() {
        extension.java.suppressWarnings.unsignedFields.get() shouldBe false
    }

    @Test
    fun `allow suppressing 'unsignedFields' via direct property access`() {
        extension.java.suppressWarnings.unsignedFields.set(true)

        extension.java.suppressWarnings.unsignedFields.get() shouldBe true
    }

    @Test
    fun `allow suppressing 'unsignedFields' via the nested DSL block`() {
        extension.java(Action { java ->
            java.suppressWarnings(Action { warnings ->
                warnings.unsignedFields.set(true)
            })
        })

        extension.java.suppressWarnings.unsignedFields.get() shouldBe true
    }

    @Test
    fun `build a 'JavaValidationRendererSettings' reflecting the DSL value when suppressed`() {
        extension.java { java ->
            java.suppressWarnings { warnings ->
                warnings.unsignedFields.set(true)
            }
        }

        val message = buildSettings(extension)

        message.suppressWarnings.unsignedFields shouldBe true
    }

    @Test
    fun `build a 'JavaValidationRendererSettings' proto reflecting the DSL value by default`() {
        val message = buildSettings(extension)

        message.suppressWarnings.unsignedFields shouldBe false
    }

    /**
     * Builds the [JavaValidationRendererSettings] proto from the DSL values in
     * the same shape that the Validation Gradle plugin produces at task time.
     */
    private fun buildSettings(extension: ValidationExtension): JavaValidationRendererSettings =
        javaValidationRendererSettings {
            suppressWarnings = suppressWarnings {
                unsignedFields = extension.java.suppressWarnings.unsignedFields.get()
            }
        }
}
