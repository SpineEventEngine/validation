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

import io.spine.base.Identifier
import io.spine.test.validate.oneof.OneofAndOtherAreRequired
import io.spine.test.validate.oneof.OneofWithOptionalFields
import io.spine.test.validate.oneof.OneofWithRequiredFields
import io.spine.test.validate.oneof.OneofWithValidation
import io.spine.test.validate.oneof.RequiredOneofWithValidation
import io.spine.test.validate.oneof.oneofWithValidation
import io.spine.test.validate.oneof.requiredOneofWithValidation
import io.spine.validation.ValidationOfConstraintTest.Companion.VALIDATION_SHOULD
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName(VALIDATION_SHOULD + "consider `oneof`")
internal class OneofSpec : ValidationOfConstraintTest() {

    @Nested internal inner class
    `valid if` {

        @Test
        fun `a required field is set to a non-default value`() = assertValid {
            OneofWithRequiredFields.newBuilder()
                .setFirst(Identifier.newUuid())
                .build()
        }

        @Test
        fun `all required fields are set`() = assertValid {
            OneofAndOtherAreRequired.newBuilder()
                .setSecond(Identifier.newUuid())
                .setThird(Identifier.newUuid())
                .build()
        }

        @Test
        fun `an optional field is set to the default value`() {
            val optionalIsDefault = OneofWithOptionalFields.newBuilder()
                .setFirst("")
                .build()
            assertValid(optionalIsDefault)
            assertValid(OneofWithOptionalFields.getDefaultInstance())
        }

        @Test
        fun `an optional field is properly validated`() {
            val validFieldSet = OneofWithValidation.newBuilder()
                .setWithValidation("valid")
                .buildPartial()
            assertValid(validFieldSet)
        }

        @Test
        fun `an optional validated field is default`() =
            assertValid(OneofWithValidation.getDefaultInstance())

        @Test
        fun `an optional field without validation is set`() = assertValid {
            oneofWithValidation {
                noValidation = "does not require validation"
            }
        }

        @Test
        fun `a required field without validation is set`() = assertValid {
            requiredOneofWithValidation {
                rawValue = "o_0"
            }
        }

        @Test
        fun `a required field with validation is set`() = assertValid {
            requiredOneofWithValidation {
                validValue = "aaa1111"
            }
        }
    }

    @Nested internal inner class
    `invalid if` {

        @Test
        fun `a required field is set to the default value`() =
            assertNotValid(OneofWithRequiredFields.getDefaultInstance(), false)

        @Test
        fun `a field within 'oneof' is not valid`() = assertDoesNotBuild {
            OneofWithValidation.newBuilder()
                .setWithValidation("   ")
                .build()
        }

        @Test
        fun `a required field is not set`() =
            assertNotValid(OneofWithRequiredFields.getDefaultInstance(), false)

        @Test
        fun `a required field is not valid`() = assertDoesNotBuild {
            RequiredOneofWithValidation.newBuilder()
                .setValidValue("###")
                .build()
        }
    }
}
