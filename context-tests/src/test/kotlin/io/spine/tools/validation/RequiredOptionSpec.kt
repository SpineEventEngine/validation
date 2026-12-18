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
import io.spine.tools.compiler.ast.Field
import io.spine.tools.compiler.ast.name
import io.spine.tools.compiler.ast.qualifiedName
import io.spine.tools.compiler.protobuf.field
import io.spine.tools.validation.given.RequiredBoolField
import io.spine.tools.validation.given.RequiredDoubleField
import io.spine.tools.validation.given.RequiredEmptyField
import io.spine.tools.validation.given.RequiredIntField
import io.spine.tools.validation.given.RequiredMapWithEmptyValue
import io.spine.tools.validation.given.RequiredRepeatedEmpty
import io.spine.tools.validation.given.RequiredSignedInt
import io.spine.tools.validation.option.REQUIRED
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("`RequiredReaction` should")
internal class RequiredReactionSpec : CompilationErrorTest() {

    @Test
    fun `reject option on a boolean field`() {
        val message = RequiredBoolField.getDescriptor()
        val error = assertCompilationFails(message)
        val field = message.field("really")
        error.message shouldContain unsupportedFieldType(field)
    }

    @Test
    fun `reject option on an integer field`() {
        val message = RequiredIntField.getDescriptor()
        val error = assertCompilationFails(message)
        val field = message.field("zero")
        error.message shouldContain unsupportedFieldType(field)
    }

    @Test
    fun `reject option on a signed integer field`() {
        val message = RequiredSignedInt.getDescriptor()
        val error = assertCompilationFails(message)
        val field = message.field("signed")
        error.message shouldContain unsupportedFieldType(field)
    }

    @Test
    fun `reject option on a double field`() {
        val message = RequiredDoubleField.getDescriptor()
        val error = assertCompilationFails(message)
        val field = message.field("temperature")
        error.message shouldContain unsupportedFieldType(field)
    }

    @Nested inner class
    `reject option on 'google_protobuf_Empty' fields` {

        @Test
        fun `when singular`() {
            val message = RequiredEmptyField.getDescriptor()
            val error = assertCompilationFails(message)
            val field = message.field("value")
            error.message shouldContain rejectsEmpty(field)
        }

        @Test
        fun `when 'repeated'`() {
            val message = RequiredRepeatedEmpty.getDescriptor()
            val error = assertCompilationFails(message)
            val field = message.field("value")
            error.message shouldContain rejectsEmpty(field)
        }

        @Test
        fun `when used as a 'map' value`() {
            val message = RequiredMapWithEmptyValue.getDescriptor()
            val error = assertCompilationFails(message)
            val field = message.field("value")
            error.message shouldContain rejectsEmpty(field)
        }
    }
}

private fun unsupportedFieldType(field: Field) =
    "The field type `${field.type.name}` of the `${field.qualifiedName}` is not supported" +
            " by the `($REQUIRED)` option."

private fun rejectsEmpty(field: Field) =
    "The field `${field.qualifiedName}` of type `${field.type.name}` cannot be marked" +
            " as `($REQUIRED)` because `google.protobuf.Empty` has no fields"
