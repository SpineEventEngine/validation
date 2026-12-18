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

import com.google.protobuf.Empty
import com.google.protobuf.Message
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.spine.base.FieldPath
import io.spine.string.templateString
import io.spine.type.TypeName
import java.util.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow

/**
 * Unit tests for the [validate][ValidatingBuilder.validate] default method.
 *
 * The method probes the builder's product: it collects the violations reported
 * by a [ValidatableMessage], and treats a product that does not support
 * validation as valid. Real generated builders always produce a
 * [ValidatableMessage], so these tests use minimal stubs to cover each branch of
 * the contract in isolation — including the non-[ValidatableMessage] case that a
 * generated builder can never reach. The valid and invalid cases are also
 * verified end-to-end against generated code in the `tests/validating` module.
 */
@DisplayName("`ValidatingBuilder.validate()` should")
internal class ValidatingBuilderSpec {

    private val violation = constraintViolation {
        message = templateString { withPlaceholders = "The field is required." }
    }

    @Test
    fun `report no violations when the validatable product is valid`() {
        val builder = StubBuilder(StubValidatable(emptyList()))

        builder.validate().shouldBeEmpty()
    }

    @Test
    fun `report the violations of an invalid validatable product without throwing`() {
        val builder = StubBuilder(StubValidatable(listOf(violation)))

        val violations = assertDoesNotThrow { builder.validate() }

        violations shouldBe listOf(violation)
    }

    @Test
    fun `treat a product without validation support as valid`() {
        val builder = StubBuilder(Empty.getDefaultInstance())

        builder.validate().shouldBeEmpty()
    }
}

/**
 * A minimal [ValidatingBuilder] that yields the given [product] from both
 * [build] and [buildPartial]; all other [Message.Builder] members are delegated
 * to a real [Empty] builder.
 */
private class StubBuilder(
    private val product: Message,
    private val delegate: Message.Builder = Empty.newBuilder()
) : Message.Builder by delegate, ValidatingBuilder<Message> {

    override fun build(): Message = product
    override fun buildPartial(): Message = product
}

/**
 * A minimal [ValidatableMessage] reporting the given [violations] from its
 * [validate] method; all [Message] members are delegated to a plain [Empty].
 */
private class StubValidatable(
    private val violations: List<ConstraintViolation>,
    private val delegate: Message = Empty.getDefaultInstance()
) : Message by delegate, ValidatableMessage {

    override fun validate(parentPath: FieldPath, parentName: TypeName?): Optional<ValidationError> =
        if (violations.isEmpty()) {
            Optional.empty()
        } else {
            Optional.of(validationError { constraintViolation.addAll(violations) })
        }
}
