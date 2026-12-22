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
import com.google.protobuf.Message
import com.google.protobuf.Parser
import com.google.protobuf.StringValue
import com.google.protobuf.UnknownFieldSet
import io.kotest.matchers.shouldBe
import io.spine.base.FieldPath
import io.spine.type.TypeName
import java.util.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("Validation extensions for `Message` should")
internal class MessageExtensionsSpec {

    @Test
    fun `delegate 'checkValid' to 'Validate_check'`() {
        val message = CopyableValidatableMessage("valid")

        message.checkValid() shouldBe message
    }

    @Test
    fun `copy validatable messages through their validating builder`() {
        val message = CopyableValidatableMessage("initial")

        val copied = message.copy<CopyableValidatableMessage, CopyableValidatingBuilder> {
            value = "changed"
        }

        copied.value shouldBe "changed"
    }

    @Test
    @Suppress("DEPRECATION")
    fun `delegate deprecated 'vBuild' to 'build'`() {
        val builder = CopyableValidatingBuilder("built")

        builder.vBuild().value shouldBe "built"
    }
}

private class CopyableValidatableMessage(
    val value: String
) : AbstractMessage(), ValidatableMessage {

    override fun validate(parentPath: FieldPath, parentName: TypeName?): Optional<ValidationError> =
        Optional.empty()

    override fun getDefaultInstanceForType(): Message = CopyableValidatableMessage("")
    override fun getDescriptorForType(): Descriptor = StringValue.getDescriptor()
    override fun getAllFields(): Map<FieldDescriptor, Any> = mapOf(valueField to value)
    override fun hasField(field: FieldDescriptor?): Boolean = field == valueField
    override fun getField(field: FieldDescriptor?): Any = value
    override fun getRepeatedFieldCount(field: FieldDescriptor?): Int = 0
    override fun getRepeatedField(field: FieldDescriptor?, index: Int): Any = Any()
    override fun getUnknownFields(): UnknownFieldSet = UnknownFieldSet.getDefaultInstance()
    override fun getParserForType(): Parser<out Message> = throw UnsupportedOperationException()
    override fun newBuilderForType(): Message.Builder = CopyableValidatingBuilder()
    override fun toBuilder(): Message.Builder = CopyableValidatingBuilder(value)

    companion object {
        val valueField: FieldDescriptor =
            StringValue.getDescriptor().findFieldByName("value")
    }
}

private class CopyableValidatingBuilder(
    var value: String = ""
) : AbstractMessage.Builder<CopyableValidatingBuilder>(),
    ValidatingBuilder<CopyableValidatableMessage> {

    override fun build(): CopyableValidatableMessage = CopyableValidatableMessage(value)
    override fun buildPartial(): CopyableValidatableMessage = CopyableValidatableMessage(value)
    override fun clone(): CopyableValidatingBuilder = CopyableValidatingBuilder(value)
    override fun isInitialized(): Boolean = true
    override fun getDescriptorForType(): Descriptor = StringValue.getDescriptor()

    override fun newBuilderForField(field: FieldDescriptor): Message.Builder =
        CopyableValidatingBuilder()

    override fun setField(
        field: FieldDescriptor,
        value: Any
    ): CopyableValidatingBuilder {
        this.value = value as String
        return this
    }

    override fun clearField(field: FieldDescriptor): CopyableValidatingBuilder {
        value = ""
        return this
    }

    override fun setRepeatedField(
        field: FieldDescriptor,
        index: Int,
        value: Any
    ): CopyableValidatingBuilder = this

    override fun addRepeatedField(
        field: FieldDescriptor,
        value: Any
    ): CopyableValidatingBuilder = this

    override fun setUnknownFields(unknownFields: UnknownFieldSet): CopyableValidatingBuilder = this
    override fun getDefaultInstanceForType(): Message = CopyableValidatableMessage("")
    override fun getAllFields(): Map<FieldDescriptor, Any> =
        mapOf(CopyableValidatableMessage.valueField to value)

    override fun hasField(field: FieldDescriptor?): Boolean =
        field == CopyableValidatableMessage.valueField

    override fun getField(field: FieldDescriptor?): Any = value
    override fun getRepeatedFieldCount(field: FieldDescriptor?): Int = 0
    override fun getRepeatedField(field: FieldDescriptor?, index: Int): Any = Any()
    override fun getUnknownFields(): UnknownFieldSet = UnknownFieldSet.getDefaultInstance()
}
