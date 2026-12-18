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

import io.spine.tools.validation.given.GoesBoolCompanion
import io.spine.tools.validation.given.GoesBoolTarget
import io.spine.tools.validation.given.GoesDoubleCompanion
import io.spine.tools.validation.given.GoesDoubleTarget
import io.spine.tools.validation.given.GoesFixed32Companion
import io.spine.tools.validation.given.GoesFixed32Target
import io.spine.tools.validation.given.GoesFixed64Companion
import io.spine.tools.validation.given.GoesFixed64Target
import io.spine.tools.validation.given.GoesFloatCompanion
import io.spine.tools.validation.given.GoesFloatTarget
import io.spine.tools.validation.given.GoesInt32Companion
import io.spine.tools.validation.given.GoesInt32Target
import io.spine.tools.validation.given.GoesInt64Companion
import io.spine.tools.validation.given.GoesInt64Target
import io.spine.tools.validation.given.GoesSFixed32Companion
import io.spine.tools.validation.given.GoesSFixed32Target
import io.spine.tools.validation.given.GoesSFixed64Companion
import io.spine.tools.validation.given.GoesSFixed64Target
import io.spine.tools.validation.given.GoesSInt32Companion
import io.spine.tools.validation.given.GoesSInt32Target
import io.spine.tools.validation.given.GoesSInt64Companion
import io.spine.tools.validation.given.GoesSInt64Target
import io.spine.tools.validation.given.GoesUInt32Companion
import io.spine.tools.validation.given.GoesUInt32Target
import io.spine.tools.validation.given.GoesUInt64Companion
import io.spine.tools.validation.given.GoesUInt64Target
import org.junit.jupiter.api.Named
import org.junit.jupiter.params.provider.Arguments

/**
 * Provides data for parametrized tests in `GoesReactionSpec`.
 */
@Suppress("unused") // Data provider for parameterized test.
object GoesReactionTestEnv {

    /**
     * Test data for `GoesReactionSpec.whenTargetFieldHasUnsupportedType()`.
     */
    @JvmStatic
    fun messagesWithUnsupportedTarget() = listOf(
        "bool" to GoesBoolTarget::class,
        "double" to GoesDoubleTarget::class,
        "float" to GoesFloatTarget::class,
        "int32" to GoesInt32Target::class,
        "int64" to GoesInt64Target::class,
        "uint32" to GoesUInt32Target::class,
        "uint64" to GoesUInt64Target::class,
        "sint32" to GoesSInt32Target::class,
        "sint64" to GoesSInt64Target::class,
        "fixed32" to GoesFixed32Target::class,
        "fixed64" to GoesFixed64Target::class,
        "sfixed32" to GoesSFixed32Target::class,
        "sfixed64" to GoesSFixed64Target::class,
    ).map { Arguments.arguments(Named.named(it.first, it.second)) }

    /**
     * Test data for `GoesReactionSpec.whenCompanionFieldHasUnsupportedType()`.
     */
    @JvmStatic
    fun messagesWithUnsupportedCompanion() = listOf(
        "bool" to GoesBoolCompanion::class,
        "double" to GoesDoubleCompanion::class,
        "float" to GoesFloatCompanion::class,
        "int32" to GoesInt32Companion::class,
        "int64" to GoesInt64Companion::class,
        "uint32" to GoesUInt32Companion::class,
        "uint64" to GoesUInt64Companion::class,
        "sint32" to GoesSInt32Companion::class,
        "sint64" to GoesSInt64Companion::class,
        "fixed32" to GoesFixed32Companion::class,
        "fixed64" to GoesFixed64Companion::class,
        "sfixed32" to GoesSFixed32Companion::class,
        "sfixed64" to GoesSFixed64Companion::class,
    ).map { Arguments.arguments(Named.named(it.first, it.second)) }
}
