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

package io.spine.tools.validation.test

import com.google.auto.service.AutoService
import com.google.common.annotations.VisibleForTesting
import com.google.protobuf.Timestamp
import com.google.protobuf.util.Timestamps
import io.spine.base.FieldPath
import io.spine.base.fieldPath
import io.spine.validation.DetectedViolation
import io.spine.validation.FieldViolation
import io.spine.validation.MessageValidator
import io.spine.string.TemplateString
import io.spine.validation.ValidatorRegistry
import io.spine.string.templateString

/**
 * Validates [com.google.protobuf.Timestamp] messages, treating all instances as invalid
 * except for [ValidTimestamp].
 */
@AutoService(MessageValidator::class)
public class TheOnlyTimeValid : MessageValidator<Timestamp> {

    public override fun validate(message: Timestamp): List<DetectedViolation> {
        if (message == ValidTimestamp) {
            return emptyList()
        }

        val violation = FieldViolation(
            message = Violation.message,
            fieldPath = Violation.fieldPath,
            fieldValue = message.seconds
        )

        return listOf(violation)
    }

    @VisibleForTesting
    public companion object {

        /**
         * The [TheOnlyTimeValid] considers only this instance as valid.
         */
        public val ValidTimestamp: Timestamp = Timestamps.fromMillis(893755250000L)
    }

    @VisibleForTesting
    public object Violation {

        /**
         * The error message used for the reported violations.
         */
        public val message: TemplateString = templateString {
            withPlaceholders = "Invalid timestamp."
            placeholderValue.put(
                ValidatorRegistry.VALIDATOR_PLACEHOLDER,
                TheOnlyTimeValid::class.qualifiedName!!
            )
        }

        /**
         * The field path used for the reported violations.
         */
        public val fieldPath: FieldPath = fieldPath {
            fieldName.add("seconds")
        }
    }
}
