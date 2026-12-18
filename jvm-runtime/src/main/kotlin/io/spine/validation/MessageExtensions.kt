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

import com.google.protobuf.Message

/**
 * Creates a copy of this message by copies of its properties and then applying
 * values of properties defined in the given block.
 */
public fun <M: ValidatableMessage, B: ValidatingBuilder<M>> M.copy(block: B.() -> Unit): M {
    @Suppress("UNCHECKED_CAST") // ensured by the generated code
    val builder = this.toBuilder() as B
    builder.block()
    return builder.build()
}

/**
 * Verifies of this message instance matched the validation constraints, and returns `this` if so.
 *
 * @throws ValidationException if this message is not valid.
 */
public fun <M: Message> M.checkValid(): M = Validate.check(this)
