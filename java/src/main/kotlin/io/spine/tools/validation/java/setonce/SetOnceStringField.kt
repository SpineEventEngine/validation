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

import com.google.protobuf.ByteString
import com.intellij.psi.PsiBlockStatement
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiIfStatement
import io.spine.tools.compiler.ast.Field
import io.spine.tools.compiler.ast.PrimitiveType
import io.spine.tools.compiler.jvm.Expression
import io.spine.tools.compiler.jvm.MethodCall
import io.spine.tools.compiler.type.TypeSystem
import io.spine.tools.psi.java.getFirstByText
import io.spine.tools.psi.java.method
import io.spine.tools.psi.java.methodWithSignature

/**
 * A type that can be either [String] or [ByteString].
 *
 * In the generated Java code, Protobuf uses [ByteString] to represent strings.
 * Though, it has setters, which accept just a [String]. For example, the field's
 * direct setter accepts exactly [String], but we have to compare it with [ByteString]
 * because the internal representation of the current value is [ByteString].
 *
 * It doesn't lead to compiler or runtime errors because `isEmpty()`, `equals()` and
 * `toString()` methods are present in both, and equality check between [String]
 * and [ByteString] doesn't take into account the class, only the content it holds.
 */
internal object StringOrByteString

/**
 * Renders Java code to support `(set_once)` option for the given string [field].
 *
 * @param field The string field that declared the option.
 * @param typeSystem The type system to resolve types.
 * @param errorMessage The error message pattern to use in case of the violation.
 */
internal class SetOnceStringField(
    field: Field,
    typeSystem: TypeSystem,
    errorMessage: String
) : SetOnceJavaConstraints<StringOrByteString>(field, typeSystem, errorMessage) {

    init {
        check(field.type.primitive == PrimitiveType.TYPE_STRING) {
            "`${javaClass.simpleName}` handles only string fields. " +
                    "The passed field: `$field`."
        }
    }

    override fun defaultOrSame(
        currentValue: Expression<StringOrByteString>,
        newValue: Expression<StringOrByteString>
    ): Expression<Boolean> = Expression(
        "$currentValue.isEmpty() || $currentValue.equals($newValue)"
    )

    override fun PsiClass.renderConstraints() {
        alterSetter()
        alterStringBytesSetter()
        alterMessageMerge()
        alterBytesMerge(
            currentValue = Expression(fieldGetter),
            readerStartsWith = "${fieldName}_ = input.readStringRequireUtf8();"
        )
    }

    /**
     * Alters a setter that accepts a value.
     *
     * For example:
     *
     * ```
     * public Builder setMyString(String value)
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

    /**
     * Alters a string-specific setter that accepts a `ByteString`.
     *
     * For example:
     *
     * ```
     * public Builder setMyStringBytes(com.google.protobuf.ByteString value)
     * ```
     */
    private fun PsiClass.alterStringBytesSetter() {
        val precondition = throwIfNotDefaultAndNotSame(
            currentValue = Expression("${fieldGetterName}Bytes()"),
            newValue = Expression("value")
        )
        val bytesSetter = method("${fieldSetterName}Bytes").body!!
        bytesSetter.addAfter(precondition, bytesSetter.lBrace)
    }

    /**
     * Alters the message-based merge method to modify merging of a string field.
     *
     * During the message merge, all primitives delegate updating the field value
     * to their simple setters. Exception here is `string` type, which does it in-place.
     * So, we have to add a check there.
     */
    private fun PsiClass.alterMessageMerge() {
        val precondition = throwIfNotDefaultAndNotSame(
            currentValue = Expression(fieldGetter),
            newValue = Expression("other.$fieldGetter")
        )
        val mergeFromMessage = methodWithSignature(
            "public Builder mergeFrom(${declaringMessageClass.canonical} other)"
        ).body!!
        val fieldCheck = mergeFromMessage.getFirstByText(
            "if (!other.$fieldGetter.isEmpty())"
        ) as PsiIfStatement
        val fieldProcessing = (fieldCheck.thenBranch!! as PsiBlockStatement).codeBlock
        fieldProcessing.addAfter(precondition, fieldProcessing.lBrace)
    }

    /**
     * Converts the given [fieldValue] to string for a diagnostics message.
     *
     * We have to override this method because within the builder, a string is stored
     * as [StringOrByteString], but the [field] type is just [String]. This confuses
     * the default implementation of [asString], which yields an expression to convert
     * to [String] depending on the [field] type.
     */
    override fun asString(fieldValue: Expression<StringOrByteString>): Expression<String> =
        MethodCall(fieldValue, "toString")
}
