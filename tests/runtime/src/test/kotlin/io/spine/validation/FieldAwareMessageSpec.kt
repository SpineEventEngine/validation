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

import io.kotest.matchers.shouldBe
import io.spine.validation.given.BrokenFieldAware
import io.spine.validation.given.FieldAwareMsg
import io.spine.validation.given.msg
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("`FieldAwareMessage` should")
internal class FieldAwareMessageSpec {

    @Test
    fun `read values when 'readValues' is properly implemented`() {
        val msg = msg()
        val state = FieldAwareMsg(msg)

        state.checkFieldsReachable() shouldBe true
    }

    @Test
    fun `fail to read values when 'readValues' has implementation issues`() {
        val msg = msg()
        val state = BrokenFieldAware(msg)

        assertThrows<IllegalArgumentException> {
            state.checkFieldsReachable()
        }
    }
}
