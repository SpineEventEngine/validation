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

import com.google.protobuf.ByteString
import com.google.protobuf.Message
import io.spine.type.toCompactJson

/**
 * Converts this [Any] to a string suitable for placeholder substitution
 * in error messages.
 *
 * The method performs conversion similarly to
 * [stringValueOf][io.spine.validation.jvm.expression.stringValueOf] function,
 * which generators use to prepare placeholder values. We cannot re-use the original
 * function because it operates upon Java expressions rather than runtime objects.
 */
internal fun Any?.asPlaceholderValue(): String = when (this) {

    is Message -> toCompactJson()

    // We don't need `ByteString` to be handled as `Iterable<Byte>`.
    is ByteString -> toString()

    is Iterable<*> -> map { it.asPlaceholderValue() }.toString()

    is Map<*, *> -> mapValues { (_, value) -> value.asPlaceholderValue() }.toString()

    else -> toString()
}
