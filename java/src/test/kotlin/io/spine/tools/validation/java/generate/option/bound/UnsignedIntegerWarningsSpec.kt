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

package io.spine.tools.validation.java.generate.option.bound

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`UnsignedIntegerWarnings` should")
internal class UnsignedIntegerWarningsSpec {

    @BeforeEach
    fun setUp() {
        UnsignedIntegerWarnings.clear()
    }

    @Test
    fun `report warning only once for the same location`() {
        var reports = 0

        UnsignedIntegerWarnings.report("same-location") {
            reports++
        }
        UnsignedIntegerWarnings.report("same-location") {
            reports++
        }

        reports shouldBe 1
    }

    @Test
    fun `report warning for each distinct location`() {
        var reports = 0

        UnsignedIntegerWarnings.report("location-1") {
            reports++
        }
        UnsignedIntegerWarnings.report("location-2") {
            reports++
        }

        reports shouldBe 2
    }

    @Test
    fun `suppress all reports when disabled`() {
        var reports = 0
        UnsignedIntegerWarnings.setEnabled(false)

        UnsignedIntegerWarnings.report("location-1") {
            reports++
        }
        UnsignedIntegerWarnings.report("location-2") {
            reports++
        }

        reports shouldBe 0
    }

    @Test
    fun `reset 'enabled' to true on clear`() {
        var reports = 0
        UnsignedIntegerWarnings.setEnabled(false)
        UnsignedIntegerWarnings.clear()

        UnsignedIntegerWarnings.report("location-1") {
            reports++
        }

        reports shouldBe 1
    }
}
