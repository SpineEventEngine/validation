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
import io.spine.option.IfSetAgainOption
import io.spine.option.OptionsProto.ifSetAgain
import io.spine.option.OptionsProto.setOnce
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
import io.spine.tools.validation.SetOnceField
import io.spine.tools.validation.checkPlaceholders
import io.spine.tools.validation.defaultErrorMessage
import io.spine.tools.validation.event.IfSetAgainOptionDiscovered
import io.spine.tools.validation.event.SetOnceFieldDiscovered
import io.spine.tools.validation.event.ifSetAgainOptionDiscovered
import io.spine.tools.validation.event.setOnceFieldDiscovered
import io.spine.validation.StandardPlaceholder.FIELD_PATH
import io.spine.validation.StandardPlaceholder.FIELD_PROPOSED_VALUE
import io.spine.validation.StandardPlaceholder.FIELD_TYPE
import io.spine.validation.StandardPlaceholder.FIELD_VALUE
import io.spine.validation.StandardPlaceholder.PARENT_TYPE

/**
 * Controls whether a field should be validated with the `(set_once)` option.
 *
 * Whenever a field marked with `(set_once)` option is discovered, emits
 * [SetOnceFieldDiscovered] event if the following conditions are met:
 *
 * 1. The field type is supported by the option.
 * 2. The option value is `true`.
 *
 * If (1) is violated, the reaction reports a compilation error.
 *
 * Violation of (2) means that the `(set_once)` option is applied correctly,
 * but effectively disabled. [SetOnceFieldDiscovered] is not emitted for
 * disabled options. In this case, the reaction emits [NoReaction] meaning
 * that the option is ignored.
 */
internal class SetOnceReaction : Reaction<FieldOptionDiscovered>() {

    @React
    override fun whenever(
        @Where(field = OPTION_NAME, equals = SET_ONCE)
        event: FieldOptionDiscovered
    ): EitherOf2<SetOnceFieldDiscovered, NoReaction> {
        val field = event.subject
        val file = event.file
        checkFieldType(field, file)

        if (!event.option.boolValue) {
            return ignore()
        }

        val defaultMessage = defaultErrorMessage<IfSetAgainOption>()
        return setOnceFieldDiscovered {
            id = field.ref
            subject = field
            defaultErrorMessage = defaultMessage
        }.asA()
    }
}

/**
 * Controls whether the `(if_set_again)` option is applied correctly.
 *
 * Whenever a field marked with the `(if_set_again)` option is discovered,
 * emits [IfSetAgainOptionDiscovered] event if the following conditions are met:
 *
 * 1. The target field is also marked with the `(set_once)` option.
 * 2. The specified error message template does not contain placeholders
 * not supported by the option.
 *
 * A compilation error is reported in case of violation of any condition.
 */
internal class IfSetAgainReaction : Reaction<FieldOptionDiscovered>() {

    @React
    override fun whenever(
        @Where(field = OPTION_NAME, equals = IF_SET_AGAIN)
        event: FieldOptionDiscovered
    ): Just<IfSetAgainOptionDiscovered> {
        val field = event.subject
        val file = event.file
        ifSetAgain.checkPrimaryApplied(setOnce, field, file)

        val option = event.option.unpack<IfSetAgainOption>()
        val message = option.errorMsg
        message.checkPlaceholders(SUPPORTED_PLACEHOLDERS, field, file, IF_SET_AGAIN)

        return ifSetAgainOptionDiscovered {
            id = field.ref
            customErrorMessage = message
        }.just()
    }
}

/**
 * A view of a field that is marked with `(set_once) = true` option.
 */
internal class SetOnceFieldView : View<FieldRef, SetOnceField, SetOnceField.Builder>() {

    @Subscribe
    fun on(e: SetOnceFieldDiscovered) {
        val currentMessage = state().errorMessage
        val message = currentMessage.ifEmpty { e.defaultErrorMessage }
        alter {
            subject = e.subject
            errorMessage = message
        }
    }

    @Subscribe
    fun on(e: IfSetAgainOptionDiscovered) = alter {
        errorMessage = e.customErrorMessage
    }
}

private fun checkFieldType(field: Field, file: File) =
    Compilation.check(field.type.isSupported(), file, field.span) {
        "The field type `${field.type.name}` of the `${field.qualifiedName}` field" +
                " is not supported by the `(${SET_ONCE})` option." +
                " Supported field types: messages," +
                " enums, strings, bytes, bools and all numeric fields."
    }

/**
 * Tells if this [FieldType] can be validated with the `(set_once)` option.
 */
private fun FieldType.isSupported(): Boolean = !isList && !isMap

private val SUPPORTED_PLACEHOLDERS = setOf(
    FIELD_PATH.value,
    FIELD_PROPOSED_VALUE.value,
    FIELD_TYPE.value,
    FIELD_VALUE.value,
    PARENT_TYPE.value,
)
