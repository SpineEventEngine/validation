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

package io.spine.tools.validation.option.required

import io.spine.option.RequireOption
import io.spine.tools.compiler.Compilation
import io.spine.tools.compiler.ast.Field
import io.spine.tools.compiler.ast.File
import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.ast.name
import io.spine.tools.compiler.ast.qualifiedName
import io.spine.tools.compiler.check
import io.spine.tools.validation.option.required.RequiredFieldSupport.isSupported
import io.spine.tools.validation.FieldGroup
import io.spine.tools.validation.option.REQUIRE
import io.spine.tools.validation.fieldGroup

/**
 * Parses and validates field groups specified in the given [RequireOption].
 *
 * The class ensures the following conditions:
 *
 * 1. Each specified field is declared in the [message] type.
 * 2. Each field has a [compatible][io.spine.tools.validation.option.required.RequiredFieldSupport]
 *    field type.
 * 3. Each field group has a unique set of fields.
 * 4. Each field group is unique.
 *
 * A compilation error is reported in case of violation of any condition.
 */
internal class ParseFieldGroups(
    option: RequireOption,
    private val message: MessageType,
    private val file: File
) {
    private val groupsDefinition = option.fields
    private val messageFields = message.fieldList
    private val messageFieldNames by lazy {
        messageFields
            .map { it.name.value }
            .toSet()
    }

    /**
     * A list of parsed [FieldGroup]s.
     */
    val result by lazy {
        groupsDefinition.split(GROUPS_DELIMITER)
            .map(::toRawFieldGroup)
            .run { checkGroupsAreUnique(this) }
            .map {
                val astFields = it.fields
                    .map(::toAstField)
                    .onEach(::checkFieldType)
                fieldGroup {
                    field.addAll(astFields)
                }
            }
    }

    private fun toRawFieldGroup(definition: String): RawFieldGroup {
        val trimmedDefinition = definition.trim()
        val fieldNames = trimmedDefinition
            .split(FIELDS_DELIMITER)
            .map { it.trim() }
            .run { checkFieldsAreUnique(fieldNames = this, definition) }
        fieldNames.forEach(::checkFieldExists)
        return RawFieldGroup(trimmedDefinition, fieldNames)
    }

    private fun toAstField(fieldName: String) =
        messageFields.first { messageField ->
            messageField.name.value == fieldName
        }

    private fun checkGroupsAreUnique(groups: List<RawFieldGroup>): Set<RawFieldGroup> {
        val duplicates = groups.groupBy { it.fields }
            .filter { it.value.size > 1 }
            .flatMap { it.value }
            .map { it.definition }
            .toSet()
        Compilation.check(duplicates.isEmpty(), file, message.span) {
            "The following groups of fields listed in the `($REQUIRE)` option of" +
                    " `${message.name.qualifiedName}` appear more than once:" +
                    " `$duplicates`."
        }
        return groups.toSet()
    }

    private fun checkFieldsAreUnique(
        fieldNames: List<String>,
        groupDefinition: String
    ): Set<String> {
        val duplicates = fieldNames.groupBy { it }
            .filter { it.value.size > 1 }
            .map { it.key }
        Compilation.check(duplicates.isEmpty(), file, message.span) {
            "The `$duplicates` fields listed in the `($REQUIRE)` option of" +
                    " `${message.name.qualifiedName}` appear more than once within" +
                    " the `$groupDefinition` field group."
        }
        return fieldNames.toSet()
    }

    private fun checkFieldExists(fieldName: String) =
        Compilation.check(messageFieldNames.contains(fieldName), file, message.span) {
            "The `$fieldName` field listed in the `($REQUIRE)` option of" +
                    " `${message.name.qualifiedName}` is not declared in the message."
        }

    private fun checkFieldType(field: Field) =
        Compilation.check(field.type.isSupported(), file, message.span) {
            "The field type `${field.type.name}` of the `${field.qualifiedName}` is not supported" +
                    " by the `($REQUIRE)` option. Supported field types: messages, enums," +
                    " strings, bytes, repeated, and maps."
        }

    private companion object {

        /**
         * Separates field groups.
         */
        const val GROUPS_DELIMITER = "|"

        /**
         * Separates fields within a group.
         */
        const val FIELDS_DELIMITER = "&"
    }
}

/**
 * A field group definition along with the names of the fields it includes.
 *
 * This class is used during the validation phase of the parsing.
 *
 * @property definition The field group as was specified by a user.
 * @property fields The contained field names.
 */
private class RawFieldGroup(
    val definition: String,
    val fields: Set<String>,
)
