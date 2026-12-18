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

package io.spine.tools.validation.bound

import io.spine.tools.compiler.Compilation
import io.spine.tools.compiler.ast.Field
import io.spine.tools.compiler.ast.FieldType
import io.spine.tools.compiler.ast.File
import io.spine.tools.compiler.ast.PrimitiveType
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_DOUBLE
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_FIXED32
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_FIXED64
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_FLOAT
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_INT32
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_INT64
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_SFIXED32
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_SFIXED64
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_SINT32
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_SINT64
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_UINT32
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_UINT64
import io.spine.tools.compiler.ast.isList
import io.spine.tools.compiler.ast.name
import io.spine.tools.compiler.ast.qualifiedName
import io.spine.tools.compiler.check

/**
 * Determines whether the field type can be validated with a range-constraining option.
 */
internal object BoundFieldSupport {

    /**
     * Ensures the range-constraining option is applied to a field of a numeric type.
     *
     * If not, the method reports a compilation error.
     *
     * @param [field] The field to check.
     * @param [file] The file where the field is declared.
     * @param [option] The name of the option initiated the check.
     */
    internal fun checkFieldType(field: Field, file: File, option: String): PrimitiveType {
        val primitive = field.type.extractPrimitive()
        Compilation.check(primitive in numericPrimitives, file, field.span) {
            """
            The `($option)` option was applied to a filed of an unsupported type.
            Target field: `${field.qualifiedName}`.
            Field type: `${field.type.name}`.
            Supported field types: floating-point and integer numbers (including repeated fields).
            """.trimIndent()
        }
        return primitive!!
    }

    /**
     * Enumerates all numeric primitive field types.
     */
    internal val numericPrimitives = listOf(
        TYPE_FLOAT, TYPE_DOUBLE,
        TYPE_INT32, TYPE_INT64,
        TYPE_UINT32, TYPE_UINT64,
        TYPE_SINT32, TYPE_SINT64,
        TYPE_FIXED32, TYPE_FIXED64,
        TYPE_SFIXED32, TYPE_SFIXED64,
    )
}

/**
 * Extracts a primitive type if this [FieldType] is singular or repeated field.
 *
 * Note that the option does not support maps, so we cannot use a similar extension
 * from ProtoData.
 */
private fun FieldType.extractPrimitive(): PrimitiveType? = when {
    isPrimitive -> primitive
    isList -> list.primitive
    else -> null
}
