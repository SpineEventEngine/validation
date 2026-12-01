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

import io.spine.core.Subscribe
import io.spine.core.Where
import io.spine.option.IfMissingOption
import io.spine.option.OptionsProto.ifMissing
import io.spine.option.OptionsProto.required
import io.spine.server.event.Just
import io.spine.server.event.NoReaction
import io.spine.server.event.React
import io.spine.server.event.asA
import io.spine.server.event.just
import io.spine.server.tuple.EitherOf2
import io.spine.tools.compiler.Compilation
import io.spine.tools.compiler.ast.Field
import io.spine.tools.compiler.ast.FieldRef
import io.spine.tools.compiler.ast.FieldType
import io.spine.tools.compiler.ast.File
import io.spine.tools.compiler.ast.TypeName
import io.spine.tools.compiler.ast.boolValue
import io.spine.tools.compiler.ast.event.FieldOptionDiscovered
import io.spine.tools.compiler.ast.isList
import io.spine.tools.compiler.ast.isMap
import io.spine.tools.compiler.ast.name
import io.spine.tools.compiler.ast.qualifiedName
import io.spine.tools.compiler.ast.ref
import io.spine.tools.compiler.ast.unpack
import io.spine.tools.compiler.check
import io.spine.tools.compiler.plugin.Reaction
import io.spine.tools.compiler.plugin.View
import io.spine.tools.validation.OPTION_NAME
import io.spine.tools.validation.RequiredField
import io.spine.tools.validation.checkPlaceholders
import io.spine.tools.validation.defaultErrorMessage
import io.spine.tools.validation.event.IfMissingOptionDiscovered
import io.spine.tools.validation.event.RequiredFieldDiscovered
import io.spine.tools.validation.event.ifMissingOptionDiscovered
import io.spine.tools.validation.event.requiredFieldDiscovered
import io.spine.tools.validation.option.IF_MISSING
import io.spine.tools.validation.option.REQUIRED
import io.spine.tools.validation.option.checkPrimaryApplied
import io.spine.tools.validation.option.required.RequiredFieldSupport.isSupported
import io.spine.validation.StandardPlaceholder.FIELD_PATH
import io.spine.validation.StandardPlaceholder.FIELD_TYPE
import io.spine.validation.StandardPlaceholder.PARENT_TYPE

/**
 * Controls whether a field should be validated as `(required)`.
 *
 * Whenever a field marked with the `(required)` option is discovered, emits
 * [RequiredFieldDiscovered] event if the following conditions are met:
 *
 * 1. The field type is supported by the option.
 * 2. The field type is not `google.protobuf.Empty`, nor a `repeated` of `Empty`,
 *    nor a `map` with `Empty` values.
 * 3. The option value is `true`.
 *
 * If (1) or (2) is violated, the reaction reports a compilation error.
 *
 * Violation of (3) means that the `(required)` option is applied correctly,
 * but effectively disabled. [RequiredFieldDiscovered] is not emitted for
 * disabled options. In this case, the reaction emits [NoReaction] meaning
 * that the option is ignored.
 *
 * Note that this reaction is responsible only for fields explicitly marked with
 * the validation option. There are other reactions that handle implicitly
 * required fields, i.e., ID fields in entities and signal messages.
 */
internal class RequiredReaction : Reaction<FieldOptionDiscovered>() {

    @React
    override fun whenever(
        @Where(field = OPTION_NAME, equals = REQUIRED)
        event: FieldOptionDiscovered,
    ): EitherOf2<RequiredFieldDiscovered, NoReaction> {
        val field = event.subject
        val file = event.file
        checkFieldType(field, file)
        checkFieldIsNotEmpty(field, file)

        if (!event.option.boolValue) {
            return ignore()
        }

        val defaultMessage = defaultErrorMessage<IfMissingOption>()
        return requiredFieldDiscovered {
            id = field.ref
            subject = field
            defaultErrorMessage = defaultMessage
        }.asA()
    }
}

/**
 * Controls whether the `(if_missing)` option is applied correctly.
 *
 * Whenever a field marked with the `(if_missing)` option is discovered, emits
 * [IfMissingOptionDiscovered] event if the following conditions are met:
 *
 * 1. The target field is also marked with the `(required)` option.
 * 2. The specified error message template does not contain placeholders
 * not supported by the option.
 *
 * A compilation error is reported in case of violation of any condition.
 */
internal class IfMissingReaction : Reaction<FieldOptionDiscovered>() {

    @React
    override fun whenever(
        @Where(field = OPTION_NAME, equals = IF_MISSING)
        event: FieldOptionDiscovered
    ): Just<IfMissingOptionDiscovered> {
        val field = event.subject
        val file = event.file
        ifMissing.checkPrimaryApplied(required, field, file)

        val option = event.option.unpack<IfMissingOption>()
        val message = option.errorMsg
        message.checkPlaceholders(SUPPORTED_PLACEHOLDERS, field, file, IF_MISSING)

        return ifMissingOptionDiscovered {
            id = field.ref
            customErrorMessage = message
        }.just()
    }
}

private fun checkFieldType(field: Field, file: File) =
    Compilation.check(field.type.isSupported(), file, field.span) {
        "The field type `${field.type.name}` of the `${field.qualifiedName}` is not supported" +
                " by the `($REQUIRED)` option. Supported field types: messages, enums," +
                " strings, bytes, repeated, and maps."
    }

private fun checkFieldIsNotEmpty(field: Field, file: File) =
    Compilation.check(!field.type.refersToEmpty(), file, field.span) {
        "The field `${field.qualifiedName}` of type `${field.type.name}` cannot be marked" +
                " as `($REQUIRED)` because `google.protobuf.Empty` has no fields and its" +
                " instances are always equal to the default value."
    }

/**
 * Tells if this [FieldType] is `google.protobuf.Empty`, a `repeated` of `Empty`,
 * or a `map` with `Empty` values.
 */
private fun FieldType.refersToEmpty(): Boolean = when {
    isMessage -> message.isProtobufEmpty
    isList -> list.isMessage && list.message.isProtobufEmpty
    isMap -> map.valueType.isMessage && map.valueType.message.isProtobufEmpty
    else -> false
}

private val TypeName.isProtobufEmpty: Boolean
    get() = packageName == "google.protobuf" && simpleName == "Empty"

private val SUPPORTED_PLACEHOLDERS = setOf(
    FIELD_PATH.value,
    FIELD_TYPE.value,
    PARENT_TYPE.value,
)

/**
 * A view of a field that is marked with `(required) = true` option.
 */
internal class RequiredFieldView : View<FieldRef, RequiredField, RequiredField.Builder>() {

    @Subscribe
    fun on(e: RequiredFieldDiscovered) {
        val currentMessage = state().errorMessage
        val message = currentMessage.ifEmpty { e.defaultErrorMessage }
        alter {
            subject = e.subject
            errorMessage = message
        }
    }

    @Subscribe
    fun on(e: IfMissingOptionDiscovered) = alter {
        errorMessage = e.customErrorMessage
    }
}
