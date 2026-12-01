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

package io.spine.tools.validation.bound

import io.spine.core.Subscribe
import io.spine.core.Where
import io.spine.option.MaxOption
import io.spine.server.event.Just
import io.spine.server.event.React
import io.spine.server.event.just
import io.spine.tools.compiler.ast.FieldRef
import io.spine.tools.compiler.ast.event.FieldOptionDiscovered
import io.spine.tools.compiler.ast.ref
import io.spine.tools.compiler.ast.unpack
import io.spine.tools.compiler.plugin.Reaction
import io.spine.tools.compiler.plugin.View
import io.spine.tools.validation.OPTION_NAME
import io.spine.tools.validation.bound.BoundFieldSupport.checkFieldType
import io.spine.tools.validation.bound.event.MaxFieldDiscovered
import io.spine.tools.validation.bound.event.maxFieldDiscovered
import io.spine.tools.validation.checkPlaceholders
import io.spine.tools.validation.defaultMessage
import io.spine.tools.validation.option.MAX
import io.spine.tools.validation.option.RANGE
import io.spine.validation.StandardPlaceholder.FIELD_PATH
import io.spine.validation.StandardPlaceholder.FIELD_TYPE
import io.spine.validation.StandardPlaceholder.FIELD_VALUE
import io.spine.validation.StandardPlaceholder.MAX_OPERATOR
import io.spine.validation.StandardPlaceholder.MAX_VALUE
import io.spine.validation.StandardPlaceholder.PARENT_TYPE

/**
 * A reaction to add a validation rule to a type whenever the `(max)` field option
 * is discovered.
 *
 * The condition checks done by the reaction are similar to the ones performed by [RangeReaction].
 */
internal class MaxReaction : Reaction<FieldOptionDiscovered>() {

    @React
    override fun whenever(
        @Where(field = OPTION_NAME, equals = MAX)
        event: FieldOptionDiscovered
    ): Just<MaxFieldDiscovered> {
        val field = event.subject
        val file = event.file
        val fieldType = checkFieldType(field, file, MAX)

        val option = event.option.unpack<MaxOption>()
        val metadata = NumericOptionMetadata(MAX, field, fieldType, file, typeSystem)
        val bound = NumericBoundParser(metadata)
            .parse(option.value, option.exclusive)

        val message = option.errorMsg.ifEmpty { option.descriptorForType.defaultMessage }
        message.checkPlaceholders(SUPPORTED_PLACEHOLDERS,  field, file, RANGE)

        return maxFieldDiscovered {
            id = field.ref
            subject = field
            errorMessage = message
            this.max = option.value
            this.bound = bound.toProto()
            this.file = file
        }.just()
    }
}

/**
 * A view of a field that is marked with the `(max)` option.
 */
internal class MaxFieldView : View<FieldRef, MaxField, MaxField.Builder>() {

    @Subscribe
    fun on(e: MaxFieldDiscovered) = alter {
        subject = e.subject
        errorMessage = e.errorMessage
        max = e.max
        bound = e.bound
        file = e.file
    }
}

private val SUPPORTED_PLACEHOLDERS = setOf(
    FIELD_PATH.value,
    FIELD_TYPE.value,
    FIELD_VALUE.value,
    MAX_OPERATOR.value,
    MAX_VALUE.value,
    PARENT_TYPE.value,
)
