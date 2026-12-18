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

import io.spine.tools.compiler.jvm.ClassName
import io.spine.tools.compiler.jvm.CodeBlock
import io.spine.tools.compiler.jvm.FieldDeclaration
import io.spine.tools.compiler.jvm.MethodDeclaration

/**
 * Holds all generated validation code for a specific message type.
 *
 * @property message The class name of the target message.
 * @property constraints Code blocks to be added to the `validate()` method of the message.
 * @property fields Additional class-level fields required by the validation logic.
 * @property methods Additional class-level methods required by the validation logic.
 */
internal class MessageValidationCode(
    val message: ClassName,
    val constraints: List<CodeBlock>,
    val fields: List<FieldDeclaration<*>>,
    val methods: List<MethodDeclaration>,
)
