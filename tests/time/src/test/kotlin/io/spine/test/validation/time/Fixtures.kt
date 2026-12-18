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

import com.google.protobuf.Timestamp
import com.google.protobuf.util.Durations.fromMillis
import com.google.protobuf.util.Timestamps
import io.spine.time.LocalDateTime
import io.spine.time.LocalDateTimes
import java.time.Instant
import java.time.LocalDateTime.ofInstant
import java.time.ZoneOffset.UTC

/**
 * Five hundred milliseconds.
 *
 * To shift the time into the past or future, we add or subtract a difference of this amount.
 *
 * There are two reasons for choosing 500 milliseconds:
 *
 * 1. The generated code uses `io.spine.base.Time.currentTime()` to get the current timestamp
 *    for comparison. In turn, this method relies on `io.spine.base.Time.SystemTimeProvider`
 *    by default, which has millisecond precision.
 * 2. Adding too small an amount of time to make the stamp denote "future" might be unreliable.
 *    As it could catch up `now` by the time `Time.currentTime()` is invoked.
 */
private const val HALF_OF_SECOND: Long = 500

internal object TemporalFixtures {

    fun pastTime(): LocalDateTime {
        val current = Instant.now() // It is a UTC stamp.
        return LocalDateTimes.of(ofInstant(current.minusMillis(HALF_OF_SECOND), UTC))
    }

    fun futureTime(): LocalDateTime {
        val current = Instant.now() // It is a UTC stamp.
        return LocalDateTimes.of(ofInstant(current.plusMillis(HALF_OF_SECOND), UTC))
    }
}

internal object TimestampFixtures {

    fun pastTime(): Timestamp =
        Timestamps.subtract(Timestamps.now(), fromMillis(HALF_OF_SECOND))

    fun futureTime(): Timestamp =
        Timestamps.add(Timestamps.now(), fromMillis(HALF_OF_SECOND))
}
