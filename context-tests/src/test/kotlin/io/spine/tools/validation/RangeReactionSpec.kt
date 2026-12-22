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

package io.spine.tools.validation

import com.google.protobuf.Message
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldInclude
import io.spine.tools.compiler.ast.name
import io.spine.tools.compiler.ast.qualifiedName
import io.spine.tools.validation.given.RangeInvalidClosing
import io.spine.tools.validation.given.RangeInvalidLowerDouble
import io.spine.tools.validation.given.RangeInvalidLowerFloat
import io.spine.tools.validation.given.RangeInvalidLowerInt
import io.spine.tools.validation.given.RangeInvalidOpening
import io.spine.tools.validation.given.RangeInvalidUpperDouble
import io.spine.tools.validation.given.RangeInvalidUpperFloat
import io.spine.tools.validation.given.RangeInvalidUpperInt
import io.spine.tools.validation.given.RangeWithInvalidPlaceholders
import io.spine.tools.validation.given.RangeWithNonExistingFieldBound
import io.spine.tools.validation.given.RangeWithNonNumericFieldBound
import io.spine.tools.validation.given.RangeWithRepeatedFieldBound
import io.spine.tools.validation.given.RangeWithSelfReferencing
import io.spine.tools.validation.option.RANGE
import kotlin.reflect.KClass
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

@DisplayName("`RangeReaction` should reject the range")
internal class RangeReactionSpec : CompilationErrorTest() {

    @MethodSource("io.spine.tools.validation.RangeReactionTestEnv#messagesWithUnsupportedFieldType")
    @ParameterizedTest(name = "when the field type is `{0}`")
    fun whenFieldHasUnsupportedType(message: KClass<out Message>) =
        assertCompilationFails(message) { field ->
            shouldContain(field.type.name)
            shouldContain(field.qualifiedName)
            shouldContain("a filed of an unsupported type")
        }

    @MethodSource("io.spine.tools.validation.RangeReactionTestEnv#messagesWithInvalidDelimiters")
    @ParameterizedTest(name = "with an invalid delimiter in `{0}`")
    fun withInvalidDelimiter(message: KClass<out Message>) =
        assertCompilationFails(message) { field ->
            shouldContain(field.qualifiedName)
            shouldContain("the lower and upper bounds must be separated either with")
        }

    @MethodSource("io.spine.tools.validation.RangeReactionTestEnv#messagesWithOverflowValues")
    @ParameterizedTest(name = "with a bound value causing an overflow in `{0}`")
    fun withOverflowValue(message: KClass<out Message>, value: String) =
        assertCompilationFails(message) { field ->
            shouldContain(field.qualifiedName)
            shouldContain(value)
            shouldContain("value is out of range")
        }

    @MethodSource(
        "io.spine.tools.validation.RangeReactionTestEnv#messagesWithLowerEqualOrMoreThanUpper"
    )
    @ParameterizedTest(name = "with the lower bound is equal or more than the upper one in `{0}`")
    fun withLowerEqualOrMoreThanUpper(message: KClass<out Message>, value: String) =
        assertCompilationFails(message) { field ->
            shouldContain(field.qualifiedName)
            shouldContain(value)
            shouldContain("must be less than the upper bound")
        }

    @Test
    fun `with an invalid opening symbol`() =
        assertCompilationFails(RangeInvalidOpening::class) { field ->
            shouldContain(field.qualifiedName)
            shouldContain("the lower bound must begin either with")
        }

    @Test
    fun `with an invalid closing symbol`() =
        assertCompilationFails(RangeInvalidClosing::class) { field ->
            shouldContain(field.qualifiedName)
            shouldContain("the upper bound must end either with")
        }

    @Test
    fun `with integer number specified for lower bound of 'float' field`() =
        assertCompilationFails(RangeInvalidLowerFloat::class) { field ->
            shouldContain(field.qualifiedName)
            shouldContain("Value: `0`")
            shouldContain("a floating-point number is required for this field type")
        }

    @Test
    fun `with integer number specified for upper bound of 'float' field`() =
        assertCompilationFails(RangeInvalidUpperFloat::class) { field ->
            shouldContain(field.qualifiedName)
            shouldContain("Value: `15`")
            shouldContain("a floating-point number is required for this field type")
        }

    @Test
    fun `with integer number specified for lower bound of 'double' field`() =
        assertCompilationFails(RangeInvalidLowerDouble::class) { field ->
            shouldContain(field.qualifiedName)
            shouldContain("Value: `0`")
            shouldContain("a floating-point number is required for this field type")
        }

    @Test
    fun `with integer number specified for upper bound of 'double' field`() =
        assertCompilationFails(RangeInvalidUpperDouble::class) { field ->
            shouldContain(field.qualifiedName)
            shouldContain("Value: `15`")
            shouldContain("a floating-point number is required for this field type")
        }

    @Test
    fun `with floating-point number specified for lower bound of 'int32' field`() =
        assertCompilationFails(RangeInvalidLowerInt::class) { field ->
            shouldContain(field.qualifiedName)
            shouldContain("Value: `0.0`") // The bound value.
            shouldContain("an integer number is required for this field type")
        }

    @Test
    fun `with floating-point number specified for upper bound of 'int32' field`() =
        assertCompilationFails(RangeInvalidUpperInt::class) { field ->
            shouldContain(field.qualifiedName)
            shouldContain("Value: `15.0`") // The bound value.
            shouldContain("an integer number is required for this field type")
        }

    @Test
    fun `with unsupported placeholders in the error message`() =
        assertCompilationFails(RangeWithInvalidPlaceholders::class) { field ->
            shouldContain(RANGE)
            shouldContain(field.qualifiedName)
            shouldContain("unsupported placeholders")
            shouldInclude("[field.name, range]")
        }

    @Test
    fun `with a non-existing field as a bound`() =
        assertCompilationFails(RangeWithNonExistingFieldBound::class) { field ->
            shouldContain(RANGE)
            shouldContain(field.qualifiedName)
            shouldContain("Field path: `timestamp.minutes`")
            shouldContain("make sure the field path refers to a valid field")
        }

    @Test
    fun `with a non-numeric field as a bound`() =
        assertCompilationFails(RangeWithNonNumericFieldBound::class) { field ->
            shouldContain(RANGE)
            shouldContain(field.qualifiedName)
            shouldContain("Field path: `error.type`")
            shouldContain("the specified field is not of a numeric type")
        }

    @Test
    fun `with a repeated field as a bound`() =
        assertCompilationFails(RangeWithRepeatedFieldBound::class) { field ->
            shouldContain(RANGE)
            shouldContain(field.qualifiedName)
            shouldContain("Field path: `error_code`")
            shouldContain("the specified field is not of a numeric type")
        }

    @Test
    fun `with self as a bound`() =
        assertCompilationFails(RangeWithSelfReferencing::class) { field ->
            shouldContain(RANGE)
            shouldContain(field.qualifiedName)
            shouldContain("self-referencing is not allowed")
        }
}
