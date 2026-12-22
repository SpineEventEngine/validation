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

import com.google.protobuf.timestamp
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`TimestampValidator` should")
internal class TimestampValidatorSpec {

    private val validator = TimestampValidator()

    @Test
    fun `validate a valid timestamp`() {
        val timestamp = timestamp {
            seconds = 123456789
            nanos = 123
        }
        validator.validate(timestamp).shouldBeEmpty()
    }

    @Test
    fun `detect an invalid timestamp with seconds out of range`() {
        val secondsValue = -62135596801L // One second before the minimum.
        val timestamp = timestamp {
            seconds = secondsValue
        }
        val violations = validator.validate(timestamp)
        violations shouldHaveSize 1
        val violation = violations[0] as FieldViolation
        violation.message.withPlaceholders shouldBe
                "The field.path value is out of range (range.value): $secondsValue."
        violation.message.placeholderValueMap shouldBe mapOf(
            "field.path" to "seconds",
            "range.value" to "-62135596800..253402300799"
        )
        violation.fieldPath!!.fieldNameList shouldBe listOf("seconds")
        violation.fieldValue shouldBe secondsValue
    }

    @Test
    fun `detect seconds above the maximum timestamp`() {
        val secondsValue = 253402300800L // One second after the maximum.
        val timestamp = timestamp {
            seconds = secondsValue
        }

        val violations = validator.validate(timestamp)

        violations shouldHaveSize 1
        val violation = violations[0] as FieldViolation
        violation.fieldPath!!.fieldNameList shouldBe listOf("seconds")
        violation.fieldValue shouldBe secondsValue
    }

    @Test
    fun `detect an invalid timestamp with nanos out of range`() {
        val nanosValue = 1_000_000_000
        val timestamp = timestamp {
            nanos = nanosValue
        }
        val violations = validator.validate(timestamp)
        violations shouldHaveSize 1
        val violation = violations[0] as FieldViolation
        violation.message.withPlaceholders shouldBe
                "The field.path value is out of range:  (range.value)$nanosValue."
        violation.message.placeholderValueMap shouldBe mapOf(
            "field.path" to "nanos",
            "range.value" to "0..999999999"
        )
        violation.fieldPath!!.fieldNameList shouldBe listOf("nanos")
        violation.fieldValue shouldBe nanosValue
    }

    @Test
    fun `detect both seconds and nanos out of range`() {
        val secondsValue = -62135596801L
        val nanosValue = 1_000_000_000
        val timestamp = timestamp {
            seconds = secondsValue
            nanos = nanosValue
        }
        val violations = validator.validate(timestamp)
        violations shouldHaveSize 2
        
        val secondsViolation = violations.find { 
            it.fieldPath?.fieldNameList == listOf("seconds")
        } as FieldViolation
        secondsViolation.message.withPlaceholders shouldBe
                "The field.path value is out of range (range.value): $secondsValue."
        secondsViolation.message.placeholderValueMap shouldBe mapOf(
            "field.path" to "seconds",
            "range.value" to "-62135596800..253402300799"
        )
        secondsViolation.fieldValue shouldBe secondsValue

        val nanosViolation = violations.find {
            it.fieldPath?.fieldNameList == listOf("nanos")
        } as FieldViolation
        nanosViolation.message.withPlaceholders shouldBe
                "The field.path value is out of range:  (range.value)$nanosValue."
        nanosViolation.message.placeholderValueMap shouldBe mapOf(
            "field.path" to "nanos",
            "range.value" to "0..999999999"
        )
        nanosViolation.fieldValue shouldBe nanosValue
    }
}
