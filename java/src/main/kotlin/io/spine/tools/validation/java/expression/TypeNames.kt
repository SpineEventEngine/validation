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

import io.spine.tools.compiler.ast.qualifiedName
import io.spine.tools.compiler.jvm.Expression
import io.spine.tools.compiler.jvm.StringLiteral
import io.spine.type.TypeName
import io.spine.tools.compiler.ast.TypeName as AstTypeName

/**
 * Returns an expression that ensures a non-`null` [TypeName] value.
 *
 * If this [Expression] is non-`null`, it remains unchanged.
 * Otherwise, it is replaced with the specified [typeName].
 */
public fun Expression<TypeName?>.orElse(typeName: AstTypeName): Expression<TypeName> {
    val nameLiteral = StringLiteral(typeName.qualifiedName)
    return Expression("($this != null ? $this : $TypeNameClass.of($nameLiteral))")
}
