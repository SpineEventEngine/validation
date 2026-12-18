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
 * Marks a message which may not be valid.
 *
 * <p>By default, all the messages should be validated. In some cases, users may choose not to
 * validate certain parts of a model at a certain point. For example, to group them into a bigger
 * message which is going to be validated later.
 *
 * <p>Note: {@link java.lang.annotation.RetentionPolicy#CLASS RetentionPolicy.CLASS}
 * is explicitly specified because this annotation is designed to improve method semantics
 * in source files, and is intended for programmers. It does not affect runtime behavior.
 *
 * @see ValidatingBuilder
 * @see Validated
 */
@Documented
@Retention(CLASS)
@Target({TYPE_USE, TYPE_PARAMETER})
public @interface NonValidated {
}
