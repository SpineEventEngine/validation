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

import com.google.errorprone.annotations.CanIgnoreReturnValue
import com.google.protobuf.Message
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldNotBe
import io.spine.validation.ConstraintViolation
import io.spine.validation.ValidationException
import org.junit.jupiter.api.Assertions.fail
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows

@CanIgnoreReturnValue
internal fun assertValidationException(builder: Message.Builder): ConstraintViolation {
    val exception = assertThrows<ValidationException> {
        builder.build()
    }
    val error = exception.asMessage()
    error.constraintViolationList shouldHaveSize 1
    return error.constraintViolationList[0]
}

@CanIgnoreReturnValue
internal fun assertValidationExceptions(builder: Message.Builder): List<ConstraintViolation> {
    val exception = assertThrows<ValidationException> {
        builder.build()
    }
    val error = exception.asMessage()
    return error.constraintViolationList
}

internal fun assertNoException(builder: Message.Builder) {
    try {
        assertDoesNotThrow {
            val result = builder.build()
            result shouldNotBe null
        }
    } catch (e: ValidationException) {
        fail<Any>("Unexpected constraint violation: " + e.constraintViolations, e)
    }
}
