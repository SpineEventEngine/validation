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
import io.spine.base.fieldPath
import io.spine.protobuf.TypeConverter.toAny
import io.spine.validation.NonValidated
import io.spine.validation.Validated
import io.spine.validation.ValidationError
import io.spine.validation.constraintViolation
import io.spine.tools.validation.java.given.ProtoSet
import java.util.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`(distinct)` option should be compiled, so that")
internal class DistinctConstraintSpec {

    @Test
    @SuppressWarnings("ForbiddenComment")
    fun `duplicates result is a violation`() {
        val same = "123"
        val msg = protoSetPartial(same, "321", same)
        val error: Optional<ValidationError> = msg.validate()
        assertThat(error)
            .isPresent()

        val expected = constraintViolation {
            fieldPath { fieldName.add("element") }
        }
        val violations = error.get().constraintViolationList
        assertThat(violations)
            .comparingExpectedFieldsOnly()
            .containsExactly(expected)
    }

    @Test
    fun `unique elements do not result in a violation`() {
        val msg = protoSet("42", 42, 42.0f, 42.0)
        assertThat(msg.validate()).isEmpty()
    }

    @Test
    fun `empty list does not result in a violation`() {
        val msg = protoSet()
        assertThat(msg.validate())
            .isEmpty()
    }
}

private fun protoSet(): @Validated ProtoSet = ProtoSet.newBuilder().build()

private fun <T : Any> protoSet(vararg element: T): @Validated ProtoSet {
    val result = ProtoSet.newBuilder()
    element.forEach { result.addElement(toAny(it)) }
    return result.build()
}

private fun <T : Any> protoSetPartial(vararg element: T): @NonValidated ProtoSet {
    val result = ProtoSet.newBuilder()
    element.forEach { result.addElement(toAny(it)) }
    return result.buildPartial()
}
