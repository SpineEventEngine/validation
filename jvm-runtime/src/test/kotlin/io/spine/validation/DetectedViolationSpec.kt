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

import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.spine.base.fieldPath
import io.spine.string.templateString
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("detected violations should")
internal class DetectedViolationSpec {

    @Test
    fun `allow field violations without field value`() {
        val message = templateString { withPlaceholders = "Invalid field" }
        val path = fieldPath {
            fieldName.add("field")
        }

        val violation = FieldViolation(message, path)

        violation.message shouldBe message
        violation.fieldPath shouldBe path
        violation.fieldValue.shouldBeNull()
    }
}
