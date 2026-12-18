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

@file:JvmName("ConstraintViolations")

package io.spine.tools.validation.java.expression

import io.spine.base.FieldPath
import io.spine.tools.compiler.jvm.ClassName
import io.spine.tools.compiler.jvm.Expression
import io.spine.tools.compiler.jvm.newBuilder
import io.spine.tools.compiler.jvm.packToAny
import io.spine.validation.ConstraintViolation
import io.spine.string.TemplateString

/**
 * Yields an expression that creates a new instance of [ConstraintViolation]
 * with the given parameters.
 *
 * @param errorMessage The error message template string.
 * @param typeName The message type being validated. In the case of in-depth validation,
 *  contains the root message name.
 * @param fieldPath The path to the field containing an invalid value, if any.
 *   For example, the `(require)` option uses `null` for this parameter because
 *   it is a message-wide option.
 * @param fieldValue The field value that violated the constraint, if any.
 *   For example, the `(required)` option uses `null` for this parameter because
 *   the invalid field value for this option is the field type's default value,
 *   which is treated as "no value" at all.
 */
public fun constraintViolation(
    errorMessage: Expression<TemplateString>,
    typeName: Expression<String>,
    fieldPath: Expression<FieldPath>?,
    fieldValue: Expression<*>?
): Expression<ConstraintViolation> {
    var builder = ClassName(ConstraintViolation::class).newBuilder()
        .chainSet("message", errorMessage)
        .chainSet("type_name", typeName)
    fieldPath?.let {
        builder = builder.chainSet("field_path", fieldPath)
    }
    fieldValue?.let {
        builder = builder.chainSet("field_value", fieldValue.packToAny())
    }
    return builder.chainBuild()
}

