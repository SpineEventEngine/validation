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

package io.spine.tools.validation.java.expression

import io.spine.tools.compiler.ast.Field
import io.spine.tools.compiler.jvm.Expression
import io.spine.tools.compiler.jvm.JavaValueConverter
import io.spine.tools.compiler.jvm.field
import io.spine.tools.validation.java.generate.MessageScope

/**
 * Provides an expression to check if a given [io.spine.tools.compiler.ast.Field] holds
 * the default (unset) value.
 *
 * It takes a Protobuf instance of a default value for the field type
 * with [UnsetValue] utility, and then converts it to a Java expression
 * using [io.spine.tools.compiler.jvm.JavaValueConverter].
 */
// TODO:2025-03-12:yevhenii.nadtochii: This trait can go without `JavaValueConverter`.
//  See issue: https://github.com/SpineEventEngine/validation-compiler/issues/199
public interface EmptyFieldCheck {

    /**
     * Converts Protobuf values to Java expressions.
     */
    public val converter: JavaValueConverter

    /**
     * Returns an expression that checks if this [io.spine.tools.compiler.ast.Field]
     * has the default (unset) value.
     */
    public fun Field.hasDefaultValue(): Expression<Boolean> {
        val getter = MessageScope.message.field(this).getter<Any>()
        return Expression("$getter.equals(${defaultValue()})")
    }

    /**
     * Returns an expression that checks if this [Field] has a non-default value set.
     */
    public fun Field.hasNonDefaultValue(): Expression<Boolean> =
        Expression("!${hasDefaultValue()}")

    /**
     * Returns an expression that yields a default value for the given field.
     */
    private fun Field.defaultValue(): Expression<*> {
        val unsetValue = UnsetValue.forField(this)!!
        val expression = converter.valueToCode(unsetValue)
        return expression
    }
}
