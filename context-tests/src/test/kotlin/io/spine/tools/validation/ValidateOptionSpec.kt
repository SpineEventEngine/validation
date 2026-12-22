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

package io.spine.tools.validation

import io.kotest.matchers.string.shouldContain
import io.spine.tools.compiler.ast.name
import io.spine.tools.compiler.ast.qualifiedName
import io.spine.tools.validation.given.ValidateOnNonMessageField
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Tests the field-type check performed by
 * [ValidateReaction][io.spine.tools.validation.option.ValidateReaction], which
 * rejects the `(validate)` option on fields that are not messages (or repeated
 * of messages, or maps with message values).
 */
@DisplayName("`ValidateReaction` should reject the `(validate)` option")
internal class ValidateOptionSpec : CompilationErrorTest() {

    @Test
    fun `applied to a non-message field`() =
        assertCompilationFails(ValidateOnNonMessageField::class) { field ->
            shouldContain(field.qualifiedName)
            shouldContain(field.type.name)
            shouldContain("is not supported by the")
            shouldContain("Supported field types")
        }
}
