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

import io.spine.base.FieldPath
import io.spine.string.qualified
import io.spine.string.qualifiedClassName
import io.spine.string.simply
import io.spine.string.ti

/**
 * One-to-one Kotlin representation of [NumericBound].
 *
 * We would like to have a Kotlin counterpart because of [UInt] and [ULong] types.
 *
 * It eases the implementation of parsing and comparisons for such bounds.
 * Otherwise, we would have to care for special cases with unsigned types
 * (which come just as `int` and `long` from Protobuf) when parsing and comparing them.
 *
 * With this data class, Kotlin unsigned classes do it for us.
 *
 * @param value The value of this bound. It can be any implementation of [Number],
 *   [UInt] or [ULong] (they don't extend [Number]) and [FieldPath] for field-based bounds.
 * @param exclusive Specifies whether this bound is exclusive.
 */
internal data class KNumericBound(
    val value: Any,
    val exclusive: Boolean
) : Comparable<KNumericBound> {

    override fun compareTo(other: KNumericBound): Int {
        val otherValue = other.value
        if (otherValue::class != value::class) {
            error(
                """
                Cannot compare two numeric bounds with different value types.
                `${qualified<KNumericBound>()}` stores a bound value as `${simply<Any>()}`.
                In order to compare two numeric bounds their `value::class` must be the same.
                Type of this instance value: `${value.qualifiedClassName}`.
                Type of the other value: `${otherValue.qualifiedClassName}`.
                """.ti()
            )
        }
        return when (value) {
            is Float -> value.compareTo(otherValue as Float)
            is Double -> value.compareTo(otherValue as Double)
            is Int -> value.compareTo(otherValue as Int)
            is Long -> value.compareTo(otherValue as Long)
            is UInt -> value.compareTo(otherValue as UInt)
            is ULong -> value.compareTo(otherValue as ULong)
            else -> error(
                """
                `${qualified<KNumericBound>()}` does not support comparison of non-numeric bounds.
                Only numeric values can be compared.
                The type of the bound: `${value.qualifiedClassName}`.
                """.ti()
            )
        }
    }
}

/**
 * Creates an instance of [NumericBound] from this [KNumericBound].
 */
internal fun KNumericBound.toProto(): NumericBound {
    val builder = NumericBound.newBuilder()
        .setExclusive(exclusive)
    when (value) {
        is Int -> builder.setInt32Value(value)
        is Double -> builder.setDoubleValue(value)
        is Long -> builder.setInt64Value(value)
        is Float -> builder.setFloatValue(value)

        // The resulting `int` value will have the same binary representation as `UInt` value.
        is UInt -> builder.setUint32Value(value.toInt())

        // The resulting `long` value will have the same binary representation as `ULong` value.
        is ULong -> builder.setUint64Value(value.toLong())

        is FieldPath -> builder.setFieldValue(value)

        else -> error(
            """
            Cannot convert `${qualified<KNumericBound>()}` to its Protobuf counterpart: `${simply<NumericBound>()}`.
            `${simply<KNumericBound>()}` contains a value of unsupported type.
            The type of the value: `${value.qualifiedClassName}`.
            The value itself: `$value`.
            """.ti()
        )
    }
    return builder.build()
}
