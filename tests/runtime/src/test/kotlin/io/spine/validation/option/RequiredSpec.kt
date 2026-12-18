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

package io.spine.validation.option

import com.google.protobuf.StringValue
import io.spine.base.Identifier
import io.spine.test.validate.Planet
import io.spine.test.validate.RepeatedRequiredStringValue
import io.spine.test.validate.RequiredBytes
import io.spine.test.validate.RequiredEnum
import io.spine.test.validate.RequiredString
import io.spine.test.validate.RequiredStringValue
import io.spine.test.validate.repeatedRequiredStringValue
import io.spine.test.validate.requiredBytes
import io.spine.test.validate.requiredStringValue
import io.spine.validation.ValidationOfConstraintTest
import io.spine.validation.ValidationOfConstraintTest.Companion.VALIDATION_SHOULD
import io.spine.validation.given.MessageValidatorTestEnv
import io.spine.validation.newByteString
import io.spine.validation.newStringValue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName(VALIDATION_SHOULD + "analyze `(required)` option and")
internal class RequiredSpec : ValidationOfConstraintTest() {
    
    @Test
    fun `find out that required 'Message' field is set`() = assertValid {
        RequiredStringValue.newBuilder()
            .setValue(newStringValue())
            .build()
    }

    @Test
    fun `find out that required message field is NOT set`() = assertNotValid(
        RequiredStringValue.getDefaultInstance()
    )

    @Test
    fun `find out that required 'String' field is set`() = assertValid {
        RequiredString.newBuilder()
            .setValue(Identifier.newUuid())
            .build()
    }

    @Test
    fun `find out that required 'String' field is NOT set`() {
        val invalidMsg = RequiredString.getDefaultInstance()
        assertNotValid(invalidMsg)
    }

    @Test
    fun `find out that required 'ByteString' field is set`() = assertValid {
        requiredBytes {
            value = newByteString()
        }
    }

    @Test
    fun `find out that required 'ByteString' field is NOT set`() {
        assertCheckFails(
            RequiredBytes.getDefaultInstance()
        )
        assertDoesNotBuild {
            requiredStringValue {  }
        }
    }

    @Test
    fun `find out that required 'Enum' field is set`() = assertValid {
        RequiredEnum.newBuilder()
            .setValue(Planet.EARTH)
            .build()
    }

    @Test
    fun `find out that required 'Enum' field is NOT set`() = assertNotValid(
        RequiredEnum.getDefaultInstance()
    )

    @Test
    fun `find out that repeated required field has valid values`() = assertValid {
        RepeatedRequiredStringValue.newBuilder()
            .addValue(newStringValue())
            .addValue(newStringValue())
            .build()
    }

    @Test
    fun `find out that repeated required field has no values`() = assertNotValid(
        RepeatedRequiredStringValue.getDefaultInstance()
    )

    @Test
    fun `require non-default messages in 'repeated' with 'required'`() {
        assertDoesNotBuild {
            // Two default instances.
            repeatedRequiredStringValue {
                value.add(StringValue.getDefaultInstance())
                value.add(StringValue.getDefaultInstance())
            }
        }
        assertDoesNotBuild {
            repeatedRequiredStringValue {
                value.add(newStringValue()) // valid value
                value.add(StringValue.getDefaultInstance()) // empty value
            }
        }
    }

    @Test
    fun `consider field is valid if no required option set`() {
        val validMsg = StringValue.getDefaultInstance()
        assertValid(validMsg)
    }

    @Test
    fun `provide one valid violation if required field is NOT set`() {
        val invalidMsg = RequiredString.getDefaultInstance()
        assertSingleViolation(invalidMsg, MessageValidatorTestEnv.VALUE)
    }
}
