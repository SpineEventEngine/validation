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

package io.spine.tools.validation.java.expression

import io.spine.string.ti
import io.spine.tools.compiler.ast.Field
import io.spine.tools.compiler.ast.FieldType
import io.spine.tools.compiler.ast.PrimitiveType
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_BYTES
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_STRING
import io.spine.tools.compiler.ast.isList
import io.spine.tools.compiler.ast.isMap
import io.spine.tools.compiler.ast.isSingular
import io.spine.tools.compiler.ast.name
import io.spine.tools.compiler.ast.toFieldType
import io.spine.tools.compiler.jvm.Expression
import io.spine.tools.compiler.jvm.ReadVar
import io.spine.tools.compiler.jvm.call

/**
 * Returns an expression that converts the provided field [value] to a string.
 *
 * See [FieldType.stringValueOf] for details upon how the value is converted.
 *
 * @throws IllegalStateException if the field type is not supported.
 */
public fun Field.stringValueOf(value: Expression<*>): Expression<String> =
    type.stringValueOf(value)

/**
 * Returns an expression that converts the provided field [value] to a string.
 *
 * Depending on this [FieldType], different conversion rules take place.
 *
 * **Singular types**:
 *
 * - If a [Message][com.google.protobuf.Message]: [toCompactJson][io.spine.type.toCompactJson]
 *   is used.
 * - If an enum: `toString()` is used.
 * - If a primitive:
 *      - `string`: used as-is.
 *      - `bytes`: `toString()` is used.
 *      - Other primitives: converted via `String.valueOf(...)`.
 *
 * **List types**:
 *
 * Each element is converted as a singular type and `toString()`
 * is invoked for the resulting list.
 *
 * **Map types**:
 *
 * Keys are assumed to be either integers or strings (Protobuf restriction)
 * and are stringified directly.
 *
 * Each map value is converted as a singular type and `toString()`
 * is invoked for the resulting map.
 *
 * @throws IllegalStateException if the field type is not supported.
 */
public fun FieldType.stringValueOf(value: Expression<*>): Expression<String> =
    when {
        isSingular -> stringifySingular(value)
        isList -> {
            val itemType = list.toFieldType()
            val stringifyItem = itemType.stringifySingular(ReadVar<Any?>("e"))
            Expression(
                """
                $value.stream()
                    .map(e -> $stringifyItem)
                    .toList()
                    .toString()
                """.trimIndent()
            )
        }
        isMap -> {
            val valueType = map.valueType.toFieldType()
            val stringifyValue = valueType.stringifySingular(ReadVar<Any?>("entry.getValue()"))
            Expression(
                """
                $value.entrySet().stream()
                        .collect($CollectorsClass.toMap(
                            $MapClass.Entry::getKey,
                            entry -> $stringifyValue,
                            (v1, v2) -> v1, // We don't expect key duplicate keys here.
                            $LinkedHashMapClass::new
                        ))
                        .toString()
                """.trimIndent()
            )
        }
        else -> unsupportedFieldType(value)
    }

private fun FieldType.stringifySingular(value: Expression<*>) = when {
    isMessage -> JsonExtensionsClass.call("toCompactJson", value)
    isEnum -> value.stringify()
    isPrimitive -> value.stringifyPrimitive(primitive)
    else -> unsupportedFieldType(value)
}

@Suppress("UNCHECKED_CAST") // Casting string field's value to `String` is safe.
private fun Expression<*>.stringifyPrimitive(primitive: PrimitiveType) =
    when (primitive) {
        TYPE_STRING -> this as Expression<String>
        TYPE_BYTES -> stringify()
        else -> StringClass.call("valueOf", this)
    }

private fun FieldType.unsupportedFieldType(value: Expression<*>): Nothing = error(
    """
    Cannot convert `$value` expression to `Expression<String>`.
    Unsupported field type: `${name}`.
    """.ti()
)
