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

import io.spine.test.validate.Hours
import io.spine.test.validate.NumRanges
import io.spine.test.validate.RangesHolder
import io.spine.test.validate.hours
import io.spine.test.validate.rangesHolder
import io.spine.validation.ValidationOfConstraintTest
import io.spine.validation.ValidationOfConstraintTest.Companion.VALIDATION_SHOULD
import java.util.stream.DoubleStream
import java.util.stream.IntStream
import java.util.stream.LongStream
import java.util.stream.Stream
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

@Suppress("unused") // methods are invoked via `@MethodSource`.
@DisplayName(VALIDATION_SHOULD + "analyze `(range)` option and find out that")
internal class RangeSpec : ValidationOfConstraintTest() {

    @Nested
    internal inner class Integers {

        @ParameterizedTest
        @MethodSource("$PACKAGE.RangeSpec#validHours")
        fun `fit into the defined range`(hour: Int) {
            val msg = hourRange(hour)
            assertValid(msg)
        }

        @ParameterizedTest
        @MethodSource("$PACKAGE.RangeSpec#invalidHours")
        fun `do not fit into the defined range`(hour: Int) = assertDoesNotBuild {
            hourRange(hour)
        }

        private fun hourRange(hour: Int): NumRanges = validRange().setHour(hour).build()
    }

    @Nested
    internal inner class Longs {

        @ParameterizedTest
        @MethodSource("$PACKAGE.RangeSpec#validMinutes")
        fun `fit into the defined range`(minute: Long) = assertValid {
            minuteRange(minute)
        }

        @ParameterizedTest
        @MethodSource("$PACKAGE.RangeSpec#invalidMinutes")
        fun `do not fit into the defined range`(minute: Long) = assertDoesNotBuild {
            minuteRange(minute)
        }

        private fun minuteRange(minute: Long): NumRanges =
            validRange().setMinute(minute).build()
    }

    @Nested
    internal inner class Floats {

        @ParameterizedTest
        @MethodSource("$PACKAGE.RangeSpec#validDegrees")
        fun `fit into the defined range`(degree: Float) = assertValid {
            floatRange(degree)
        }

        @ParameterizedTest
        @MethodSource("$PACKAGE.RangeSpec#invalidDegrees")
        fun `do not fit into the defined range`(degree: Float) = assertDoesNotBuild {
            floatRange(degree)
        }

        private fun floatRange(degree: Float): NumRanges =
            validRange().setDegree(degree).build()
    }

    @Nested
    internal inner class Doubles {

        @ParameterizedTest
        @MethodSource("$PACKAGE.RangeSpec#validAngles")
        fun `fit into the defined range`(angle: Double) = assertValid {
            doubleRange(angle)
        }

        @ParameterizedTest
        @MethodSource("$PACKAGE.RangeSpec#invalidAngles")
        fun `do not fit into the defined range`(angle: Double) = assertDoesNotBuild {
            doubleRange(angle)
        }

        private fun doubleRange(angle: Double): NumRanges =
            validRange().setAngle(angle).build()
    }

    @Nested
    @DisplayName("repeated option is")
    internal inner class RepeatedRange {

        @Test
        fun valid() = assertValid {
            hours {
                hour.addAll(validHours().toList())
            }
        }

        @Test
        fun invalid() = assertDoesNotBuild {
            Hours.newBuilder()
                .addAllHour(invalidHours().toList())
                .build()
        }
    }

    companion object {

        const val PACKAGE = "io.spine.validation.option"

        @JvmStatic
        fun holderOf(ranges: NumRanges): RangesHolder = rangesHolder {
            this.ranges = ranges
        }

        @JvmStatic
        fun validRange(): NumRanges.Builder =
            NumRanges.newBuilder()
                .setHour(1)
                .setAngle(1.0)
                .setDegree(1f)
                .setMinute(1)

        @JvmStatic
        fun invalidHalfDayHours(): Stream<Int> =
            IntStream.of(-1, 13, 23, 24, Int.MAX_VALUE, Int.MIN_VALUE).boxed()

        @JvmStatic
        fun invalidHours(): Stream<Int> =
            IntStream.of(-1, 24, Int.MAX_VALUE, Int.MIN_VALUE).boxed()

        @JvmStatic
        fun validHours(): Stream<Int> = IntStream.range(0, 23).boxed()

        @JvmStatic
        fun validHalfDayHours(): Stream<Int> = IntStream.range(0, 12).boxed()

        @JvmStatic
        fun invalidHalfHourMinutes(): Stream<Long> =
            LongStream.of(-1, 31, 59, 60, Long.MAX_VALUE, Long.MIN_VALUE).boxed()

        @JvmStatic
        fun invalidMinutes(): Stream<Long> =
            LongStream.of(-1, 60, 61, Long.MAX_VALUE, Long.MIN_VALUE).boxed()

        @JvmStatic
        fun validMinutes(): Stream<Long> = LongStream.range(0, 59).boxed()

        @JvmStatic
        fun validHalfHourMinutes(): Stream<Long> = LongStream.range(0, 29).boxed()

        @JvmStatic
        fun invalidHalfRangeDegrees(): Stream<Float> = DoubleStream.of(
            -1.0,
            180.0,
            180.1,
            Float.MAX_VALUE.toDouble(),
            (-Float.MAX_VALUE).toDouble()
        )
            .boxed()
            .map { obj: Double -> obj.toFloat() }

        @JvmStatic
        fun invalidDegrees(): Stream<Float> = DoubleStream.of(
            -1.0,
            360.0,
            360.1,
            Float.MAX_VALUE.toDouble(),
            (-Float.MAX_VALUE).toDouble()
        )
            .boxed()
            .map { obj: Double -> obj.toFloat() }

        @JvmStatic
        fun validDegrees(): Stream<Float> =
            DoubleStream.of(0.0, 0.54, 1.23, 31.3, 40.0, 59.9, 180.1, 359.9).boxed()
                .map { obj: Double -> obj.toFloat() }

        @JvmStatic
        fun validHalfRangeDegrees(): Stream<Float> =
            DoubleStream.of(0.0, 0.54, 1.23, 31.3, 40.0, 59.9, 179.9).boxed()
                .map { obj: Double -> obj.toFloat() }

        @JvmStatic
        fun invalidHalfRangeAngles(): Stream<Double> =
            DoubleStream.of(-1.0, 0.0, 90.0, 90.1, Double.MAX_VALUE, -Double.MAX_VALUE).boxed()

        @JvmStatic
        fun invalidAngles(): Stream<Double> =
            DoubleStream.of(-1.0, 0.0, 180.0, 180.1, Double.MAX_VALUE, -Double.MAX_VALUE).boxed()

        @JvmStatic
        fun validAngles(): Stream<Double> =
            DoubleStream.of(0.01, 0.54, 1.23, 31.3, 40.0, 59.9, 179.9).boxed()

        @JvmStatic
        fun validHalfRangeAngles(): Stream<Double> =
            DoubleStream.of(0.01, 0.54, 1.23, 31.3, 40.0, 59.9, 89.9).boxed()
    }
}
