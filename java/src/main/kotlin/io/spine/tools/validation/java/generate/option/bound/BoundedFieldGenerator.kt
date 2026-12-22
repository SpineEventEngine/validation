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

package io.spine.tools.validation.java.generate.option.bound

import io.spine.base.FieldPath
import io.spine.string.Placeholder
import io.spine.string.camelCase
import io.spine.tools.compiler.Compilation
import io.spine.tools.compiler.ast.FieldType
import io.spine.tools.compiler.ast.File
import io.spine.tools.compiler.ast.Span
import io.spine.tools.compiler.ast.isList
import io.spine.tools.compiler.ast.isSingular
import io.spine.tools.compiler.ast.name
import io.spine.tools.compiler.jvm.CodeBlock
import io.spine.tools.compiler.jvm.Expression
import io.spine.tools.compiler.jvm.ReadVar
import io.spine.tools.compiler.jvm.StringLiteral
import io.spine.tools.compiler.jvm.call
import io.spine.tools.compiler.jvm.field
import io.spine.tools.compiler.jvm.plus
import io.spine.tools.validation.bound.BoundedFieldView
import io.spine.tools.validation.bound.NumericBound
import io.spine.tools.validation.bound.NumericBound.ValueCase.DOUBLE_VALUE
import io.spine.tools.validation.bound.NumericBound.ValueCase.FIELD_VALUE
import io.spine.tools.validation.bound.NumericBound.ValueCase.FLOAT_VALUE
import io.spine.tools.validation.bound.NumericBound.ValueCase.INT32_VALUE
import io.spine.tools.validation.bound.NumericBound.ValueCase.INT64_VALUE
import io.spine.tools.validation.bound.NumericBound.ValueCase.UINT32_VALUE
import io.spine.tools.validation.bound.NumericBound.ValueCase.UINT64_VALUE
import io.spine.tools.validation.java.expression.StringClass
import io.spine.tools.validation.java.expression.constraintViolation
import io.spine.tools.validation.java.expression.orElse
import io.spine.tools.validation.java.expression.resolve
import io.spine.tools.validation.java.expression.stringify
import io.spine.tools.validation.java.expression.templateString
import io.spine.tools.validation.java.generate.MessageScope.message
import io.spine.tools.validation.java.generate.SingleOptionCode
import io.spine.tools.validation.java.generate.ValidateScope.parentName
import io.spine.tools.validation.java.generate.ValidateScope.parentPath
import io.spine.tools.validation.java.generate.ValidateScope.violations
import io.spine.tools.validation.java.generate.option.bound.Docs.SCALAR_TYPES
import io.spine.type.TypeName
import io.spine.validation.ConstraintViolation

/**
 * An abstract base for field generators that restrict the range of numeric fields.
 *
 * @see GenerateRange
 * @see GenerateMin
 * @see GenerateMax
 */
internal abstract class BoundedFieldGenerator(
    private val view: BoundedFieldView,
    private val option: String
) {
    private val field = view.subject
    private val declaringType = field.declaringType
    private val getter = message.field(field).getter<Any>()

    /**
     * The type of the field to which the option is applied.
     */
    protected val fieldType: FieldType = field.type

    /**
     * Return the generated code.
     */
    @Suppress("UNCHECKED_CAST") // The cast is guaranteed due to the field type checks.
    fun code(): SingleOptionCode = when {
        fieldType.isSingular -> checkWithinBounds(getter as Expression<Number>)

        fieldType.isList ->
            CodeBlock(
                """
                for (var element : $getter) {
                    ${checkWithinBounds(ReadVar("element"))}
                }
                """.trimIndent()
            )

        else -> error(
            "The field type `${fieldType.name}` is not supported by `${this::class.simpleName}`." +
                    " Please ensure that the supported field types in this generator match those" +
                    " used by the reaction, which verified `${view::class.simpleName}`."
        )
    }.run { SingleOptionCode(this) }

    /**
     * Returns a [CodeBlock] that checks that the given [value] is within the bounds.
     *
     * If the passed value is out of the allowed range, the block creates an instance
     * of [ConstraintViolation] and adds it to the [violations] list.
     */
    private fun checkWithinBounds(value: Expression<Number>): CodeBlock {
        if (boundPrimitive == UINT32_VALUE || boundPrimitive == UINT64_VALUE) {
            unsignedIntegerWarning(view.file, field.span, boundPrimitive)
        }
        return CodeBlock(
            """
            if (${isOutOfBounds(value)}) {
                var fieldPath = ${parentPath.resolve(field.name)};
                var typeName =  ${parentName.orElse(declaringType)};
                var violation = ${violation(ReadVar("fieldPath"), ReadVar("typeName"), value)};
                $violations.add(violation);
            }
            """.trimIndent()
        )
    }

    /**
     * The number type of the bound.
     *
     * It is checked for unsigned primitives, for which the generator reports
     * a compilation warning. Such primitives are not natively supported in Java.
     */
    protected abstract val boundPrimitive: NumericBound.ValueCase

    /**
     * Returns a boolean expression that checks if the given [value] is within the bounds.
     *
     * Note that unsigned values must be handled in a special way because Java does not
     * support them natively. For this, `java.lang.Integer` and `java.lang.Long` classes
     * provide static methods to treat signed types as unsigned, including parsing, printing,
     * comparison and math operations.
     */
    protected abstract fun isOutOfBounds(value: Expression<Number>): Expression<Boolean>

    private fun violation(
        fieldPath: Expression<FieldPath>,
        typeName: Expression<TypeName>,
        fieldValue: Expression<Number>,
    ): Expression<ConstraintViolation> {
        val typeNameStr = typeName.stringify()
        val placeholders = supportedPlaceholders(fieldPath, typeNameStr, fieldValue)
        val errorMessage = templateString(view.errorMessage, placeholders, option)
        return constraintViolation(errorMessage, typeNameStr, fieldPath, fieldValue)
    }

    protected abstract fun supportedPlaceholders(
        fieldPath: Expression<FieldPath>,
        typeName: Expression<String>,
        fieldValue: Expression<*>,
    ): Map<Placeholder, Expression<String>>

    /**
     * Returns a number expression for this [NumericBound].
     *
     * Note that `int` and `long` values that represent unsigned primitives are printed as is.
     * In the rendered Java code, they can become negative number constants due to overflow,
     * which is expected.
     */
    protected fun NumericBound.asNumberExpression(): Expression<Number> =
        when (valueCase) {
            FLOAT_VALUE -> Expression("${floatValue}F")
            DOUBLE_VALUE -> Expression("$doubleValue")
            INT32_VALUE -> Expression("$int32Value")
            INT64_VALUE -> Expression("${int64Value}L")
            UINT32_VALUE -> Expression("$uint32Value")
            UINT64_VALUE -> Expression("$uint64Value")
            FIELD_VALUE -> {
                val fieldGetter = fieldValue.fieldNameList
                    .joinToString(".") { "get${it.camelCase()}()" }
                Expression(fieldGetter)
            }
            else -> error(
                "Unexpected field type `$valueCase` when converting range bounds to Java literal." +
                        " Make sure the reaction, which verified `${view::class.simpleName}`," +
                        " correctly filtered out unsupported field types."
            )
        }

    /**
     * If the provided [NumericBound] refers to a field, appends the field’s numeric
     * value in parentheses.
     *
     * Otherwise, just returns this [String] as [Expression].
     */
    protected fun String.withFieldValue(bound: NumericBound): Expression<String> {
        val specifiedBound = StringLiteral(this)
        val usesField = bound.valueCase == FIELD_VALUE
        if (!usesField) {
            return specifiedBound
        }

        val fieldValue = StringClass.call<String>("valueOf", bound.asNumberExpression())
        return specifiedBound + " (" + fieldValue + ")"
    }
}

@Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN") // We refer to Java API in this context.
private fun unsignedIntegerWarning(
    file: File,
    span: Span,
    boundPrimitive: NumericBound.ValueCase
) = UnsignedIntegerWarnings.report(file, span) {
    val javaClass: Class<*> = when (boundPrimitive) {
        UINT32_VALUE -> Integer::class.java
        UINT64_VALUE -> java.lang.Long::class.java
        else -> error(
            "`unsignedIntegerWarning` called with unsupported bound primitive `$boundPrimitive`."
        )
    }
    val unsignedApi = Docs.unsignedApi(javaClass)
    Compilation.warning(file, span) {
        """
        Unsigned integer types are not supported in Java.
        The Protobuf compiler uses signed integers to represent unsigned types in Java.
        See: $SCALAR_TYPES
        Operations on unsigned values rely on static utility methods from `${javaClass.name}`.
        See: $unsignedApi
        Be cautious when dealing with unsigned values outside of these methods, as Java treats all primitive integers as signed.
        """.trimIndent()
    }
}

@Suppress("MaxLineLength") // Long links.
private object Docs {
    const val SCALAR_TYPES = "https://protobuf.dev/programming-guides/proto3/#scalar"

    /**
     * The Javadoc URL of the unsigned-integer API on the [javaClass]
     * (either `Integer` or `Long`), pinned to the JDK that runs the code generator.
     *
     * The JDK feature version is taken from [Runtime.version], so that the link points
     * to the same Java version that compiles and runs the validation tools.
     */
    fun unsignedApi(javaClass: Class<*>): String {
        val jdk = Runtime.version().feature()
        return "https://cr.openjdk.org/~iris/se/" +
                "$jdk/latestSpec/api/java.base/java/lang/${javaClass.simpleName}.html"
    }
}

