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

import com.google.protobuf.Descriptors.Descriptor
import com.google.protobuf.Message
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldInclude
import io.spine.tools.compiler.ast.Field
import io.spine.tools.compiler.ast.name
import io.spine.tools.compiler.ast.qualifiedName
import io.spine.tools.compiler.protobuf.descriptor
import io.spine.tools.compiler.protobuf.field
import io.spine.tools.validation.given.GoesNonExistingCompanion
import io.spine.tools.validation.given.GoesSelfCompanion
import io.spine.tools.validation.given.GoesWithInvalidPlaceholders
import io.spine.tools.validation.option.GOES
import kotlin.reflect.KClass
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

@DisplayName("`GoesReaction` should reject the option")
internal class GoesReactionSpec : CompilationErrorTest() {

    @MethodSource("io.spine.tools.validation.GoesReactionTestEnv#messagesWithUnsupportedTarget")
    @ParameterizedTest(name = "when target field type is `{0}`")
    fun whenTargetFieldHasUnsupportedType(message: KClass<out Message>) {
        val descriptor = message.descriptor
        val error = assertCompilationFails(descriptor)
        val field = descriptor.field("target")
        error.message shouldContain unsupportedFieldType(field)
    }

    @MethodSource("io.spine.tools.validation.GoesReactionTestEnv#messagesWithUnsupportedCompanion")
    @ParameterizedTest(name = "when companion's field type is `{0}`")
    fun whenCompanionFieldHasUnsupportedType(message: KClass<out Message>) {
        val descriptor = message.descriptor
        val error = assertCompilationFails(descriptor)
        val field = descriptor.field("companion")
        error.message shouldContain unsupportedCompanionType(field)
    }

    @Test
    fun `when the specified companion field does not exist`() {
        val message = GoesNonExistingCompanion.getDescriptor()
        val error = assertCompilationFails(message)
        val companion = "name"
        error.message shouldContain nonExistingCompanion(message, companion)
    }

    @Test
    fun `when the field specified itself as its companion`() {
        val message = GoesSelfCompanion.getDescriptor()
        val error = assertCompilationFails(message)
        val field = message.field("name")
        error.message shouldContain selfCompanion(field)
    }

    @Test
    fun `when the error message contains unsupported placeholders`() {
        val message = GoesWithInvalidPlaceholders.getDescriptor()
        val error = assertCompilationFails(message)
        val field = message.field("value")
        error.message.run {
            shouldContain(field.qualifiedName)
            shouldContain(GOES)
            shouldContain("unsupported placeholders")
            shouldInclude("[field.name]")
        }
    }
}

private fun unsupportedFieldType(field: Field) =
    "The field type `${field.type.name}` of the `${field.qualifiedName}` field" +
            " is not supported by the `($GOES)` option."

private fun unsupportedCompanionType(field: Field) =
    "The field type `${field.type.name}` of the companion `${field.qualifiedName}` field" +
            " is not supported by the `($GOES)` option."

private fun nonExistingCompanion(message: Descriptor, companionName: String) =
    "The message `${message.fullName}` does not have `$companionName` field" +
            " declared as companion of `target` by the `($GOES)` option."

private fun selfCompanion(field: Field) =
    "The `($GOES)` option cannot use the marked field as its own companion." +
            " Self-referencing is prohibited. Please specify another field." +
            " The invalid field: `${field.qualifiedName}`."
