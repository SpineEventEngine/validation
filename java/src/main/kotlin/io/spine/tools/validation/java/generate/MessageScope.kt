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

package io.spine.tools.validation.java.generate

import com.google.protobuf.Message
import io.spine.tools.compiler.jvm.This

/**
 * Scope variables available within the message class.
 */
public object MessageScope {

    /**
     * An implicit `this` reference to the message class.
     *
     * Can be used to access methods and fields of the message class.
     */
    public val message: This<Message> = This(explicit = false)
}
