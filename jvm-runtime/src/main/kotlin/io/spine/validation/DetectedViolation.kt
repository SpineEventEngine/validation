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

import io.spine.base.FieldPath
import io.spine.string.TemplateString

/**
 * Abstract base for violations detected by [MessageValidator]s.
 *
 * @param message The error message describing the violation.
 * @param fieldPath The path to the field where the violation occurred, if applicable.
 * @param fieldValue The field value that caused the violation, if any.
 */
public abstract class DetectedViolation(
    public val message: TemplateString,
    public val fieldPath: FieldPath?,
    public val fieldValue: Any?,
)

/**
 * A violation tied to a specific field in a message.
 *
 * @param message The error message describing the violation.
 * @param fieldPath The path to the field where the violation occurred.
 * @param fieldValue The field value that caused the violation, if any.
 */
public class FieldViolation(
    message: TemplateString,
    fieldPath: FieldPath,
    fieldValue: Any? = null,
) : DetectedViolation(message, fieldPath, fieldValue)

/**
 * A violation related to the message level (not tied to a specific field).
 *
 * @param message The error message describing the violation.
 */
public class MessageViolation(
    message: TemplateString
) : DetectedViolation(message, fieldPath = null, fieldValue = null)
