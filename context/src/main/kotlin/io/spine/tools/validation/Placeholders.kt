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

package io.spine.tools.validation

import io.spine.tools.compiler.Compilation
import io.spine.tools.compiler.ast.Field
import io.spine.tools.compiler.ast.File
import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.ast.OneofGroup
import io.spine.tools.compiler.ast.Span
import io.spine.tools.compiler.ast.qualifiedName
import io.spine.tools.compiler.check
import io.spine.string.Placeholder
import io.spine.string.Placeholder.Companion.extractPlaceholders

/**
 * Checks if this [String] contains placeholders that are not present in the given
 * set of the [supported] placeholders, and reports a compilation error if so.
 *
 * @param supported The set of placeholders that can occur in this [String].
 * @param message The message type declared that the message template.
 * @param file The file that contains the [message] declaration.
 * @param option The name of the option with which the message template was specified.
 */
internal fun String.checkPlaceholders(
    supported: Set<Placeholder>,
    message: MessageType,
    file: File,
    option: String
) = checkPlaceholders(
    supported,
    "`${message.qualifiedName}` message",
    message.span,
    file,
    option
)

/**
 * Checks if this [String] contains placeholders that are not present in the given
 * set of the [supported] placeholders, and reports a compilation error if so.
 *
 * @param supported The set of placeholders that can occur in this [String].
 * @param oneof The oneof group that declared the message template.
 * @param file The file that contains the [oneof] declaration.
 * @param option The name of the option with which the message template was specified.
 */
internal fun String.checkPlaceholders(
    supported: Set<Placeholder>,
    oneof: OneofGroup,
    file: File,
    option: String
) = checkPlaceholders(
    supported,
    "`${oneof.qualifiedName}` group",
    oneof.span,
    file,
    option
)

/**
 * Checks if this [String] contains placeholders that are not present in the given
 * set of the [supported] placeholders, and reports a compilation error if so.
 *
 * @param supported The set of placeholders that can occur in this [String].
 * @param field The field that declared the message template.
 * @param file The file that contains the [field] declaration.
 * @param option The name of the option with which the message template was specified.
 */
public fun String.checkPlaceholders(
    supported: Set<Placeholder>,
    field: Field,
    file: File,
    option: String
): Unit = checkPlaceholders(
    supported,
    "`${field.qualifiedName}` field",
    field.span,
    file,
    option
)

/**
 * Checks if this [String] contains placeholders that are not present in the given
 * set of the [supported] placeholders, and reports a compilation error if so.
 */
private fun String.checkPlaceholders(
    supported: Set<Placeholder>,
    declaration: String,
    span: Span,
    file: File,
    option: String
) {
    val template = this
    val missing = missingPlaceholders(template, supported)
    Compilation.check(missing.isEmpty(), file, span) {
        "The $declaration specifies an error message for the `($option)` option using unsupported" +
                " placeholders: `$missing`. Supported placeholders are the following:" +
                " `${supported.map { it.name }}`."
    }
}

/**
 * Returns a set of placeholders that are used by the given [template] string,
 * but not present in the provided [placeholders] set.
 *
 * @param template The template with placeholders like `${something}`.
 * @param placeholders The set of error placeholders.
 */
private fun missingPlaceholders(
    template: String,
    placeholders: Set<Placeholder>
): Set<Placeholder> {
    val requested = extractPlaceholders(template)
    val missing = mutableSetOf<Placeholder>()
    for (placeholder in requested) {
        if (!placeholders.contains(placeholder)) {
            missing.add(placeholder)
        }
    }
    return missing
}
