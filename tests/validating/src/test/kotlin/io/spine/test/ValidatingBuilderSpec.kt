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

package io.spine.test

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.spine.test.tools.validate.InterestRate
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow

/**
 * Tests the [validate][io.spine.validation.ValidatingBuilder.validate] probe
 * against a real generated builder.
 *
 * [InterestRate] declares a single `(min)` constraint on its `percent` field
 * (`percent` must be `> 0.0`), which makes it convenient for probing both the
 * valid and the invalid content of a builder.
 */
@DisplayName("`ValidatingBuilder` should")
internal class ValidatingBuilderSpec {

    @Test
    fun `return no violations when the builder content is valid`() {
        val builder = InterestRate.newBuilder()
            .setPercent(117.3f)

        builder.validate().shouldBeEmpty()
    }

    @Test
    fun `return violations of invalid content without throwing`() {
        val builder = InterestRate.newBuilder()
            .setPercent(-3f)

        val violations = assertDoesNotThrow { builder.validate() }

        violations.shouldNotBeEmpty()
        violations.single().fieldPath.fieldNameList shouldBe listOf("percent")
    }

    @Test
    fun `leave the builder content intact`() {
        val builder = InterestRate.newBuilder()
            .setPercent(-3f)
        val before = builder.buildPartial()

        builder.validate()

        builder.buildPartial() shouldBe before
    }
}
