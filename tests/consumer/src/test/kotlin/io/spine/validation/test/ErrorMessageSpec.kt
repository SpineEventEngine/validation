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

package io.spine.validation.test

import io.kotest.matchers.shouldBe
import io.spine.validation.ValidationException
import io.spine.string.format
import io.spine.tools.validation.test.money.Usd
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("Validation error message should")
internal class ErrorMessageSpec {

    @Test
    fun `include expected and actual values`() {
        val exception = assertThrows<ValidationException> {
            Usd.newBuilder()
                .setCents(101)
                .build()
        }
        val error = exception.asMessage()
        error.constraintViolationList.size shouldBe 1
        val violation = error.getConstraintViolation(0)
        val message = violation.message.format()
        message shouldBe "Expected `cents` field to have less than `100` per one unit in " +
                "`dollars` field, but got `101`."
    }
}
