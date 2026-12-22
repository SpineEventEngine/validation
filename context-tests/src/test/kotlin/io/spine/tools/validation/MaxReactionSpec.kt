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
import io.spine.tools.compiler.ast.qualifiedName
import io.spine.tools.validation.given.MaxWithEmptyValue
import io.spine.tools.validation.option.MAX
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Tests [MaxReaction][io.spine.tools.validation.bound.MaxReaction]-specific conditions.
 *
 * [MaxReaction][io.spine.tools.validation.bound.MaxReaction] is not extensively
 * tested here because it largely relies on the implementation of
 * [RangeReaction][io.spine.tools.validation.bound.RangeReaction] and its tests.
 *
 * Both reactions share the same mechanism of the option value parsing.
 *
 * @see MinReactionSpec
 * @see RangeReactionSpec
 */
@DisplayName("`MaxReaction` should reject the option")
internal class MaxReactionSpec : CompilationErrorTest() {

    @Test
    fun `with empty value`() =
        assertCompilationFails(MaxWithEmptyValue::class) { field ->
            shouldContain(MAX)
            shouldContain(field.qualifiedName)
            shouldContain("the value is empty")
        }
}
