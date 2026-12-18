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

package io.spine.validation.option

import io.spine.test.validate.requiredfield.EveryFieldOptional
import io.spine.test.validate.requiredfield.EveryFieldRequired
import io.spine.test.validate.requiredfield.OneofRequired
import io.spine.validation.ValidationOfConstraintTest
import io.spine.validation.ValidationOfConstraintTest.Companion.VALIDATION_SHOULD
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName(VALIDATION_SHOULD + "analyze `(require)` message option and consider message")
internal class RequireSpec : ValidationOfConstraintTest() {

    @Nested
    @DisplayName("valid if")
    internal inner class Valid {

        @Test
        fun `all required fields are set`() = assertValid {
            EveryFieldRequired.newBuilder()
                .setFirst("first field set")
                .setSecond("second field set")
                .setThird("third field set")
                .build()
        }

        @Nested
        @DisplayName("'oneof' field")
        internal inner class OneofField {

            @Test
            fun `'first' is set`() = assertValid {
                OneofRequired.newBuilder()
                    .setFirst("first field set")
                    .build()
            }

            @Test
            fun `'second' is set`() = assertValid {
                OneofRequired.newBuilder()
                    .setSecond("second field set")
                    .build()
            }
        }

        @Test
        fun `all fields are optional`() {
            assertValid(EveryFieldOptional.getDefaultInstance())
            assertValid(
                EveryFieldOptional.newBuilder()
                    .setFirst("first field set")
                    .setThird("third field set")
                    .build()
            )
        }
    }

    @Nested
    @DisplayName("invalid if")
    internal inner class Invalid {

        @Test
        fun `a required field is not set`() {
            assertNotValid(EveryFieldRequired.getDefaultInstance(), false)
            val onlyOneRequiredSet = EveryFieldRequired.newBuilder()
                .setFirst("only one set")
                .buildPartial()
            assertNotValid(onlyOneRequiredSet, false)

            val twoRequiredSet = EveryFieldRequired.newBuilder()
                .setFirst("first set")
                .setSecond("second set")
                .buildPartial()
            assertNotValid(twoRequiredSet, false)
        }

        @Test
        fun `a required 'oneof' is not set`() {
            assertNotValid(OneofRequired.getDefaultInstance(), false)
            val withDefaultValue = OneofRequired.newBuilder()
                .setFirst("")
                .buildPartial()
            assertNotValid(withDefaultValue, false)
        }
    }
}
