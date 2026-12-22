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

package io.spine.validation.option

import com.google.protobuf.StringValue
import io.spine.test.validate.AllThePatterns
import io.spine.test.validate.PatternStringFieldValue
import io.spine.validation.NonValidated
import io.spine.validation.ValidationOfConstraintTest
import io.spine.validation.ValidationOfConstraintTest.Companion.VALIDATION_SHOULD
import io.spine.validation.given.MessageValidatorTestEnv
import org.checkerframework.checker.regex.qual.Regex
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName(VALIDATION_SHOULD + "analyze `(pattern)` option and")
internal class PatternSpec : ValidationOfConstraintTest() {

    /** As defined in the stub message type [PatternStringFieldValue]. */
    private val regex: @Regex String =
        "^[_A-Za-z0-9-\\+]+(\\.[_A-Za-z0-9-]+)*@[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$"

    @Test
    fun `find out that string matches to regex pattern`() =
        assertValid(patternStringFor("valid.email@mail.com"))

    @Test
    fun `find out that string does not match to regex pattern`() =
        assertNotValid(patternStringFor("invalid email"))

    @Test
    fun `consider field is valid if 'PatternOption' is not set`() =
        assertValid(StringValue.getDefaultInstance())

    @Test
    fun `provide one valid violation if string does not match the regex pattern`() {
        val fieldValue = "invalidEmail"
        val protoMessage = patternStringFor(fieldValue)
        val expectedErrMsg = "The `spine.test.validation.PatternStringFieldValue.email` field " +
                "must match the regular expression `$regex` (modifiers: ``). " +
                "The passed value: `$fieldValue`."
        assertSingleViolation(protoMessage, expectedErrMsg, MessageValidatorTestEnv.EMAIL)
    }

    @Test
    fun `validate with 'case_insensitive' modifier`() {
        val message = AllThePatterns.newBuilder()
            .setLetters("AbC")
            .buildPartial()
        assertValid(message)

        val invalid = AllThePatterns.newBuilder()
            .setLetters("12345")
            .buildPartial()
        assertNotValid(invalid)
    }

    @Test
    fun `validate with 'multiline' modifier`() {
        val message = AllThePatterns.newBuilder()
            .setManyLines("text" + System.lineSeparator() + "more text")
            .buildPartial()
        assertValid(message)

        val invalid = AllThePatterns.newBuilder()
            .setManyLines("single line text")
            .buildPartial()
        assertNotValid(invalid)
    }

    @Test
    fun `validate with 'partial' modifier`() {
        val message = AllThePatterns.newBuilder()
            .setPartial("Hello World!")
            .buildPartial()
        assertValid(message)

        val invalid = AllThePatterns.newBuilder()
            .setPartial("123456")
            .buildPartial()
        assertNotValid(invalid)
    }

    @Test
    fun `validate with 'unicode' modifier`() {
        val message = AllThePatterns.newBuilder()
            .setUtf8("ґ")
            .buildPartial()
        assertValid(message)

        val invalid = AllThePatterns.newBuilder()
            .setUtf8("\\\\")
            .buildPartial()
        assertNotValid(invalid)
    }

    @Test
    fun `validate with 'dot_all' modifier`() {
        val message = AllThePatterns.newBuilder()
            .setDotAll("ab" + System.lineSeparator() + "cd")
            .buildPartial()
        assertValid(message)
    }

    @Test
    fun `validate with forward and backward slashes`() {
        assertValid(
            AllThePatterns.newBuilder()
                .setWithoutSlash("abc")
                .buildPartial()
        )
        assertNotValid(
            AllThePatterns.newBuilder()
                .setWithoutSlash("ab/c")
                .buildPartial()
        )
        assertNotValid(
            AllThePatterns.newBuilder()
                .setWithoutSlash("ab\\c")
                .buildPartial()
        )
    }
}

private fun patternStringFor(email: String): @NonValidated PatternStringFieldValue =
    PatternStringFieldValue.newBuilder()
        .setEmail(email)
        .buildPartial()
