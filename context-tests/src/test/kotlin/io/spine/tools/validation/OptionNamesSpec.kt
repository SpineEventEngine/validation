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

package io.spine.tools.validation

import io.kotest.matchers.shouldBe
import io.spine.option.OptionsProto
import io.spine.tools.validation.option.DISTINCT
import io.spine.tools.validation.option.IS_REQUIRED
import io.spine.tools.validation.option.MAX
import io.spine.tools.validation.option.MIN
import io.spine.tools.validation.option.PATTERN
import io.spine.tools.validation.option.RANGE
import io.spine.tools.validation.option.REQUIRED
import io.spine.tools.validation.option.SET_ONCE
import io.spine.tools.validation.option.VALIDATE
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`OptionNames` should match a descriptor name for")
internal class OptionNamesSpec {

    @Test
    fun distinct() {
        DISTINCT shouldBe OptionsProto.distinct.descriptor.name
    }

    @Test
    fun is_required() {
        IS_REQUIRED shouldBe OptionsProto.isRequired.descriptor.name
    }

    @Test
    fun max() {
        MAX shouldBe OptionsProto.max.descriptor.name
    }

    @Test
    fun min() {
        MIN shouldBe OptionsProto.min.descriptor.name
    }

    @Test
    fun pattern() {
        PATTERN shouldBe OptionsProto.pattern.descriptor.name
    }

    @Test
    fun range() {
        RANGE shouldBe OptionsProto.range.descriptor.name
    }

    @Test
    fun required() {
        REQUIRED shouldBe OptionsProto.required.descriptor.name
    }

    @Test
    fun set_once() {
        SET_ONCE shouldBe OptionsProto.setOnce.descriptor.name
    }

    @Test
    fun validate() {
        VALIDATE shouldBe OptionsProto.validate.descriptor.name
    }

}
