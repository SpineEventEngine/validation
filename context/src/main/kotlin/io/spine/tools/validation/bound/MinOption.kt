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
import io.spine.option.MinOption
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
import io.spine.tools.validation.bound.event.MinFieldDiscovered
import io.spine.tools.validation.bound.event.minFieldDiscovered
import io.spine.tools.validation.checkPlaceholders
import io.spine.tools.validation.defaultMessage
import io.spine.tools.validation.option.MIN
import io.spine.tools.validation.option.RANGE
import io.spine.validation.StandardPlaceholder.FIELD_PATH
import io.spine.validation.StandardPlaceholder.FIELD_TYPE
import io.spine.validation.StandardPlaceholder.FIELD_VALUE
import io.spine.validation.StandardPlaceholder.MIN_OPERATOR
import io.spine.validation.StandardPlaceholder.MIN_VALUE
import io.spine.validation.StandardPlaceholder.PARENT_TYPE

/**
 * A reaction to add a validation rule to a type whenever the `(min)` field option
 * is discovered.
 *
 * The condition checks done by the reaction are similar to the ones performed by [RangeReaction].
 */
internal class MinReaction : Reaction<FieldOptionDiscovered>() {

    @React
    override fun whenever(
        @Where(field = OPTION_NAME, equals = MIN)
        event: FieldOptionDiscovered
    ): Just<MinFieldDiscovered> {
        val field = event.subject
        val file = event.file
        val fieldType = checkFieldType(field, file, MIN)

        val option = event.option.unpack<MinOption>()
        val metadata = NumericOptionMetadata(MIN, field, fieldType, file, typeSystem)
        val bound = NumericBoundParser(metadata)
            .parse(option.value, option.exclusive)

        val message = option.errorMsg.ifEmpty { option.descriptorForType.defaultMessage }
        message.checkPlaceholders(SUPPORTED_PLACEHOLDERS,  field, file, RANGE)

        return minFieldDiscovered {
            id = field.ref
            subject = field
            errorMessage = message
            this.min = option.value
            this.bound = bound.toProto()
            this.file = file
        }.just()
    }
}

/**
 * A view of a field that is marked with the `(min)` option.
 */
internal class MinFieldView : View<FieldRef, MinField, MinField.Builder>() {

    @Subscribe
    fun on(e: MinFieldDiscovered) = alter {
        subject = e.subject
        errorMessage = e.errorMessage
        min = e.min
        bound = e.bound
        file = e.file
    }
}

private val SUPPORTED_PLACEHOLDERS = setOf(
    FIELD_PATH.value,
    FIELD_TYPE.value,
    FIELD_VALUE.value,
    MIN_OPERATOR.value,
    MIN_VALUE.value,
    PARENT_TYPE.value,
)
