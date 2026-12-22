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
import io.spine.tools.validation.given.SetOnceMap
import io.spine.tools.validation.given.SetOnceRepeated
import io.spine.tools.validation.option.SET_ONCE
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`SetOnceReaction` should")
internal class SetOnceReactionSpec : CompilationErrorTest() {

    @Test
    fun `reject option on a repeated field`() {
        val message = SetOnceRepeated.getDescriptor()
        val error = assertCompilationFails(message)
        val field = message.field("value")
        error.message shouldContain unsupportedFieldType(field)
    }

    @Test
    fun `reject option on a map field`() {
        val message = SetOnceMap.getDescriptor()
        val error = assertCompilationFails(message)
        val field = message.field("value")
        error.message shouldContain unsupportedFieldType(field)
    }

}

private fun unsupportedFieldType(field: Field) =
    "The field type `${field.type.name}` of the `${field.qualifiedName}` field is not supported" +
            " by the `(${SET_ONCE})` option."
