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

package io.spine.tools.validation.java.setonce

import io.spine.base.FieldPath
import io.spine.tools.compiler.ast.Field
import io.spine.tools.compiler.ast.name
import io.spine.tools.compiler.ast.qualifiedName
import io.spine.tools.compiler.jvm.ClassName
import io.spine.tools.compiler.jvm.Expression
import io.spine.tools.compiler.jvm.StringLiteral
import io.spine.tools.compiler.jvm.newBuilder
import io.spine.tools.validation.java.expression.constraintViolation
import io.spine.tools.validation.java.expression.templateString
import io.spine.tools.validation.option.IF_SET_AGAIN
import io.spine.validation.ConstraintViolation
import io.spine.string.Placeholder
import io.spine.validation.StandardPlaceholder.FIELD_PATH
import io.spine.validation.StandardPlaceholder.FIELD_PROPOSED_VALUE
import io.spine.validation.StandardPlaceholder.FIELD_TYPE
import io.spine.validation.StandardPlaceholder.FIELD_VALUE
import io.spine.validation.StandardPlaceholder.PARENT_TYPE

/**
 * Builds a [ConstraintViolation] instance for the given field.
 *
 * @param errorTemplate The error message template.
 * @param field The field, which was attempted to set twice.
 */
internal class SetOnceConstraintViolation(
    private val errorTemplate: String,
    field: Field
) {

    private val fieldName = field.name.value
    private val fieldType = field.type.name
    private val declaringType = StringLiteral(field.declaringType.qualifiedName)

    /**
     * Builds an expression that returns a new instance of [ConstraintViolation]
     * with the given values.
     *
     * @param currentValue The current field value as string.
     * @param newValue The proposed new value as string.
     * @param payload The violated value to be packed as Protobuf `Any` and set for
     *  [ConstraintViolation.getFieldValue] property. Usually, it is just [newValue].
     *  But for some field types, some conversion may take place.
     */
    fun withValues(
        currentValue: Expression<String>,
        newValue: Expression<String>,
        payload: Expression<*> = newValue
    ): Expression<ConstraintViolation> {
        val placeholders = supportedPlaceholders(currentValue, newValue)
        val errorMessage = templateString(errorTemplate, placeholders, IF_SET_AGAIN)
        val fieldPath = ClassName(FieldPath::class).newBuilder()
            .chainAdd("field_name", StringLiteral(fieldName))
            .chainBuild<FieldPath>()
        return constraintViolation(errorMessage, declaringType, fieldPath, payload)
    }

    /**
     * Determines the value for each of the supported `(set_once)` placeholders.
     */
    private fun supportedPlaceholders(
        currentValue: Expression<String>,
        newValue: Expression<String>
    ): Map<Placeholder, Expression<String>> = mapOf(
        FIELD_PATH.value to StringLiteral(fieldName),
        FIELD_TYPE.value to StringLiteral(fieldType),
        FIELD_VALUE.value to currentValue,
        FIELD_PROPOSED_VALUE.value to newValue,
        PARENT_TYPE.value to declaringType
    )
}
