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

import com.google.auto.service.AutoService
import com.google.protobuf.Timestamp
import com.google.protobuf.util.Timestamps
import com.google.protobuf.util.Timestamps.MAX_VALUE
import com.google.protobuf.util.Timestamps.MIN_VALUE
import io.spine.base.fieldPath
import io.spine.string.templateString
import io.spine.validation.StandardPlaceholder.FIELD_PATH
import io.spine.validation.StandardPlaceholder.RANGE_VALUE

/**
 * Validates [Timestamp] messages.
 *
 * Uses [Timestamps.MIN_VALUE] and [Timestamps.MAX_VALUE] to ensure
 * the fields of the timestamp are valid.
 */
@AutoService(MessageValidator::class)
public class TimestampValidator : MessageValidator<Timestamp> {

    override fun validate(message: Timestamp): List<DetectedViolation> {
        if (Timestamps.isValid(message)) {
            return emptyList()
        }
        val violations = mutableListOf<DetectedViolation>()
        if (message.seconds < MIN_VALUE.seconds ||
            message.seconds > MAX_VALUE.seconds) {
            violations.add(invalidSeconds(message.seconds))
        }
        if (message.nanos !in 0..MAX_VALUE.nanos) {
            violations.add(invalidNanos(message.nanos))
        }
        return violations
    }
}

/**
 * Creates a violation for invalid seconds.
 */
private fun invalidSeconds(seconds: Long): FieldViolation = FieldViolation(
    message = templateString {
        withPlaceholders =
            "The ${FIELD_PATH.value.name} value is out of range" +
                    " (${RANGE_VALUE.value.name}): $seconds."
        placeholderValue.put(FIELD_PATH.value.name, "seconds")
        placeholderValue.put(RANGE_VALUE.value.name,
            "${MIN_VALUE.seconds}..${MAX_VALUE.seconds}")

    },
    fieldPath = fieldPath {
        fieldName.add("seconds")
    },
    fieldValue = seconds
)

/**
 * Creates a violation for invalid nanos.
 */
private fun invalidNanos(nanos: Int): FieldViolation = FieldViolation(
    message = templateString {
        withPlaceholders = "The ${FIELD_PATH.value.name} value is out of range" +
                ":  (${RANGE_VALUE.value.name})$nanos."
        placeholderValue.put(FIELD_PATH.value.name, "nanos")
        placeholderValue.put(RANGE_VALUE.value.name, "0..${MAX_VALUE.nanos}")
    },
    fieldPath = fieldPath {
        fieldName.add("nanos")
    },
    fieldValue = nanos
)
