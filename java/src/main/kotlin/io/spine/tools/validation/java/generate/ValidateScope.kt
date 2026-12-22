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

package io.spine.tools.validation.java.generate

import io.spine.base.FieldPath
import io.spine.tools.compiler.jvm.ReadVar
import io.spine.tools.validation.java.generate.ValidateScope.parentName
import io.spine.tools.validation.java.generate.ValidateScope.parentPath
import io.spine.type.TypeName
import io.spine.validation.ConstraintViolation

/**
 * Scope variables available within the `validate(FieldPath)` method.
 *
 * Use these variables to create an instance of [io.spine.validation.ConstraintViolation]
 * for the failed option constraint.
 */
public object ValidateScope {

    /**
     * The list of discovered violations.
     */
    public val violations: ReadVar<MutableList<ConstraintViolation>> = ReadVar("violations")

    /**
     * The field path from the root message field that triggered validation
     * down to the field where the violation occurred.
     *
     * The path is nested when a deep validation takes place.
     */
    public val parentPath: ReadVar<FieldPath> = ReadVar("parentPath")

    /**
     * The name of the message type that triggered validation.
     *
     * The first field of the [parentPath] must be declared in this [parentName].
     */
    public val parentName: ReadVar<TypeName?> = ReadVar("parentName")
}
