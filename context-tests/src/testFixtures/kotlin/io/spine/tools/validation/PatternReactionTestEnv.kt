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

import io.spine.tools.validation.given.PatternBoolField
import io.spine.tools.validation.given.PatternDoubleField
import io.spine.tools.validation.given.PatternIntField
import io.spine.tools.validation.given.PatternMessageField
import io.spine.tools.validation.given.PatternRepeatedBoolField
import io.spine.tools.validation.given.PatternRepeatedDoubleField
import io.spine.tools.validation.given.PatternRepeatedIntField
import io.spine.tools.validation.given.PatternRepeatedMessageField
import org.junit.jupiter.api.Named
import org.junit.jupiter.params.provider.Arguments

/**
 * Provides data for parametrized tests in `PatternReactionSpec`.
 */
@Suppress("unused") // Data provider for parameterized test.
object PatternReactionTestEnv {

    /**
     * Test data for `PatternReactionSpec.targetFieldHasUnsupportedType()`.
     */
    @JvmStatic
    fun messagesWithUnsupportedTarget() = listOf(
        "bool" to PatternBoolField::class,
        "repeated double" to PatternRepeatedBoolField::class,
        "int32" to PatternIntField::class,
        "repeated int32" to PatternRepeatedIntField::class,
        "double" to PatternDoubleField::class,
        "repeated double" to PatternRepeatedDoubleField::class,
        "message" to PatternMessageField::class,
        "repeated message" to PatternRepeatedMessageField::class,
    ).map { Arguments.arguments(Named.named(it.first, it.second)) }
}
