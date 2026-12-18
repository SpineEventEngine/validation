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

package io.spine.validation

import io.spine.string.Placeholder

/**
 * The standard set of [Placeholder]s that can be used in error messages.
 *
 * Enumerates placeholder names that can be used within Protobuf definitions.
 * Each validation option declares the supported placeholders. Take a look at
 * `options.proto` for examples.
 *
 * The enum is used by the compiler model and Java renderer when validating and rendering
 * built-in option error messages.
 */
public enum class StandardPlaceholder(public val value: Placeholder) {

    // Common placeholders.
    FIELD_PATH(Placeholder("field.path")),
    FIELD_VALUE(Placeholder("field.value")),
    FIELD_TYPE(Placeholder("field.type")),
    MESSAGE_TYPE(Placeholder("message.type")),
    PARENT_TYPE(Placeholder("parent.type")),

    // Placeholders for the field options.
    REGEX_PATTERN(Placeholder("regex.pattern")),
    REGEX_MODIFIERS(Placeholder("regex.modifiers")),
    GOES_COMPANION(Placeholder("goes.companion")),
    FIELD_PROPOSED_VALUE(Placeholder("field.proposed_value")),
    FIELD_DUPLICATES(Placeholder("field.duplicates")),
    RANGE_VALUE(Placeholder("range.value")),
    MAX_VALUE(Placeholder("max.value")),
    MAX_OPERATOR(Placeholder("max.operator")),
    MIN_VALUE(Placeholder("min.value")),
    MIN_OPERATOR(Placeholder("min.operator")),

    @Deprecated(message = "Use the placeholder reference from Spine Time instead.")
    WHEN_IN(Placeholder("when.in")),

    // Placeholders for the `oneof` options.
    GROUP_PATH(Placeholder("group.path")),

    // Placeholder for the message options.
    REQUIRE_FIELDS(Placeholder("require.fields"));

    /**
     * The placeholder text as it appears in a template string (e.g., `${field.path}`).
     *
     * Shortcut for [value].[placed][Placeholder.placed].
     */
    public val placed: String
        get() = value.placed
}
