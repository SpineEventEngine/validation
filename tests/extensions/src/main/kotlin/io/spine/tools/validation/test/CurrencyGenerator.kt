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

import io.spine.server.query.select
import io.spine.string.Placeholder
import io.spine.tools.compiler.ast.TypeName
import io.spine.tools.compiler.jvm.CodeBlock
import io.spine.tools.compiler.jvm.Expression
import io.spine.tools.compiler.jvm.ReadVar
import io.spine.tools.compiler.jvm.field
import io.spine.tools.validation.java.expression.constraintViolation
import io.spine.tools.validation.java.expression.orElse
import io.spine.tools.validation.java.expression.stringValueOf
import io.spine.tools.validation.java.expression.stringify
import io.spine.tools.validation.java.expression.templateString
import io.spine.tools.validation.java.generate.MessageScope.message
import io.spine.tools.validation.java.generate.OptionGenerator
import io.spine.tools.validation.java.generate.SingleOptionCode
import io.spine.tools.validation.java.generate.ValidateScope.parentName
import io.spine.tools.validation.java.generate.ValidateScope.violations
import io.spine.validation.ConstraintViolation
import io.spine.tools.validation.test.money.CurrencyMessage

/**
 * The generator for the `(currency)` option.
 */
internal class CurrencyGenerator : OptionGenerator() {

    /**
     * All `(currency)`-marked messages in the current compilation process.
     */
    private val allCurrencyMessages by lazy {
        querying.select<CurrencyMessage>()
            .all()
    }

    override fun codeFor(type: TypeName): List<SingleOptionCode> {
        val currencyMessage = allCurrencyMessages.find { it.type == type }
        if (currencyMessage == null) {
            return emptyList()
        }
        val code = GenerateCurrency(currencyMessage).code()
        return listOf(code)
    }
}

/**
 * Generates code for a single application of the `(currency)` option
 * represented by the [view].
 */
private class GenerateCurrency(private val view: CurrencyMessage) {

    private val minorField = view.minorUnitField
    private val minorThreshold = view.currency.minorUnits

    /**
     * Returns the generated code.
     */
    fun code(): SingleOptionCode {
        val minorGetter = message.field(minorField)
            .getter<Int>()
        val constraint = CodeBlock(
            """
            if ($minorGetter >= $minorThreshold) {
                var typeName =  ${parentName.orElse(view.type)};
                var violation = ${violation(ReadVar("typeName"), minorGetter)};
                $violations.add(violation);
            }
            """.trimIndent()
        )
        return SingleOptionCode(constraint)
    }

    private fun violation(
        typeName: Expression<TypeName>,
        minorValue: Expression<Int>
    ): Expression<ConstraintViolation> {
        val typeNameStr = typeName.stringify()
        val placeholders = supportedPlaceholders(minorValue)
        val errorMessage = templateString(view.errorMessage, placeholders, CURRENCY)
        return constraintViolation(errorMessage, typeNameStr, fieldPath = null, fieldValue = null)
    }

    private fun supportedPlaceholders(
        minorValue: Expression<Int>
    ): Map<Placeholder, Expression<String>> =
        mapOf(Placeholder("minor.value") to minorField.stringValueOf(minorValue))
}
