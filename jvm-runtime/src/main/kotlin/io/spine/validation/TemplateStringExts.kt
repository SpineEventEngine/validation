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

import io.spine.code.proto.FieldDeclaration
import io.spine.string.TemplateString
import io.spine.validation.StandardPlaceholder.FIELD_PATH
import io.spine.validation.StandardPlaceholder.FIELD_TYPE
import io.spine.validation.StandardPlaceholder.GOES_COMPANION
import io.spine.validation.StandardPlaceholder.PARENT_TYPE
import io.spine.validation.StandardPlaceholder.REGEX_PATTERN

/**
 * Fills in the fields-related placeholders from the given [field] declaration.
 *
 * This method sets the values for the following placeholders:
 *
 * 1. [FIELD_PATH].
 * 2. [FIELD_TYPE].
 * 3. [PARENT_TYPE].
 */
public fun TemplateString.Builder.withField(field: FieldDeclaration): TemplateString.Builder =
    putPlaceholderValue(FIELD_PATH.value.name, field.name().value)
        .putPlaceholderValue(FIELD_TYPE.value.name, field.javaTypeName())
        .putPlaceholderValue(PARENT_TYPE.value.name, field.declaringType().name().value)

/**
 * Fills in the value for [GOES_COMPANION] placeholder.
 */
public fun TemplateString.Builder.withCompanion(field: FieldDeclaration): TemplateString.Builder =
    putPlaceholderValue(GOES_COMPANION.value.name, field.name().value)

/**
 * Fills in the value for [REGEX_PATTERN] placeholder.
 */
public fun TemplateString.Builder.withRegex(regex: String): TemplateString.Builder =
    putPlaceholderValue(REGEX_PATTERN.value.name, regex)
