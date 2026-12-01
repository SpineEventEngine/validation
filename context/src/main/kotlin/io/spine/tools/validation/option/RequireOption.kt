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
import io.spine.option.RequireOption
import io.spine.server.event.Just
import io.spine.server.event.React
import io.spine.server.event.just
import io.spine.tools.compiler.ast.TypeName
import io.spine.tools.compiler.ast.event.MessageOptionDiscovered
import io.spine.tools.compiler.ast.unpack
import io.spine.tools.compiler.plugin.Reaction
import io.spine.tools.compiler.plugin.View
import io.spine.tools.validation.OPTION_NAME
import io.spine.tools.validation.RequireMessage
import io.spine.tools.validation.checkPlaceholders
import io.spine.tools.validation.defaultMessage
import io.spine.tools.validation.event.RequireMessageDiscovered
import io.spine.tools.validation.event.requireMessageDiscovered
import io.spine.tools.validation.option.required.ParseFieldGroups
import io.spine.validation.StandardPlaceholder.MESSAGE_TYPE
import io.spine.validation.StandardPlaceholder.REQUIRE_FIELDS

/**
 * Controls whether a message should be validated with the `(require)` option.
 *
 * Whenever a message marked with `(require)` option is discovered, emits
 * [RequireMessageDiscovered] event if the following conditions are met:
 *
 * 1. The specified field groups are valid.
 *    Refer to the docs on [ParseFieldGroups] to see how they are validated.
 * 2. The error message does not contain unsupported placeholders.
 *
 * Any violation of the above conditions leads to a compilation error.
 */
internal class RequireReaction : Reaction<MessageOptionDiscovered>() {

    @React
    override fun whenever(
        @Where(field = OPTION_NAME, equals = REQUIRE)
        event: MessageOptionDiscovered,
    ): Just<RequireMessageDiscovered> {
        val messageType = event.subject
        val file = event.file

        val option = event.option.unpack<RequireOption>()
        val groups = ParseFieldGroups(option, messageType, event.file).result

        val message = option.errorMsg.ifEmpty { option.descriptorForType.defaultMessage }
        message.checkPlaceholders(SUPPORTED_PLACEHOLDERS, messageType, file, REQUIRE)

        return requireMessageDiscovered {
            id = messageType.name
            errorMessage = message
            specifiedGroups = option.fields
            group += groups
        }.just()
    }
}

/**
 * A view of a message that is marked with the `(require)` option.
 */
internal class RequireMessageView : View<TypeName, RequireMessage, RequireMessage.Builder>() {

    @Subscribe
    fun on(e: RequireMessageDiscovered) = alter {
        id = e.id
        errorMessage = e.errorMessage
        specifiedGroups = e.specifiedGroups
        addAllGroup(e.groupList)
    }
}

private val SUPPORTED_PLACEHOLDERS = setOf(
    MESSAGE_TYPE.value,
    REQUIRE_FIELDS.value,
)
