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
import com.google.protobuf.Descriptors
import com.google.protobuf.Empty
import com.google.protobuf.Message
import com.google.protobuf.Parser
import com.google.protobuf.UnknownFieldSet
import io.kotest.matchers.optional.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.spine.base.FieldPath
import io.spine.type.TypeName
import java.util.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`ValidatableMessage` should")
internal class ValidatableMessageSpec {

    @Test
    fun `provide a default 'validate' method`() {
        val message = StubValidatableMessage()
        message.validate().shouldBeEmpty()

        message.capturedPath shouldBe FieldPath.getDefaultInstance()
        message.capturedName shouldBe null
    }
}

/**
 * A stub implementation of [ValidatableMessage] for testing the default [validate] method.
 */
private class StubValidatableMessage : AbstractMessage(), ValidatableMessage {

    var capturedPath: FieldPath? = null
    var capturedName: TypeName? = null

    override fun validate(parentPath: FieldPath, parentName: TypeName?): Optional<ValidationError> {
        capturedPath = parentPath
        capturedName = parentName
        return Optional.empty()
    }

    override fun getDefaultInstanceForType(): Message = this
    override fun getDescriptorForType(): Descriptors.Descriptor = Empty.getDescriptor()
    override fun getAllFields(): Map<Descriptors.FieldDescriptor, Any> = emptyMap()
    override fun hasField(field: Descriptors.FieldDescriptor?): Boolean = false
    override fun getField(field: Descriptors.FieldDescriptor?): Any = Any()
    override fun getRepeatedFieldCount(field: Descriptors.FieldDescriptor?): Int = 0
    override fun getRepeatedField(field: Descriptors.FieldDescriptor?, index: Int): Any = Any()
    override fun getUnknownFields(): UnknownFieldSet = UnknownFieldSet.getDefaultInstance()
    override fun getParserForType(): Parser<out Message> = throw UnsupportedOperationException()
    override fun newBuilderForType(): Message.Builder = throw UnsupportedOperationException()
    override fun toBuilder(): Message.Builder = throw UnsupportedOperationException()
}
