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

import io.spine.protobuf.AnyPacker
import io.spine.test.validate.RequiredStringValue
import io.spine.test.validate.anyfields.AnyContainer
import io.spine.test.validate.anyfields.UncheckedAnyContainer
import io.spine.validation.ValidationOfConstraintTest.Companion.VALIDATION_SHOULD
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName(VALIDATION_SHOULD + "when validating `google.protobuf.Any`")
internal class AnyValidationSpec : ValidationOfConstraintTest() {

    /**
     * Since the declaration of `RequiredMsgFieldValue` contains validation constraint
     * for the `value` field, the default instance of this type is not valid.
     */
    private val invalidMessage: @NonValidated RequiredStringValue =
        RequiredStringValue.getDefaultInstance()

    @Test
    fun `consider 'Any' valid if content is valid`() {
        val value = RequiredStringValue.newBuilder()
            .setValue(newStringValue())
            .build()
        val content = AnyPacker.pack(value)
        val container = AnyContainer.newBuilder()
            .setAny(content)
            .build()
        assertValid(container)
    }

    @Nested
    inner class `consider 'Any' not valid if content is not valid` {

        private val builder: AnyContainer.Builder = AnyContainer.newBuilder()
            .setAny(AnyPacker.pack(invalidMessage))

        @Test
        fun `on 'build()' method`() {
            assertThrows<ValidationException> {
                builder.build()
            }
        }

        @Test
        fun `assert not valid if builder built partially`() =
            assertNotValid(builder.buildPartial())
    }

    @Test
    fun `consider 'Any' valid if validation is not required`() {
        val content = AnyPacker.pack(invalidMessage)
        val builder = UncheckedAnyContainer.newBuilder().setAny(content)
        assertDoesNotThrow { builder.build() }
        assertValid(builder.build())
    }

    @Nested
    inner class `validate recursive messages using` {

        private val builder: AnyContainer.Builder

        init {
            val internalAny = AnyPacker.pack(invalidMessage)
            val internal: @NonValidated AnyContainer = AnyContainer.newBuilder()
                .setAny(internalAny)
                .buildPartial()

            val external = AnyPacker.pack(internal)
            builder = AnyContainer.newBuilder().setAny(external)
        }

        @Test
        fun `using 'validate()' method`() =
            assertNotValid(builder.buildPartial())

        @Test
        fun `on 'build()' method`() {
            assertThrows<ValidationException> { builder.build() }
        }
    }
}
