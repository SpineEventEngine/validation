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

package io.spine.test.options.setonce

import com.google.protobuf.ByteString
import com.google.protobuf.Timestamp
import com.google.protobuf.util.Timestamps
import io.spine.test.tools.validate.Name
import io.spine.test.tools.validate.YearOfStudy
import io.spine.test.tools.validate.name

/**
 * Test environment for `(set_once)` option.
 *
 * This object declares two distinct constants for each Java field type.
 * Tests use them to verify whether a field with a non-default value can be
 * overridden by another non-default value.
 *
 * Please note, in Java, there are only two integer types, which are used
 * to cover ten Protobuf integer types. All 32-bit numbers are mapped to `int`
 * and all 64bit numbers are mapped to `long`.
 */
object SetOnceTestEnv {

    const val STUDENT1: String = "student-1"
    const val STUDENT2: String = "student-2"

    val JACK: Name = name { value = "Jack" }
    val DONALD: Name = name { value = "Donald" }

    val BIRTHDAY1: Timestamp = Timestamps.fromSeconds(1_000_000_000L)
    val BIRTHDAY2: Timestamp = Timestamps.fromSeconds(1_700_000_000L)

    const val SHORT_HEIGHT: Double = 1.55
    const val TALL_HEIGHT: Double = 1.88

    const val FIFTY_KG: Float = 55.5f
    const val EIGHTY_KG: Float = 88.8f

    const val NO: Boolean = false
    const val YES: Boolean = true

    val CERT1: ByteString = ByteString.copyFromUtf8("certificate_1")
    val CERT2: ByteString = ByteString.copyFromUtf8("certificate_2")

    val FIRST_YEAR: YearOfStudy = YearOfStudy.YOS_FIRST
    val THIRD_YEAR: YearOfStudy = YearOfStudy.YOS_THIRD

    const val TWO: Int = 2
    const val EIGHT: Int = 8

    const val TWENTY: Long = 20
    const val SEVENTY: Long = 80
}
