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

package io.spine.validation.diags

import com.google.common.testing.NullPointerTester
import com.google.protobuf.Timestamp
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.spine.base.Field
import io.spine.option.IfMissingOption
import io.spine.option.OptionsProto
import io.spine.type.TypeName
import io.spine.validation.ViolationText
import io.spine.validation.constraintViolation
import io.spine.validation.given.plainString
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`ViolationText` should")
internal class ViolationTextSpec {
    
    @Test
    fun `not accept 'null' violations`() {
        NullPointerTester().testAllPublicStaticMethods(ViolationText::class.java)
    }

    @Test
    fun `include type info`() {
        val expected = TypeName.of(Timestamp::class.java).value()
        val violation = constraintViolation { typeName = expected }
        val text = ViolationText.of(violation)
        text.toString() shouldContain expected
    }

    @Test
    fun `include field info`() {
        val field = Field.parse("msg.foo.bar")
        val violation = constraintViolation { fieldPath = field.path() }
        val text = ViolationText.of(violation)
        text.toString() shouldContain field.toString()
    }

    @Test
    fun `compile tests for many violations into one`() {
        val first = constraintViolation { message = plainString("Errored with a message") }
        val second = constraintViolation { message = plainString("Messaged with an error") }
        val text = ViolationText.ofAll(listOf(first, second))

        text shouldContain ViolationText.of(first).toString()
        text shouldContain ViolationText.of(second).toString()
    }

    @Test
    fun `return custom error message if present`() {
        val customMsg = "Custom error message"
        val option = IfMissingOption.getDefaultInstance()
        ViolationText.errorMessage(option, customMsg) shouldBe customMsg
    }

    @Test
    fun `return default error message if custom is empty`() {
        val option = IfMissingOption.getDefaultInstance()
        val defaultMsg = option.descriptorForType
            .options
            .getExtension(OptionsProto.defaultMessage)

        ViolationText.errorMessage(option, "") shouldBe defaultMsg
    }
}
