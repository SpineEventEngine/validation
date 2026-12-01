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
import io.spine.server.event.Just
import io.spine.server.event.NoReaction
import io.spine.server.event.React
import io.spine.server.event.asA
import io.spine.server.tuple.EitherOf2
import io.spine.tools.compiler.Compilation
import io.spine.tools.compiler.ast.Field
import io.spine.tools.compiler.ast.FieldRef
import io.spine.tools.compiler.ast.File
import io.spine.tools.compiler.ast.boolValue
import io.spine.tools.compiler.ast.event.FieldOptionDiscovered
import io.spine.tools.compiler.ast.name
import io.spine.tools.compiler.ast.qualifiedName
import io.spine.tools.compiler.ast.ref
import io.spine.tools.compiler.ast.refersToMessage
import io.spine.tools.compiler.check
import io.spine.tools.compiler.plugin.Reaction
import io.spine.tools.compiler.plugin.View
import io.spine.tools.validation.OPTION_NAME
import io.spine.tools.validation.ValidateField
import io.spine.tools.validation.event.ValidateFieldDiscovered
import io.spine.tools.validation.event.validateFieldDiscovered

/**
 * Controls whether a field with the `(validate)` option should be
 * validated in-depth.
 *
 * Whenever a field marked with `(validate)` option is discovered, emits
 * [ValidateFieldDiscovered] event if the following conditions are met:
 *
 * 1. The field type is supported by the option.
 * 2. The option value is `true`.
 *
 * If (1) is violated, the reaction reports a compilation error.
 *
 * Violation of (2) means that the `(validate)` option is applied correctly,
 * but effectively disabled. [ValidateFieldDiscovered] is not emitted for
 * disabled options. In this case, the reaction emits [NoReaction] meaning
 * that the option is ignored.
 */
internal class ValidateReaction : Reaction<FieldOptionDiscovered>() {

    @React
    override fun whenever(
        @Where(field = OPTION_NAME, equals = VALIDATE)
        event: FieldOptionDiscovered,
    ): EitherOf2<ValidateFieldDiscovered, NoReaction> {
        val field = event.subject
        val file = event.file
        checkFieldType(field, file)

        if (!event.option.boolValue) {
            return ignore()
        }

        return validateFieldDiscovered {
            id = field.ref
            subject = field
        }.asA()
    }
}

/**
 * Reports a compilation warning if the deprecated `(if_invalid)` option is used.
 */
internal class IfInvalidReaction : Reaction<FieldOptionDiscovered>() {

    @React
    override fun whenever(
        @Where(field = OPTION_NAME, equals = IF_INVALID)
        event: FieldOptionDiscovered
    ): Just<NoReaction> {
        Compilation.warning(event.file, event.subject.span) {
            "The `(${IF_INVALID})` option is deprecated and should not longer be used. " +
                    " Applying this option has no effect. The `(${VALIDATE})` option no longer" +
                    " accepts custom error messages. It only propagates messages from violations" +
                    " of the validated message itself."
        }
        return Just.noReaction
    }
}

/**
 * A view of a field that is marked with `(validate) = true` option.
 */
internal class ValidatedFieldView : View<FieldRef, ValidateField, ValidateField.Builder>() {

    @Subscribe
    fun on(e: ValidateFieldDiscovered) = alter {
        subject = e.subject
    }
}

private fun checkFieldType(field: Field, file: File) =
    Compilation.check(field.type.refersToMessage(), file, field.span) {
        "The field type `${field.type.name}` of `${field.qualifiedName}` is not supported" +
                " by the `(${VALIDATE})` option. Supported field types: messages, repeated of" +
                " messages, and maps with message values."
    }
