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

import com.google.protobuf.NullValue
import com.google.protobuf.Timestamp
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.spine.protobuf.unpackKnownType
import io.spine.validation.given.StubExceptionFactory
import io.spine.validation.given.plainString
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`ExceptionFactory` should")
internal class ExceptionFactorySpec {

    private val violation = constraintViolation {
        typeName = "example.org/example.InvalidMessage"
        message = plainString("Field value is missing")
    }
    private val factory = StubExceptionFactory(Timestamp.getDefaultInstance(), listOf(violation))

    @Test
    fun `include the error text in the exception message`() {
        val exception = factory.newException()
        exception.message shouldContain StubExceptionFactory.ERROR_TEXT
    }

    @Test
    fun `include the message class in the exception message`() {
        val exception = factory.newException()
        exception.message shouldContain Timestamp::class.java.name
    }

    @Test
    fun `include the violation text in the exception message`() {
        val exception = factory.newException()
        exception.message shouldContain ViolationText.of(violation).toString()
    }

    @Test
    fun `set the error code number in the produced error`() {
        val exception = factory.newException()
        exception.error.code shouldBe NullValue.NULL_VALUE.number
    }

    @Test
    fun `set the error type using the error code descriptor`() {
        val exception = factory.newException()
        exception.error.type shouldBe NullValue.NULL_VALUE.descriptorForType.fullName
    }

    @Test
    fun `pack a 'ValidationError' into the error details`() {
        val exception = factory.newException()
        val expected = validationError { constraintViolation.add(violation) }
        exception.error.details.unpackKnownType() shouldBe expected
    }

    @Test
    fun `include the violation text in the error message`() {
        val exception = factory.newException()
        exception.error.message shouldContain ViolationText.of(violation).toString()
    }
}
