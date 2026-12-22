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

import io.spine.base.Identifier
import io.spine.test.validate.AggregateState
import io.spine.test.validate.ProjectionState
import io.spine.test.validate.aggregateState
import io.spine.test.validate.command.EntityIdMsgFieldValue
import io.spine.test.validate.command.EntityIdStringFieldValue
import io.spine.test.validate.command.entityIdMsgFieldValue
import io.spine.test.validate.command.entityIdStringFieldValue
import io.spine.validation.ValidationOfConstraintTest.Companion.VALIDATION_SHOULD
import io.spine.validation.given.MessageValidatorTestEnv
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow

@DisplayName(VALIDATION_SHOULD + "validate an entity ID")
internal class EntityIdSpec : ValidationOfConstraintTest() {

    @Nested inner class
    `in a command file and` {

        @Test
        fun `find out that non-default message is valid`() {
            val state = assertDoesNotThrow {
                entityIdMsgFieldValue {
                    value = newStringValue()
                }
            }
            assertValid(state)
        }

        @Test
        fun `find out that default message is NOT valid`() {
            val msg = EntityIdMsgFieldValue.getDefaultInstance()
            assertNotValid(msg)
        }

        @Test
        fun `find out that empty string is NOT valid`() {
            val msg = EntityIdStringFieldValue.getDefaultInstance()
            assertNotValid(msg)
        }

        @Test
        fun `find out that non-empty string is valid`() {
            val state = assertDoesNotThrow {
                entityIdStringFieldValue {
                    value = Identifier.newUuid()
                }
            }
            assertValid(state)
        }

        @Test
        fun `provide a violation if is not valid`() {
            val msg = EntityIdMsgFieldValue.getDefaultInstance()
            assertSingleViolation(msg, MessageValidatorTestEnv.VALUE)
        }
    }

    @Nested inner class
    `in a state and` {

        @Test
        fun `consider it required by default`() {
            val stateWithDefaultId = AggregateState.getDefaultInstance()
            assertNotValid(stateWithDefaultId)
        }

        @Test
        fun `match only the first field named 'id' or ending with '_id'`() {
            val onlyEntityIdSet = assertDoesNotThrow {
                // Only ID set.
                aggregateState {
                    entityId = Identifier.newUuid()
                }
            }
            assertValid(onlyEntityIdSet)
        }

        @Test
        fun `not consider it '(required)' if the option is set explicitly to false`() {
            val stateWithDefaultId = ProjectionState.getDefaultInstance()
            assertValid(stateWithDefaultId)
        }
    }
}
