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

package io.spine.tools.validation.option

import io.spine.core.Subscribe
import io.spine.core.Where
import io.spine.option.GoesOption
import io.spine.server.event.Just
import io.spine.server.event.React
import io.spine.server.event.just
import io.spine.tools.compiler.Compilation
import io.spine.tools.compiler.ast.Field
import io.spine.tools.compiler.ast.FieldRef
import io.spine.tools.compiler.ast.FieldType
import io.spine.tools.compiler.ast.File
import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_BYTES
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_STRING
import io.spine.tools.compiler.ast.event.FieldOptionDiscovered
import io.spine.tools.compiler.ast.field
import io.spine.tools.compiler.ast.name
import io.spine.tools.compiler.ast.qualifiedName
import io.spine.tools.compiler.ast.ref
import io.spine.tools.compiler.ast.unpack
import io.spine.tools.compiler.check
import io.spine.tools.compiler.jvm.findField
import io.spine.tools.compiler.plugin.Reaction
import io.spine.tools.compiler.plugin.View
import io.spine.tools.compiler.type.message
import io.spine.tools.validation.GoesField
import io.spine.tools.validation.OPTION_NAME
import io.spine.tools.validation.checkPlaceholders
import io.spine.tools.validation.defaultMessage
import io.spine.tools.validation.event.GoesFieldDiscovered
import io.spine.tools.validation.event.goesFieldDiscovered
import io.spine.validation.StandardPlaceholder.FIELD_PATH
import io.spine.validation.StandardPlaceholder.FIELD_TYPE
import io.spine.validation.StandardPlaceholder.FIELD_VALUE
import io.spine.validation.StandardPlaceholder.GOES_COMPANION
import io.spine.validation.StandardPlaceholder.PARENT_TYPE

/**
 * Controls whether a field should be validated with the `(goes)` option.
 *
 * Whenever a field marked with the `(goes)` option is discovered, emits
 * [GoesFieldDiscovered] event if the following conditions are met:
 *
 * 1. The field type is supported by the option.
 * 2. The companion field is present in the message.
 * 3. The companion field and the target field are different fields.
 * 4. The companion field type is supported by the option.
 * 5. The error message does not contain unsupported placeholders.
 *
 * Any violation of the above conditions leads to a compilation error.
 */
internal class GoesReaction : Reaction<FieldOptionDiscovered>() {

    @React
    override fun whenever(
        @Where(field = OPTION_NAME, equals = GOES)
        event: FieldOptionDiscovered
    ): Just<GoesFieldDiscovered> {
        val field = event.subject
        val file = event.file
        checkFieldType(field, file)

        val option = event.option.unpack<GoesOption>()
        val declaringMessage = typeSystem.message(field.declaringType)
        val companionName = option.with
        checkFieldExists(declaringMessage, companionName, field, file)

        val companionField = declaringMessage.field(companionName)
        checkFieldsDistinct(field, companionField, file)
        checkCompanionType(companionField, file)

        val message = option.errorMsg.ifEmpty { option.descriptorForType.defaultMessage }
        message.checkPlaceholders(SUPPORTED_PLACEHOLDERS, field, file, GOES)

        return goesFieldDiscovered {
            id = field.ref
            errorMessage = message
            companion = companionField
            subject = field
        }.just()
    }
}

/**
 * A view of a field that is marked with the `(goes)` option.
 */
internal class GoesFieldView : View<FieldRef, GoesField, GoesField.Builder>() {

    @Subscribe
    fun on(e: GoesFieldDiscovered) = alter {
        errorMessage = e.errorMessage
        companion = e.companion
        subject = e.subject
    }
}

private fun checkFieldType(field: Field, file: File) =
    Compilation.check(field.type.isSupported(), file, field.span) {
        "The field type `${field.type.name}` of the `${field.qualifiedName}` field" +
                " is not supported by the `(${GOES})` option. Supported field types: messages," +
                " enums, strings, bytes, repeated, and maps."
    }

private fun checkCompanionType(companion: Field, file: File) =
    Compilation.check(companion.type.isSupported(), file, companion.span) {
        "The field type `${companion.type.name}` of the companion `${companion.qualifiedName}`" +
                " field is not supported by the `(${GOES})` option."
    }

private fun checkFieldExists(message: MessageType, companion: String, field: Field, file: File) =
    Compilation.check(message.findField(companion) != null, file, field.span) {
        "The message `${message.name.qualifiedName}` does not have `$companion` field" +
                " declared as companion of `${field.name.value}` by the `(${GOES})` option."
    }

private fun checkFieldsDistinct(field: Field, companion: Field, file: File) =
    Compilation.check(field != companion, file, field.span) {
        "The `(${GOES})` option cannot use the marked field as its own companion." +
                " Self-referencing is prohibited. Please specify another field." +
                " The invalid field: `${field.qualifiedName}`."
    }

/**
 * Tells if this [FieldType] can be validated with the `(goes)` option.
 */
private fun FieldType.isSupported(): Boolean =
    !isPrimitive || primitive in SUPPORTED_PRIMITIVES

private val SUPPORTED_PRIMITIVES = listOf(
    TYPE_STRING, TYPE_BYTES
)

private val SUPPORTED_PLACEHOLDERS = setOf(
    FIELD_PATH.value,
    FIELD_TYPE.value,
    FIELD_VALUE.value,
    GOES_COMPANION.value,
    PARENT_TYPE.value,
)
