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

import io.spine.tools.compiler.ast.Field
import io.spine.tools.compiler.ast.File
import io.spine.tools.compiler.ast.PrimitiveType
import io.spine.tools.compiler.type.TypeSystem
import io.spine.tools.validation.option.RANGE

/**
 * Protobuf metadata related to the `(range)` option.
 *
 * This metadata is required to parse and validate the option value.
 *
 * @param range The option value as passed by a user.
 * @param field The field to which the option is applied.
 * @param fieldType The field type.
 * @param file The file that contains the field declaration.
 * @param typeSystem The type system used to resolve field references, if any.
 *
 * @see [NumericBoundParser.parse]
 */
internal class RangeOptionMetadata(
    val range: String,
    field: Field,
    fieldType: PrimitiveType,
    file: File,
    typeSystem: TypeSystem,
) : NumericOptionMetadata(RANGE, field, fieldType, file, typeSystem)
