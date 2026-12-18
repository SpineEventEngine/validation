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
import com.google.common.truth.extensions.proto.ProtoTruth.assertThat
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.optional.shouldBePresent
import io.spine.base.FieldPath
import io.spine.base.Identifier
import io.spine.base.Time.currentTime
import io.spine.validation.ConstraintViolation
import io.spine.validation.ValidatableMessage
import io.spine.tools.validation.java.given.ArchiveId
import io.spine.tools.validation.java.given.Paper
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`(goes)` option should be compiled so that")
internal class GoesConstraintSpec {

    private fun assertValid(m: ValidatableMessage) = assertThat(m.validate()).isEmpty()

    private fun generate() = ArchiveId.newBuilder().setUuid(Identifier.newUuid()).build()

    @Test
    fun `if associated field is not set and the target field is set 'a violation is produced'`() {
        val paper = Paper.newBuilder()
            .setWhenArchived(currentTime())
            .buildPartial()

        val error = paper.validate()
        error.shouldBePresent()

        val violations = error.get().constraintViolationList
        violations shouldHaveSize 1

        assertThat(violations[0])
            .comparingExpectedFieldsOnly()
            .isEqualTo(
                ConstraintViolation.newBuilder()
                    .setTypeName(paper.descriptorForType.fullName)
                    .setFieldPath(
                        FieldPath.newBuilder()
                            .addFieldName("when_archived")
                    )
                    .build()
            )
    }

    @Test
    fun `if both fields are set, no violation`() {
        val paper = Paper.newBuilder()
            .setArchive(generate())
            .setWhenArchived(currentTime())
            .build()
        assertValid(paper)
    }

    @Test
    fun `if neither field is set, no violation`() {
        val paper = Paper.newBuilder().build()
        assertValid(paper)
    }

    @Test
    fun `if the associated field is set and target is not set, no violation`() {
        val paper = Paper.newBuilder()
            .setArchive(generate())
            .build()
        assertValid(paper)
    }
}

