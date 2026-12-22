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

import com.google.protobuf.Descriptors.Descriptor
import com.google.protobuf.Message
import io.spine.option.OptionsProto
import io.spine.tools.compiler.protobuf.descriptor

/**
 * Returns the default error message from the given option descriptor.
 *
 * The descriptor should be marked with the `(default_message)` option.
 * If the option is absent, an empty message is returned.
 */
public val Descriptor.defaultMessage: String
    get() = options.getExtension(OptionsProto.defaultMessage)

/**
 * Returns the value of the `(default_message)` option applied
 * to the message option of type [T].
 *
 * Return an empty string, if the message type [T] does not have
 * this option applied.
 */
internal inline fun <reified T : Message> defaultErrorMessage(): String {
    val descriptor = T::class.descriptor
    return descriptor.defaultMessage
}
