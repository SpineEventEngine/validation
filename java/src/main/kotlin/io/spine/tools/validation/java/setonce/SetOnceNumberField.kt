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

package io.spine.tools.validation.java.setonce

import com.intellij.psi.PsiClass
import io.spine.tools.compiler.ast.Field
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_DOUBLE
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_FIXED32
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_FIXED64
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_FLOAT
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_INT32
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_INT64
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_SFIXED32
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_SFIXED64
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_SINT32
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_SINT64
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_UINT32
import io.spine.tools.compiler.ast.PrimitiveType.TYPE_UINT64
import io.spine.tools.compiler.jvm.Expression
import io.spine.tools.compiler.type.TypeSystem
import io.spine.tools.psi.java.method

/**
 * Renders Java code to support `(set_once)` option for the given number [field].
 *
 * @param field The number field that declared the option.
 * @param typeSystem The type system to resolve types.
 * @param errorMessage The error message pattern to use in case of the violation.
 */
internal class SetOnceNumberField(
    field: Field,
    typeSystem: TypeSystem,
    errorMessage: String
) : SetOnceJavaConstraints<Number>(field, typeSystem, errorMessage) {

    companion object {
        private val FieldReaders = mapOf(
            TYPE_DOUBLE to "readDouble", TYPE_FLOAT to "readFloat",
            TYPE_INT32 to "readInt32", TYPE_INT64 to "readInt64",
            TYPE_UINT32 to "readUInt32", TYPE_UINT64 to "readUInt64",
            TYPE_SINT32 to "readSInt32", TYPE_SINT64 to "readSInt64",
            TYPE_FIXED32 to "readFixed32", TYPE_FIXED64 to "readFixed64",
            TYPE_SFIXED32 to "readSFixed32", TYPE_SFIXED64 to "readSFixed64",
        )
        val SupportedNumbers = FieldReaders.keys
    }

    init {
        check(field.type.primitive in SupportedNumbers) {
            "`${javaClass.simpleName}` handles only number fields. " +
                    "The passed field: `$field`."
        }
    }

    private val fieldType = field.type.primitive
    private val fieldReader = FieldReaders[fieldType]!!

    override fun defaultOrSame(
        currentValue: Expression<Number>,
        newValue: Expression<Number>
    ): Expression<Boolean> = Expression("$currentValue == 0 || $currentValue == $newValue")

    override fun PsiClass.renderConstraints() {
        alterSetter()
        alterBytesMerge(
            currentValue = Expression(fieldGetter),
            readerStartsWith = "${fieldName}_ = input.$fieldReader();"
        )
    }

    /**
     * Alters a setter that accepts a value.
     *
     * For example:
     *
     * ```
     * public Builder setMyInt(int value)
     * ```
     */
    private fun PsiClass.alterSetter() {
        val precondition = throwIfNotDefaultAndNotSame(
            currentValue = Expression(fieldGetter),
            newValue = Expression("value")
        )
        val setter = method(fieldSetterName).body!!
        setter.addAfter(precondition, setter.lBrace)
    }
}
