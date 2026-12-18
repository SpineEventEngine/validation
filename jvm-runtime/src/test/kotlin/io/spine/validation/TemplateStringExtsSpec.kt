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

import com.google.protobuf.Timestamp
import io.kotest.matchers.maps.shouldContain
import io.spine.code.proto.FieldDeclaration
import io.spine.validation.StandardPlaceholder.FIELD_PATH
import io.spine.validation.StandardPlaceholder.FIELD_TYPE
import io.spine.validation.StandardPlaceholder.GOES_COMPANION
import io.spine.validation.StandardPlaceholder.PARENT_TYPE
import io.spine.validation.StandardPlaceholder.REGEX_PATTERN
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`TemplateStringExts` should")
internal class TemplateStringExtsSpec {

    private val secondsField = FieldDeclaration(
        Timestamp.getDescriptor().findFieldByNumber(Timestamp.SECONDS_FIELD_NUMBER)
    )

    @Test
    fun `fill placeholders from a field declaration`() {
        val template = io.spine.string.TemplateString.newBuilder()
            .withField(secondsField)
            .build()

        template.placeholderValueMap.let {
            it shouldContain (FIELD_PATH.value.name to "seconds")
            it shouldContain (FIELD_TYPE.value.name to "long")
            it shouldContain (PARENT_TYPE.value.name to "google.protobuf.Timestamp")
        }
    }

    @Test
    fun `fill companion placeholder`() {
        val template = io.spine.string.TemplateString.newBuilder()
            .withCompanion(secondsField)
            .build()

        template.placeholderValueMap shouldContain (GOES_COMPANION.value.name to "seconds")
    }

    @Test
    fun `fill regex pattern placeholder`() {
        val pattern = "^[a-z]+$"
        val template = io.spine.string.TemplateString.newBuilder()
            .withRegex(pattern)
            .build()

        template.placeholderValueMap shouldContain (REGEX_PATTERN.value.name to pattern)
    }
}
