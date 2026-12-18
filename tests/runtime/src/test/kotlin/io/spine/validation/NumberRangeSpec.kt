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

package io.spine.validation

import com.google.protobuf.Message
import com.google.protobuf.doubleValue
import io.kotest.matchers.string.shouldContain
import io.spine.string.format
import io.spine.test.validate.MaxExclusive
import io.spine.test.validate.MaxInclusive
import io.spine.test.validate.MinExclusive
import io.spine.test.validate.MinInclusive
import io.spine.validation.ValidationOfConstraintTest.Companion.VALIDATION_SHOULD
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName(VALIDATION_SHOULD + "analyze `(min)` and `(max)` options and")
internal class NumberRangeSpec : ValidationOfConstraintTest() {

    @Test
    fun `consider number field is valid if no number options set`() = assertValid {
        doubleValue { value = 5.0 }
    }

    @Test
    fun `find out that number is greater than min inclusive`() =
        minNumberTest(GREATER_THAN_MIN, inclusive = true, valid = true)

    @Test
    fun `find out that number is equal to min inclusive`() =
        minNumberTest(EQUAL_MIN, inclusive = true, valid = true)

    @Test
    fun `find out that number is less than min inclusive`() =
        minNumberTest(LESS_THAN_MIN, inclusive = true, valid = false)

    @Test
    fun `find out that number is grated than min exclusive`() =
        minNumberTest(GREATER_THAN_MIN, inclusive = false, valid = true)

    @Test
    fun `find out that number is equal to min exclusive`() =
        minNumberTest(EQUAL_MIN, inclusive = false, valid = false)

    @Test
    fun `find out that number is less than min exclusive`() =
        minNumberTest(LESS_THAN_MIN, inclusive = false, valid = false)

    @Test
    fun `provide one valid violation if number is less than min`() {
        minNumberTest(LESS_THAN_MIN, inclusive = true, valid = false)
        val errorMessage = firstViolation().message.format()
        errorMessage shouldContain "must be >= $EQUAL_MIN"
    }

    @Test
    fun `find out that number is greater than max inclusive`() =
        maxNumberTest(GREATER_THAN_MAX, inclusive = true, valid = false)

    @Test
    fun `find out that number is equal to max inclusive`() =
        maxNumberTest(EQUAL_MAX, inclusive = true, valid = true)

    @Test
    fun `find out that number is less than max inclusive`() =
        maxNumberTest(LESS_THAN_MAX, inclusive = true, valid = true)

    @Test
    fun `find out that number is less than max non-inclusive`() =
        maxNumberTest(GREATER_THAN_MAX, inclusive = false, valid = false)

    @Test
    fun `find out that number is equal to max exclusive`() =
        maxNumberTest(EQUAL_MAX, inclusive = false, valid = false)

    @Test
    fun `find out that number is less than max exclusive`() =
        maxNumberTest(LESS_THAN_MAX, inclusive = false, valid = true)

    @Test
    fun `provide one valid violation if number is greater than max`() {
        maxNumberTest(GREATER_THAN_MAX, inclusive = true, valid = false)
        val errorMessage = firstViolation().message.format()
        errorMessage shouldContain "must be <= $EQUAL_MAX"
    }

    private fun msgMin(value: Double, inclusive: Boolean): Message {
        val builder = if (inclusive)
            MinInclusive.newBuilder().setValue(value)
        else MinExclusive.newBuilder().setValue(value)
        return builder.buildPartial()
    }

    private fun minNumberTest(value: Double, inclusive: Boolean, valid: Boolean) {
        val msg = msgMin(value, inclusive)
        validate(msg)
        assertIsValid(valid)
    }

    private fun maxNumberTest(value: Double, inclusive: Boolean, valid: Boolean) {
        val msg = msgMax(inclusive, value)
        validate(msg)
        assertIsValid(valid)
    }

    private fun msgMax(inclusive: Boolean, value: Double): @NonValidated Message {
        val builder = if (inclusive)
            MaxInclusive.newBuilder().setValue(value)
        else MaxExclusive.newBuilder().setValue(value)
        return builder.buildPartial()
    }

    companion object {
        const val EQUAL_MIN: Double = 16.5
        const val GREATER_THAN_MIN: Double = EQUAL_MIN + 5
        const val LESS_THAN_MIN: Double = EQUAL_MIN - 5

        const val EQUAL_MAX: Double = 64.5
        const val GREATER_THAN_MAX: Double = EQUAL_MAX + 5

        const val LESS_THAN_MAX: Double = EQUAL_MAX - 5
    }
}
