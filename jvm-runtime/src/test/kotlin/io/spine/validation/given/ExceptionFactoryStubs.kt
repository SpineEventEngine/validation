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

package io.spine.validation.given

import com.google.protobuf.NullValue
import com.google.protobuf.Timestamp
import com.google.protobuf.Value
import io.spine.base.Error
import io.spine.type.MessageClass
import io.spine.validation.ConstraintViolation
import io.spine.validation.ExceptionFactory
import java.io.Serial

/**
 * A stub exception that exposes the [error] passed by [ExceptionFactory] to
 * [ExceptionFactory.createException] for assertion purposes.
 */
internal class StubException(message: String, val error: Error) : Exception(message) {
    companion object {
        @Serial
        private const val serialVersionUID: Long = 0L
    }
}

/**
 * A stub [ExceptionFactory] for testing, using [Timestamp] as the invalid message type
 * and [NullValue] as the error code type.
 */
internal class StubExceptionFactory(
    message: Timestamp,
    violations: Iterable<ConstraintViolation>
) : ExceptionFactory<StubException, Timestamp, MessageClass<Timestamp>, NullValue>(
    message, violations
) {
    @Suppress("serial") // OK for this stub.
    override fun getMessageClass(): MessageClass<Timestamp> =
        object : MessageClass<Timestamp>(Timestamp::class.java) {}

    override fun getErrorCode(): NullValue = NullValue.NULL_VALUE

    override fun getErrorText(): String = ERROR_TEXT

    override fun getMessageTypeAttribute(message: Timestamp): Map<String, Value> = emptyMap()

    override fun createException(
        exceptionMsg: String,
        message: Timestamp,
        error: Error
    ): StubException = StubException(exceptionMsg, error)

    internal companion object {
        const val ERROR_TEXT = "Test validation error"
    }
}
