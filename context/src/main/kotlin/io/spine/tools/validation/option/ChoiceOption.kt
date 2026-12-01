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
import io.spine.option.ChoiceOption
import io.spine.server.event.Just
import io.spine.server.event.NoReaction
import io.spine.server.event.React
import io.spine.server.event.asA
import io.spine.server.tuple.EitherOf2
import io.spine.tools.compiler.Compilation
import io.spine.tools.compiler.ast.OneofRef
import io.spine.tools.compiler.ast.event.OneofOptionDiscovered
import io.spine.tools.compiler.ast.ref
import io.spine.tools.compiler.ast.unpack
import io.spine.tools.compiler.plugin.Reaction
import io.spine.tools.compiler.plugin.View
import io.spine.tools.validation.ChoiceOneof
import io.spine.tools.validation.OPTION_NAME
import io.spine.tools.validation.checkPlaceholders
import io.spine.tools.validation.defaultMessage
import io.spine.tools.validation.event.ChoiceOneofDiscovered
import io.spine.tools.validation.event.choiceOneofDiscovered
import io.spine.validation.StandardPlaceholder.GROUP_PATH
import io.spine.validation.StandardPlaceholder.PARENT_TYPE

/**
 * Controls whether a `oneof` group should be validated with the `(choice)` option.
 *
 * Whenever a `oneof` groupd marked with the `(choice)` option is discovered,
 * emits [ChoiceOneofDiscovered] event if the following conditions are met:
 *
 * 1. The option has the `required` flag set to `true`.
 * 2. The error message does not contain unsupported placeholders.
 *
 * Violation of (1) means that the `(choice)` option is applied correctly,
 * but effectively disabled. [ChoiceOneofDiscovered] is not emitted for
 * disabled options. In this case, the reaction emits [NoReaction] meaning
 * that the option is ignored.
 *
 * Violation of (2) leads to a compilation error.
 *
 * Note that unlike the `(required)` constraint, this option supports any field type.
 * Protobuf encodes a non-set value as a special case, allowing for checking whether
 * the `oneof` group value is set without relying on default values of field types.
 */
internal class ChoiceReaction : Reaction<OneofOptionDiscovered>() {

    @React
    override fun whenever(
        @Where(field = OPTION_NAME, equals = CHOICE)
        event: OneofOptionDiscovered
    ): EitherOf2<ChoiceOneofDiscovered, NoReaction> {
        val oneof = event.subject
        val file = event.file
        val option = event.option.unpack<ChoiceOption>()
        val message = option.errorMsg.ifEmpty { option.descriptorForType.defaultMessage }
        message.checkPlaceholders(SUPPORTED_PLACEHOLDERS, oneof, file, CHOICE)

        if (!option.required) {
            return ignore()
        }

        return choiceOneofDiscovered {
            id = oneof.ref
            subject = oneof
            errorMessage = message
        }.asA()
    }
}

/**
 * Reports a compilation warning if the deprecated `(is_required)` option is used.
 */
internal class IsRequiredReaction : Reaction<OneofOptionDiscovered>() {

    @React
    override fun whenever(
        @Where(field = OPTION_NAME, equals = IS_REQUIRED)
        event: OneofOptionDiscovered
    ): Just<NoReaction> {
        Compilation.warning(event.file, event.subject.span) {
            "The `(${IS_REQUIRED})` option is deprecated and no longer supported. " +
                    " Please use `(choice).required = true` instead."
        }
        return Just.noReaction
    }
}

/**
 * A view of a `oneof` group that is marked with `(choice).required = true` option.
 */
internal class ChoiceGroupView : View<OneofRef, ChoiceOneof, ChoiceOneof.Builder>() {

    @Subscribe
    fun on(e: ChoiceOneofDiscovered) = alter {
        subject = e.subject
        errorMessage = e.errorMessage
    }
}

private val SUPPORTED_PLACEHOLDERS = setOf(
    GROUP_PATH.value,
    PARENT_TYPE.value,
)
