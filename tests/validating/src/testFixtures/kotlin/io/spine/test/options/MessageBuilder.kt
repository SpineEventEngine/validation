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

package io.spine.test.options

import com.google.protobuf.Descriptors.Descriptor
import com.google.protobuf.Descriptors.FieldDescriptor
import com.google.protobuf.DynamicMessage
import com.google.protobuf.Message
import com.google.protobuf.Message.Builder
import com.google.protobuf.ProtocolMessageEnum

/**
 * Sets the given [field] with a [value] adapted to the field's expected type.
 *
 * The provided [value] can be converted to ensure compatibility with
 * the field's [descriptor][FieldDescriptor]'s requirements.
 *
 * The following conversions take place:
 *
 * - [Map] becomes a list of [MapEntry][com.google.protobuf.MapEntry].
 * - Enum constant becomes [EnumValueDescriptor][com.google.protobuf.Descriptors.EnumValueDescriptor].
 *
 * Other values are passed as is.
 *
 * @param field The descriptor of the field to be set.
 * @param value The value to assign for the field.
 *
 * @see adaptedValue
 */
fun Builder.set(field: FieldDescriptor, value: Any): Builder {
    val adapted = adaptedValue(field, value)
    return setField(field, adapted)
}

/**
 * Adapts the provided [value] to the [field] descriptor, so that
 * it is compatible with [Message.Builder.setField] method.
 *
 * To be used with the mentioned method, the value must be of the correct type
 * for this field, that is, the same type that [Message.getField] returns.
 */
private fun adaptedValue(field: FieldDescriptor, value: Any): Any =
    when (value) {
        is Map<*, *> -> value.map { field.messageType.newMapEntry(it.key, it.value) }
        is ProtocolMessageEnum -> value.valueDescriptor
        else -> value
    }

/**
 * Creates a map entry for the given message [Descriptor].
 *
 * Entries are created using a [DynamicMessage]. We cannot create such entries
 * directly because it is a private inner class within generated messages.
 */
private fun Descriptor.newMapEntry(key: Any?, value: Any?) =
    DynamicMessage.newBuilder(this)
        .setField(findFieldByName("key"), key)
        .setField(findFieldByName("value"), value)
        .build()
