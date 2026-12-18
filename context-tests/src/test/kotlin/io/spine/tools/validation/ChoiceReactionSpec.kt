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
import io.spine.tools.validation.given.ChoiceWithInvalidPlaceholders
import io.spine.tools.validation.option.CHOICE
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`ChoiceReaction` should reject the option")
internal class ChoiceReactionSpec : CompilationErrorTest() {

    @Test
    fun `when the error message contains unsupported placeholders`() {
        val message = ChoiceWithInvalidPlaceholders.getDescriptor()
        val error = assertCompilationFails(message)
        val oneof = message.oneofs.first { it.name == "value" }
        error.message.run {
            shouldContain(oneof.fullName)
            shouldContain(CHOICE)
            shouldContain("unsupported placeholders")
            shouldInclude("[group.fields]")
        }
    }
}
