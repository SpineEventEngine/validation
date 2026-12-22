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

import com.google.protobuf.AbstractMessage
import com.google.protobuf.Descriptors.Descriptor
import com.google.protobuf.Descriptors.FieldDescriptor
import com.google.protobuf.Empty
import com.google.protobuf.Message
import com.google.protobuf.Parser
import com.google.protobuf.Timestamp
import com.google.protobuf.UnknownFieldSet
import com.google.protobuf.any
import com.google.protobuf.timestamp
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.spine.base.FieldPath
import io.spine.protobuf.AnyPacker
import io.spine.string.templateString
import io.spine.type.TypeName
import java.util.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.junitpioneer.jupiter.StdErr
import org.junitpioneer.jupiter.StdIo
import com.google.protobuf.Any as ProtoAny

@DisplayName("`Validate` should")
internal class ValidateSpec {

    @BeforeEach
    fun setUp() {
        ValidatorRegistry.clear()
    }

    @Test
    fun `return a valid message passed to 'check'`() {
        val message = Timestamp.getDefaultInstance()

        Validate.check(message) shouldBe message
    }

    @Test
    fun `throw if a message passed to 'check' is invalid`() {
        val violation = constraintViolation {
            message = templateString { withPlaceholders = "Invalid" }
        }
        val message = StubValidateMessage(listOf(violation))

        val thrown = assertThrows<ValidationException> {
            Validate.check(message)
        }

        thrown.constraintViolations shouldBe listOf(violation)
    }

    @Test
    fun `unpack known 'Any' messages before validation`() {
        ValidatorRegistry.add(Timestamp::class, TimestampValidator())
        val timestamp = timestamp {
            nanos = -1
        }
        val packed = AnyPacker.pack(timestamp)

        val violations = Validate.violationsOf(packed)

        violations shouldHaveSize 1
        violations.single().fieldPath.fieldNameList shouldBe listOf("nanos")
    }

    @ParameterizedTest(name = "with the prefix `{0}`")
    @ValueSource(strings = ["type.spine.io", "type.googleapis.com", "p"])
    fun `unpack a known message whatever the prefix of its type URL is`(prefix: String) {
        ValidatorRegistry.add(Timestamp::class, TimestampValidator())
        val packed = ProtoAny.pack(timestamp { nanos = -1 }, prefix)

        val violations = Validate.violationsOf(packed)

        violations shouldHaveSize 1
        violations.single().fieldPath.fieldNameList shouldBe listOf("nanos")
    }

    @StdIo
    @ParameterizedTest(name = "with the prefix `{0}`")
    @ValueSource(strings = ["type.spine.io", "type.googleapis.com", "p"])
    fun `skip an unknown message and warn using only its type name`(
        prefix: String,
        stdErr: StdErr
    ) {
        val packed = any { typeUrl = "$prefix/unknown.Message" }

        Validate.violationsOf(packed).shouldBeEmpty()

        stdErr.capturedLines().toList() shouldBe listOf(
            "Could not validate packed message of an unknown type `unknown.Message`."
        )
    }

    @ParameterizedTest(name = "`{0}`")
    @ValueSource(strings = ["", "unknown.Message", "p/", "p/ "])
    fun `reject a packed message with a malformed type URL`(malformed: String) {
        val packed = any { typeUrl = malformed }

        shouldThrow<IllegalArgumentException> {
            Validate.violationsOf(packed)
        }
    }

    @Test
    fun `use violations returned by a 'ValidatableMessage'`() {
        val violation = constraintViolation {
            message = templateString { withPlaceholders = "From message" }
        }
        val message = StubValidateMessage(listOf(violation))

        Validate.violationsOf(message) shouldBe listOf(violation)
    }
}

private class StubValidateMessage(
    private val violations: List<ConstraintViolation>
) : AbstractMessage(), ValidatableMessage {

    override fun validate(parentPath: FieldPath, parentName: TypeName?): Optional<ValidationError> {
        return if (violations.isEmpty()) {
            Optional.empty()
        } else {
            Optional.of(validationError {
                constraintViolation.addAll(violations)
            })
        }
    }

    override fun getDefaultInstanceForType(): Message = this
    override fun getDescriptorForType(): Descriptor = Empty.getDescriptor()
    override fun getAllFields(): Map<FieldDescriptor, kotlin.Any> = emptyMap()
    override fun hasField(field: FieldDescriptor?): Boolean = false
    override fun getField(field: FieldDescriptor?): kotlin.Any = kotlin.Any()
    override fun getRepeatedFieldCount(field: FieldDescriptor?): Int = 0
    override fun getRepeatedField(field: FieldDescriptor?, index: Int): kotlin.Any =
        kotlin.Any()
    override fun getUnknownFields(): UnknownFieldSet = UnknownFieldSet.getDefaultInstance()
    override fun getParserForType(): Parser<out Message> = throw UnsupportedOperationException()
    override fun newBuilderForType(): Message.Builder = throw UnsupportedOperationException()
    override fun toBuilder(): Message.Builder = throw UnsupportedOperationException()
}
