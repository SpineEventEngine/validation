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

package io.spine.tools.validation.java.generate.option

import io.spine.server.query.select
import io.spine.string.joinByLines
import io.spine.tools.compiler.ast.TypeName
import io.spine.tools.compiler.ast.qualifiedName
import io.spine.tools.compiler.jvm.CodeBlock
import io.spine.tools.compiler.jvm.Expression
import io.spine.tools.compiler.jvm.JavaValueConverter
import io.spine.tools.compiler.jvm.MethodDeclaration
import io.spine.tools.compiler.jvm.ReadVar
import io.spine.tools.compiler.jvm.StringLiteral
import io.spine.tools.validation.FieldGroup
import io.spine.tools.validation.RequireMessage
import io.spine.tools.validation.java.expression.EmptyFieldCheck
import io.spine.tools.validation.java.expression.constraintViolation
import io.spine.tools.validation.java.expression.orElse
import io.spine.tools.validation.java.expression.stringify
import io.spine.tools.validation.java.expression.templateString
import io.spine.tools.validation.java.generate.OptionGeneratorWithConverter
import io.spine.tools.validation.java.generate.SingleOptionCode
import io.spine.tools.validation.java.generate.ValidateScope.parentName
import io.spine.tools.validation.java.generate.ValidateScope.violations
import io.spine.tools.validation.java.generate.mangled
import io.spine.tools.validation.option.REQUIRE
import io.spine.validation.ConstraintViolation
import io.spine.string.Placeholder
import io.spine.validation.StandardPlaceholder.MESSAGE_TYPE
import io.spine.validation.StandardPlaceholder.REQUIRE_FIELDS

/**
 * The generator for the `(require)` option.
 */
internal class RequireOptionGenerator : OptionGeneratorWithConverter() {

    /**
     * All `(require)`-marked messages in the current compilation process.
     */
    private val allRequireMessages by lazy {
        querying.select<RequireMessage>()
            .all()
    }

    override fun codeFor(type: TypeName): List<SingleOptionCode> =
        allRequireMessages.find { it.id == type }
            ?.let { listOf(GenerateRequire(it, converter).code()) }
            ?: emptyList()
}

/**
 * Generates code for a single application of the `(require)` option
 * represented by the [view].
 */
private class GenerateRequire(
    private val view: RequireMessage,
    override val converter: JavaValueConverter
) : EmptyFieldCheck {

    /**
     * Returns the generated code.
     */
    fun code(): SingleOptionCode {
        val (noneOfFieldGroupsSet, declaration) = noneOfFieldGroupsSet()
        val constraint = CodeBlock(
            """
            if ($noneOfFieldGroupsSet()) {
                var typeName =  ${parentName.orElse(view.id)};
                var violation = ${violation(ReadVar("typeName"))};
                $violations.add(violation);
            }
            """.trimIndent()
        )
        return SingleOptionCode(constraint, methods = listOf(declaration))
    }

    /**
     * Creates a method that returns `true` if none of the provided field
     * groups is set.
     *
     * @return The name of the generated method along with its declaration.
     */
    private fun noneOfFieldGroupsSet(): Pair<String, MethodDeclaration> {
        val name = mangled(NONE_OF_FIELD_GROUPS_SET)
        val groupsConstraints = view.groupList
            .map(::toConstraint)
            .joinByLines()
        val declaration = MethodDeclaration("""
            private boolean $name() {
                $groupsConstraints
                return true;
            }
        """.trimIndent())
        return Pair(name, declaration)
    }

    /**
     * Creates an `if` constraint that checks if all fields within the given
     * field [group] are set.
     */
    private fun toConstraint(group: FieldGroup): CodeBlock {
        val allFieldsSet = group.fieldList
            .map { it.hasNonDefaultValue() }
            .joinToString(" && ")
        return CodeBlock("""
            if ($allFieldsSet) {
                return false;
            }
        """.trimIndent())
    }

    private fun violation(typeName: Expression<TypeName>): Expression<ConstraintViolation> {
        val typeNameStr = typeName.stringify()
        val placeholders = supportedPlaceholders()
        val errorMessage = templateString(view.errorMessage, placeholders, REQUIRE)
        return constraintViolation(errorMessage, typeNameStr, fieldPath = null, fieldValue = null)
    }

    private fun supportedPlaceholders(): Map<Placeholder, Expression<String>> = mapOf(
        MESSAGE_TYPE.value to StringLiteral(view.id.qualifiedName),
        REQUIRE_FIELDS.value to StringLiteral(view.specifiedGroups)
    )

    private companion object {
        const val NONE_OF_FIELD_GROUPS_SET = "noneOfFieldGroupsSet"
    }
}
