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

package io.spine.validation.given

import com.google.protobuf.ByteString
import com.google.protobuf.CodedOutputStream
import com.google.protobuf.Descriptors.FieldDescriptor
import com.google.protobuf.Message
import com.google.protobuf.Parser
import io.spine.test.validate.AggregateState
import io.spine.test.validate.AggregateStateOrBuilder
import io.spine.validation.FieldAwareMessage
import java.io.IOException
import java.io.OutputStream

/**
 * Creates stub [AggregateState] instance.
 */
internal fun msg(): AggregateState {
    return AggregateState.newBuilder()
        .setEntityId("entity ID")
        .setAnotherId("another ID")
        .build()
}

/**
 * A wrapper that has errors implementing [readValue].
 */
internal class BrokenFieldAware(
    delegate: AggregateState
) : AggregateStateProxy(delegate), FieldAwareMessage {

    override fun readValue(field: FieldDescriptor): Any {
        // Error here. The `field.getIndex()` value is not taken into account at all.
        return entityId
    }
}

/**
 * A wrapper that properly implements [readValue].
 */
internal class FieldAwareMsg(
    delegate: AggregateState
) : AggregateStateProxy(delegate), FieldAwareMessage {

    override fun readValue(field: FieldDescriptor): Any =
        when (val index = field.index) {
            0 -> entityId
            1 -> anotherId
            else -> error(
                "Wrong field index `$index` passed when reading values of `AggregateState`."
            )
        }
}

/**
 * A wrapper of [AggregateState] message, which acts close to a real message by delegating
 * the calls to the wrapped instance, and allows extending itself.
 *
 * Descendants of this class also implement [io.spine.validation.FieldAwareMessage] mixin
 * interface in test scenarios.
 */
internal open class AggregateStateProxy(
    private val delegate: AggregateState
) : AggregateStateOrBuilder by delegate, Message {

    /* We cannot use the delegation via `by` for `Message` because we already used it
       for `AggregateStateOrBuilder`. So, we do it directly via the property. */

    @Throws(IOException::class)
    override fun writeTo(output: CodedOutputStream) = delegate.writeTo(output)
    override fun getSerializedSize(): Int = delegate.serializedSize
    override fun getParserForType(): Parser<out Message> = delegate.parserForType
    override fun toByteString(): ByteString = delegate.toByteString()
    override fun toByteArray(): ByteArray = delegate.toByteArray()
    @Throws(IOException::class)
    override fun writeTo(output: OutputStream) = delegate.writeTo(output)
    override fun writeDelimitedTo(output: OutputStream) = delegate.writeDelimitedTo(output)
    override fun newBuilderForType(): Message.Builder = delegate.newBuilderForType()
    override fun toBuilder(): Message.Builder = delegate.toBuilder()
}
