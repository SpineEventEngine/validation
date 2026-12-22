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
import io.spine.base.FieldPath
import io.spine.base.fieldPath
import io.spine.tools.validation.test.EarphonesValidator.Companion.ValidEarphones
import io.spine.validation.DetectedViolation
import io.spine.validation.FieldViolation
import io.spine.validation.MessageValidator
import io.spine.string.TemplateString
import io.spine.validation.ValidatorRegistry
import io.spine.string.templateString

/**
 * Validates [Earphones] messages, treating all instances as invalid
 * except for [ValidEarphones].
 */
@AutoService(MessageValidator::class)
public class EarphonesValidator : MessageValidator<Earphones> {

    public override fun validate(message: Earphones): List<DetectedViolation> {
        if (message === ValidEarphones) {
            return emptyList()
        }

        val violation = FieldViolation(
            message = Violation.message,
            fieldPath = Violation.fieldPath,
            fieldValue = message.price
        )

        return listOf(violation)
    }

    @VisibleForTesting
    public companion object {

        /**
         * The [EarphonesValidator] considers only this instance as valid.
         */
        public val ValidEarphones: Earphones = earphones {
            modelName = "SN532"
            manufacturer = "Earphones Inc."
            price = 100.0
        }
    }

    @VisibleForTesting
    public object Violation {

        /**
         * The error message used for the reported violations.
         */
        public val message: TemplateString = templateString {
            withPlaceholders = "Price is too high."
            placeholderValue.put(
                ValidatorRegistry.VALIDATOR_PLACEHOLDER,
                EarphonesValidator::class.qualifiedName!!
            )
        }

        /**
         * The field path used for the reported violations.
         */
        public val fieldPath: FieldPath = fieldPath {
            fieldName.add("price")
        }
    }
}
