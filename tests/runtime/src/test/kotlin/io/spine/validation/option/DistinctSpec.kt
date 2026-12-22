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

import io.spine.test.validate.DistinctValues
import io.spine.test.validate.DistinctValues.Planet.EARTH
import io.spine.test.validate.DistinctValues.Planet.JUPITER
import io.spine.test.validate.DistinctValues.Planet.MARS
import io.spine.test.validate.distinctValues
import io.spine.validation.ValidationOfConstraintTest
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName(ValidationOfConstraintTest.VALIDATION_SHOULD + "analyze `(distinct)` option and")
internal class DistinctSpec : ValidationOfConstraintTest() {

    @Test
    fun `find out that empty message does not violate the contract`() {
        assertValid(DistinctValues.getDefaultInstance())
    }

    @Nested
    @DisplayName("find out that no duplicates do not violate contract")
    internal inner class NotViolates {

        @Test
        fun enums() = assertValid {
            distinctValues {
                enums.add(EARTH)
                enums.add(MARS)
                enums.add(JUPITER)
            }
        }

        @Test
        fun ints() = assertValid {
            distinctValues {
                ints.add(1)
                ints.add(2)
                ints.add(3)
            }
        }

        @Test
        fun strings() = assertValid {
            distinctValues {
                strings.add("First")
                strings.add("Second")
                strings.add("Third")
            }
        }

        @Test
        fun messages() = assertValid {
            distinctValues {
                messages.add(customMessageOf(1))
                messages.add(customMessageOf(2))
                messages.add(customMessageOf(3))
            }
        }
    }

    @Nested internal inner class
    `find out that duplicate value violates contract` {

        @Test
        fun enums() = assertDoesNotBuild {
            distinctValues {
                enums.add(EARTH)
                enums.add(JUPITER)
                enums.add(EARTH)
            }
        }

        @Test
        fun ints() = assertDoesNotBuild {
            distinctValues {
                ints.add(1)
                ints.add(2)
                ints.add(1)
            }
        }

        @Test
        fun strings() = assertDoesNotBuild {
            distinctValues {
                strings.add("First")
                strings.add("Second")
                strings.add("First")
            }
        }

        @Test
        fun messages() = assertDoesNotBuild {
            distinctValues {
                messages.add(customMessageOf(1))
                messages.add(customMessageOf(2))
                messages.add(customMessageOf(1))
            }
        }
    }

    companion object {
        private fun customMessageOf(value: Long): DistinctValues.CustomMessage {
            return DistinctValues.CustomMessage.newBuilder()
                .setValue(value)
                .build()
        }
    }
}
