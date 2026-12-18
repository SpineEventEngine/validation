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

package io.spine.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.TYPE_PARAMETER;
import static java.lang.annotation.ElementType.TYPE_USE;
import static java.lang.annotation.RetentionPolicy.CLASS;

/**
 * Marks a message which is guaranteed to be valid.
 *
 * <p>In most cases this annotation is implied. However, sometimes users may want to state
 * explicitly that the message is validated. For example, if a method marked as {@link NonValidated}
 * is overridden with a version which returns only valid messages, that version should be marked
 * with this annotation.
 *
 * <p>Note: {@link java.lang.annotation.RetentionPolicy#CLASS RetentionPolicy.CLASS}
 * is explicitly specified because this annotation is designed to improve method semantics
 * in source files, and is intended for programmers. It does not affect runtime behavior.
 *
 * @see ValidatingBuilder
 * @see NonValidated
 */
@Documented
@Retention(CLASS)
@Target({TYPE_USE, TYPE_PARAMETER})
public @interface Validated {
}
