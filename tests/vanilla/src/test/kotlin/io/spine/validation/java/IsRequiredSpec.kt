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

package io.spine.validation.java

import com.google.common.truth.Truth.assertThat
import com.google.protobuf.Message
import io.spine.testing.TestValues.randomString
import io.spine.validation.NonValidated
import io.spine.validation.Validate.violationsOf
import io.spine.string.format
import io.spine.tools.validation.java.given.Fish
import io.spine.tools.validation.java.given.Meal
import io.spine.tools.validation.java.given.Sauce
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`(is_required)` constraint should be compiled so that")
internal class IsRequiredSpec {

    private fun assertValid(message: Message) = assertThat(violationsOf(message)).isEmpty()

    @Test
    fun `throw if required field group is not set`() {
        val message = mealPartial {
            cheese = Sauce.getDefaultInstance()
        }
        val violations = violationsOf(message)
        assertThat(violations)
            .hasSize(1)
        assertThat(violations[0].message.format())
            .contains("choice")
    }

    @Test
    fun `not throw if required field group is set`() {
        val fish = randomFish()
        val message = Meal.newBuilder()
            .setCheese(Sauce.getDefaultInstance())
            .setFish(fish)
            .buildPartial()
        assertValid(message)
    }

    @Test
    fun `ignore non-required field groups`() {
        val anyFish = randomFish()
        val message = mealPartial {
            fish = anyFish
        }
        assertValid(message)
    }

}

private fun randomFish(): Fish = Fish.newBuilder()
    .setDescription(randomString())
    .build()

private fun mealPartial(block: Meal.Builder.() -> Unit): @NonValidated Meal {
    val result = Meal.newBuilder()
    block(result)
    return result.buildPartial()
}
