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

import io.kotest.matchers.shouldBe
import io.spine.base.Errors
import io.spine.protobuf.unpackKnownType
import io.spine.validation.given.plainString
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`ValidationException` should")
internal class ValidationExceptionSpec {

    @Test
    fun `provide 'ValidationError'`() {
        val violations = listOf(
                constraintViolation {
                    typeName = "example.org/example.Type"
                    message = plainString("Test error")
                }
            )
        val exception = ValidationException(violations)
        val expected = validationError { constraintViolation.addAll(violations) }

        exception.asMessage() shouldBe expected
    }

    @Test
    fun `convert 'ValidationException' into an error`() {
        val violation = ConstraintViolation.newBuilder().build()
        val exception = ValidationException(violation)
        val error = Errors.fromThrowable(exception)

        error.details.unpackKnownType() shouldBe exception.asMessage()
    }

    @Test
    @Suppress("DEPRECATION")
    fun `provide deprecated validation error view`() {
        val violation = ConstraintViolation.newBuilder().build()
        val exception = ValidationException(violation)

        exception.asValidationError() shouldBe exception.asMessage()
    }
}
