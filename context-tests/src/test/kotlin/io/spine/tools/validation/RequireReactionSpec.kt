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
import io.kotest.matchers.string.shouldInclude
import io.spine.tools.compiler.ast.Field
import io.spine.tools.compiler.ast.name
import io.spine.tools.compiler.ast.qualifiedName
import io.spine.tools.compiler.protobuf.field
import io.spine.tools.validation.given.RequireDuplicateFields
import io.spine.tools.validation.given.RequireDuplicateGroups
import io.spine.tools.validation.given.RequireNonExistentField
import io.spine.tools.validation.given.RequireWithBool
import io.spine.tools.validation.given.RequireWithDouble
import io.spine.tools.validation.given.RequireWithInvalidPlaceholders
import io.spine.tools.validation.given.RequireWithSignedInt
import io.spine.tools.validation.given.RequireWithUnsignedInt
import io.spine.tools.validation.option.REQUIRE
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`RequireReaction` should")
internal class RequireReactionSpec : CompilationErrorTest() {

    @Test
    fun `reject a boolean field`() {
        val message = RequireWithBool.getDescriptor()
        val error = assertCompilationFails(message)
        val field = message.field("bool_field")
        error.message shouldContain unsupportedFieldType(field)
    }

    @Test
    fun `reject a signed integer field`() {
        val message = RequireWithSignedInt.getDescriptor()
        val error = assertCompilationFails(message)
        val field = message.field("int32_field")
        error.message shouldContain unsupportedFieldType(field)
    }

    @Test
    fun `reject an unsigned integer field`() {
        val message = RequireWithUnsignedInt.getDescriptor()
        val error = assertCompilationFails(message)
        val field = message.field("uint64_field")
        error.message shouldContain unsupportedFieldType(field)
    }

    @Test
    fun `reject a double field`() {
        val message = RequireWithDouble.getDescriptor()
        val error = assertCompilationFails(message)
        val field = message.field("double_field")
        error.message shouldContain unsupportedFieldType(field)
    }

    @Test
    fun `reject a non-existent field`() {
        val message = RequireNonExistentField.getDescriptor()
        val error = assertCompilationFails(message)
        val nonExistentField = "field2"
        with(error.message) {
            shouldContain(nonExistentField)
            shouldContain(message.fullName)
            shouldContain("is not declared in the message")
        }
    }

    @Test
    fun `reject duplicate fields in a field group`() {
        val message = RequireDuplicateFields.getDescriptor()
        val error = assertCompilationFails(message)
        val duplicateField = "field2"
        val invalidFieldGroup = "field2 & field3 & field2"
        with(error.message) {
            shouldContain(message.fullName)
            shouldContain(duplicateField)
            shouldContain(invalidFieldGroup)
            shouldContain("appear more than once")
        }
    }

    @Test
    fun `reject duplicate field groups`() {
        val message = RequireDuplicateGroups.getDescriptor()
        val error = assertCompilationFails(message)
        val firstFieldGroup = "field1 & field3"
        val secondFieldGroup = "field3 & field1"
        with(error.message) {
            shouldContain(message.fullName)
            shouldContain("appear more than once")
            shouldContain(firstFieldGroup)
            shouldContain(secondFieldGroup)
        }
    }

    @Test
    fun `reject the error message contains unsupported placeholders`() {
        val message = RequireWithInvalidPlaceholders.getDescriptor()
        val error = assertCompilationFails(message)
        error.message.run {
            shouldContain(message.fullName)
            shouldContain(REQUIRE)
            shouldContain("unsupported placeholders")
            shouldInclude("[message.name]")
        }
    }
}

private fun unsupportedFieldType(field: Field) =
    "The field type `${field.type.name}` of the `${field.qualifiedName}` is not supported" +
            " by the `($REQUIRE)` option."
