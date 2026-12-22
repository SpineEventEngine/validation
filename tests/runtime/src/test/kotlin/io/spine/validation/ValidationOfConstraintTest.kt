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

import com.google.common.truth.Truth.assertThat
import com.google.protobuf.Message
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotBeEmpty
import io.spine.string.format
import io.spine.validation.Validate.violationsOf
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows

/**
 * The abstract base for test suites of validation constraints.
 */
abstract class ValidationOfConstraintTest {

    private var violations: List<ConstraintViolation>? = null

    protected fun validate(msg: Message) {
        violations = violationsOf(msg)
    }

    protected fun firstViolation(): ConstraintViolation = violations!![0]

    protected fun singleViolation(): ConstraintViolation {
        violations!! shouldHaveSize 1
        return violations!![0]
    }

    protected fun assertValid(setup: () -> Message) {
        assertDoesNotThrow {
            val msg = setup()
            assertValid(msg)
        }
    }

    /**
     * Asserts that the creation of the message fails when the [setup] function is invoked.
     *
     * The most common use case is when the message is created via a Kotlin DSL block.
     */
    protected fun assertDoesNotBuild(setup: () -> Message) {
        assertThrows<ValidationException> {
            setup()
        }
    }

    /**
     * Asserts that the give message fails the [validation check][Validate.check].
     *
     * Use this method for checking validation constraints against
     * [default instances][Message.getDefaultInstanceForType].
     */
    protected fun assertCheckFails(message: Message) {
        assertThrows<ValidationException> {
            Validate.check(message)
        }
    }

    protected fun assertValid(msg: Message) {
        validate(msg)
        assertIsValid(true)
    }

    protected fun assertNotValid(msg: Message) {
        validate(msg)
        assertIsValid(false)
    }

    protected fun assertNotValid(msg: Message, checkFieldPath: Boolean) {
        validate(msg)
        assertIsValid(false, checkFieldPath)
    }

    @JvmOverloads
    protected fun assertIsValid(isValid: Boolean, checkFieldPath: Boolean = true) {
        if (isValid) {
            assertThat(violations).isEmpty()
        } else {
            assertViolations(violations, checkFieldPath)
        }
    }

    protected fun assertSingleViolation(
        message: Message,
        expectedErrMsg: String,
        invalidFieldName: String
    ) {
        assertNotValid(message)
        assertThat(violations).hasSize(1)
        assertSingleViolation(expectedErrMsg, invalidFieldName)
    }

    /** Checks that a message is not valid and has a single violation.  */
    private fun assertSingleViolation(expectedErrMsg: String, invalidFieldName: String) {
        val violation = firstViolation()
        val actualErrorMessage = violation.message.format()
        actualErrorMessage shouldBe expectedErrMsg
        assertFieldPathIs(violation, invalidFieldName)
    }

    protected fun assertSingleViolation(message: Message, invalidFieldName: String) {
        assertNotValid(message)
        assertThat(violations).hasSize(1)
        assertFieldPathIs(firstViolation(), invalidFieldName)
    }

    companion object {

        const val VALIDATION_SHOULD: String = "Validation should "

        private fun assertViolations(
            violations: List<ConstraintViolation?>?,
            checkFieldPath: Boolean
        ) {
            assertThat(violations)
                .isNotEmpty()
            for (violation in violations!!) {
                assertHasCorrectFormat(violation)
                if (checkFieldPath) {
                    assertHasFieldPath(violation)
                }
            }
        }

        private fun assertHasCorrectFormat(violation: ConstraintViolation?) {
            val template = violation!!.message.withPlaceholders
            template.shouldNotBeEmpty()
        }

        private fun assertHasFieldPath(violation: ConstraintViolation?) {
            assertThat(violation!!.fieldPath.fieldNameList)
                .isNotEmpty()
        }
    }
}
