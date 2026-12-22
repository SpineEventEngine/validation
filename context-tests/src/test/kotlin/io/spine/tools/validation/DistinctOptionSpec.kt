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
import io.spine.tools.compiler.ast.qualifiedName
import io.spine.tools.compiler.protobuf.field
import io.spine.tools.validation.given.IfHasDuplicatesWithInvalidPlaceholders
import io.spine.tools.validation.given.IfHasDuplicatesWithoutDistinct
import io.spine.tools.validation.option.DISTINCT
import io.spine.tools.validation.option.IF_HAS_DUPLICATES
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`IfHasDuplicatesReaction` should")
internal class IfHasDuplicatesReactionSpec : CompilationErrorTest() {

    @Test
    fun `reject without '(distinct)'`() {
        val message = IfHasDuplicatesWithoutDistinct.getDescriptor()
        val error = assertCompilationFails(message)
        val field = message.field("value")
        error.message.run {
            shouldContain(field.qualifiedName)
            shouldContain(IF_HAS_DUPLICATES)
            shouldContain(DISTINCT)
        }
    }

    @Test
    fun `reject unsupported placeholders`() {
        val message = IfHasDuplicatesWithInvalidPlaceholders.getDescriptor()
        val error = assertCompilationFails(message)
        val field = message.field("value")
        error.message.run {
            shouldContain(field.qualifiedName)
            shouldContain(IF_HAS_DUPLICATES)
            shouldContain("unsupported placeholders")
            shouldInclude("[field.name, duplicates.size]")
        }
    }
}
