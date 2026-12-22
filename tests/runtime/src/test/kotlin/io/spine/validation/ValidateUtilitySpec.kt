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

import com.google.common.testing.NullPointerTester
import com.google.protobuf.Message
import io.kotest.matchers.shouldBe
import io.spine.base.Time
import io.spine.string.templateString
import io.spine.testing.UtilityClassTest
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`Validate` utility class should")
internal class ValidateUtilitySpec : UtilityClassTest<Validate>(Validate::class.java) {

    override fun configure(tester: NullPointerTester) {
        super.configure(tester)
        tester.setDefault(Message::class.java, Time.currentTime())
    }

    @Test
    fun `format message from constraint violation`() {
        val template = templateString {
            withPlaceholders = "test \${val1} test \${val2}"
            placeholderValue.put("val1", "1")
            placeholderValue.put("val2", "2")
        }
        val violation = constraintViolation { message = template }
        val formatted = ViolationText.of(violation).toString()

        formatted shouldBe "test 1 test 2"
    }
}
