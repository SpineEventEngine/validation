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

package io.spine.test.validation.time

import io.spine.test.validation.time.TimestampFixtures.futureTime
import io.spine.test.validation.time.TimestampFixtures.pastTime
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("If used with Protobuf `Timestamp`, `(when)` constraint should")
internal class TimestampWhenSpec {

    @Nested inner class
    `when given a timestamp denoting` {

        @Nested inner class
        `the past` {

            @Test
            fun `throw, if restricted to be in future`() = assertValidationFails {
                futureProtoTimestamp {
                    value = pastTime()
                }
            }

            @Test
            fun `pass, if restricted to be in past`() = assertValidationPasses {
                pastProtoTimestamp {
                    value = pastTime()
                }
            }

            @Test
            fun `pass, if not restricted at all`() = assertValidationPasses {
                anyProtoTimestamp {
                    value = pastTime()
                }
            }
        }

        @Nested inner class
        `the future` {

            @Test
            fun `throw, if restricted to be in past`() = assertValidationFails {
                pastProtoTimestamp {
                    value = futureTime()
                }
            }

            @Test
            fun `pass, if restricted to be in future`() = assertValidationPasses {
                futureProtoTimestamp {
                    value = futureTime()
                }
            }

            @Test
            fun `pass, if not restricted at all`() = assertValidationPasses {
                anyProtoTimestamp {
                    value = futureTime()
                }
            }
        }
    }
}
