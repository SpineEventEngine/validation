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

package io.spine.tools.validation.test

import io.spine.core.Where
import io.spine.server.event.Just
import io.spine.server.event.React
import io.spine.server.event.just
import io.spine.tools.compiler.Compilation
import io.spine.tools.compiler.ast.Field
import io.spine.tools.compiler.ast.File
import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_INT32
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_INT64
import io.spine.tools.compiler.ast.event.MessageOptionDiscovered
import io.spine.tools.compiler.ast.unpack
import io.spine.tools.compiler.check
import io.spine.tools.compiler.plugin.Reaction
import io.spine.tools.validation.OPTION_NAME
import io.spine.tools.validation.test.money.Currency
import io.spine.tools.validation.test.money.CurrencyMessageDiscovered
import io.spine.tools.validation.test.money.currencyMessageDiscovered

/**
 * The name of the `(currency)` option.
 */
internal const val CURRENCY = "currency"

/**
 * Controls whether a message should be validated with the `(currency)` option.
 *
 * Whenever a message marked with the `(currency)` option is discovered, emits
 * [CurrencyMessageDiscovered] event if the message has exactly two integer fields.
 *
 * Otherwise, a compilation error is reported.
 */
internal class CurrencyReaction : Reaction<MessageOptionDiscovered>() {

    @React
    override fun whenever(
        @Where(field = OPTION_NAME, equals = CURRENCY)
        event: MessageOptionDiscovered
    ): Just<CurrencyMessageDiscovered> {
        val file = event.file
        val messageType = event.subject
        val fields = messageType.fieldList
        checkFieldType(fields.size == 2, file, messageType)

        val majorField = messageType.fieldList[0]
        val minorField = messageType.fieldList[1]
        checkFieldType(majorField.isInteger && minorField.isInteger, file, messageType)

        val option = event.option.unpack<Currency>()
        val message = errorMessage(minorField, majorField, option.minorUnits)
        return currencyMessageDiscovered {
            type = messageType.name
            currency = option
            majorUnitField = majorField
            minorUnitField = minorField
            errorMessage = message
        }.just()
    }
}

private val Field.isInteger: Boolean
    get() = type.primitive in listOf(TYPE_INT32, TYPE_INT64)

private fun errorMessage(minor: Field, major: Field, minorUnits: Int) =
    "Expected `${minor.name.value}` field to have less than `$minorUnits`" +
            " per one unit in `${major.name.value}` field, but got `\${minor.value}`."

private fun checkFieldType(condition: Boolean, file: File, message: MessageType) =
    Compilation.check(condition, file, message.span) {
        "The `($CURRENCY)` option cannot be applied to `${message.qualifiedName}`. It is" +
                " applicable only to messages that have exactly two integer fields."
    }
