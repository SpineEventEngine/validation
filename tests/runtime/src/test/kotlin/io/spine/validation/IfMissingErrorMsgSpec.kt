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

import com.google.protobuf.Descriptors.Descriptor
import com.google.protobuf.Message
import io.kotest.matchers.shouldBe
import io.spine.option.OptionsProto
import io.spine.string.format
import io.spine.test.validate.CustomMessageRequiredByteStringFieldValue
import io.spine.test.validate.CustomMessageRequiredEnumFieldValue
import io.spine.test.validate.CustomMessageRequiredMsgFieldValue
import io.spine.test.validate.CustomMessageRequiredRepeatedMsgFieldValue
import io.spine.test.validate.CustomMessageRequiredStringFieldValue
import io.spine.validation.ValidationOfConstraintTest.Companion.VALIDATION_SHOULD
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName(VALIDATION_SHOULD + "use `if_missing` field option")
internal class IfMissingErrorMsgSpec : ValidationOfConstraintTest() {

    @Nested inner class
    `to obtain custom error message when validating on runtime if` {

        @Test
        fun `'Message' field is NOT set`() = assertErrorMessage(
            CustomMessageRequiredMsgFieldValue.getDefaultInstance()
        )

        @Test
        fun `string field is NOT set`() = assertErrorMessage(
            CustomMessageRequiredStringFieldValue.getDefaultInstance()
        )

        @Test
        fun `'ByteString' field is NOT set`() = assertErrorMessage(
            CustomMessageRequiredByteStringFieldValue.getDefaultInstance()
        )

        @Test
        fun `'repeated' field is NOT set`() = assertErrorMessage(
            CustomMessageRequiredRepeatedMsgFieldValue.getDefaultInstance()
        )

        @Test
        fun `enum field is NOT set`() = assertErrorMessage(
            CustomMessageRequiredEnumFieldValue.getDefaultInstance()
        )

        private fun assertErrorMessage(message: Message) {
            assertNotValid(message)
            val expectedErrorMessage = customErrorMessageFrom(message.descriptorForType)
            checkErrorMessage(expectedErrorMessage)
        }

        private fun checkErrorMessage(expectedMessage: String) {
            val constraintViolation = firstViolation()
            val message = constraintViolation.message.format()
            message shouldBe expectedMessage
        }
    }

    @Nested inner class
    `to obtain custom error message when validating on 'build' method` {

        @Test
        fun `'Message' field`() = assertErrorMessage(
            CustomMessageRequiredMsgFieldValue.newBuilder(),
            CustomMessageRequiredMsgFieldValue.getDefaultInstance()
        )

        @Test
        fun `string field`() = assertErrorMessage(
            CustomMessageRequiredStringFieldValue.newBuilder(),
            CustomMessageRequiredStringFieldValue.getDefaultInstance()
        )

        @Test
        fun `'ByteString'`() = assertErrorMessage(
            CustomMessageRequiredByteStringFieldValue.newBuilder(),
            CustomMessageRequiredByteStringFieldValue.getDefaultInstance()
        )

        @Test
        fun `'repeated' field`() = assertErrorMessage(
            CustomMessageRequiredRepeatedMsgFieldValue.newBuilder(),
            CustomMessageRequiredRepeatedMsgFieldValue.getDefaultInstance()
        )

        @Test
        fun `enum field`() = assertErrorMessage(
            CustomMessageRequiredEnumFieldValue.newBuilder(),
            CustomMessageRequiredEnumFieldValue.getDefaultInstance()
        )

        private fun assertErrorMessage(builder: Message.Builder, defaultInstance: Message) {
            val exception = assertThrows<ValidationException> {
                builder.build()
            }
            val violation = exception.constraintViolations.first()
            val message = violation.message.format()
            message shouldBe customErrorMessageFrom(defaultInstance.descriptorForType)
        }
    }
}

private fun customErrorMessageFrom(descriptor: Descriptor): String {
    val firstFieldDescriptor = descriptor.fields[0]
    return firstFieldDescriptor.options
        .getExtension(OptionsProto.ifMissing)
        .errorMsg
}

