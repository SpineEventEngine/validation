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

import io.kotest.matchers.string.shouldContain
import io.spine.string.format
import io.spine.test.validate.PatternStringFieldValue
import io.spine.test.validate.ValidateEnclosed
import io.spine.test.validate.ValidateWithRequiredString
import io.spine.test.validate.notValidateEnclosed
import io.spine.validation.ValidationOfConstraintTest.Companion.VALIDATION_SHOULD
import io.spine.validation.given.MessageValidatorTestEnv.EMAIL
import io.spine.validation.given.MessageValidatorTestEnv.ENCLOSED_FIELD_NAME
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName(VALIDATION_SHOULD + "validate enclosed messages and")
internal class EnclosedMessageValidationSpec : ValidationOfConstraintTest() {

    @Test
    fun `find out that enclosed message field is valid`() {
        val enclosedMsg = PatternStringFieldValue.newBuilder()
            .setEmail("valid.email@mail.com")
            .build()
        val msg = ValidateEnclosed.newBuilder()
            .setEnclosed(enclosedMsg)
            .build()
        assertValid(msg)
    }

    @Test
    fun `find out enclosed message field is NOT valid`() {
        val enclosedMsg = PatternStringFieldValue.newBuilder()
            .setEmail("invalid email")
            .buildPartial()
        val msg = ValidateEnclosed.newBuilder()
            .setEnclosed(enclosedMsg)
            .buildPartial()
        assertNotValid(msg)
    }

    @Test
    fun `consider field valid if no valid option is set`() {
        val enclosedMsg: @NonValidated PatternStringFieldValue =
            PatternStringFieldValue.newBuilder()
                .setEmail("invalid email")
                .buildPartial()
        val msg = notValidateEnclosed {
            enclosed = enclosedMsg
        }
        assertValid(msg)
    }

    @Test
    fun `consider field valid if it is not set`() {
        val msg = ValidateWithRequiredString.getDefaultInstance()
        assertValid(msg)
    }

    @Test
    fun `provide valid violations if enclosed message field is not valid`() {
        val enclosedMsg = PatternStringFieldValue.newBuilder()
            .setEmail("invalid email")
            .buildPartial()
        val msg = ValidateEnclosed.newBuilder()
            .setEnclosed(enclosedMsg)
            .buildPartial()
        validate(msg)

        val violation = singleViolation()
        violation.message.format() shouldContain "field must match the regular expression"
        assertFieldPathIs(violation, ENCLOSED_FIELD_NAME, EMAIL)
    }
}
