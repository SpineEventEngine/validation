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

import io.spine.tools.compiler.jvm.JavaValueConverter

/**
 * An [OptionGenerator] that converts Protobuf values to their Java representations.
 *
 * When [validation #199](https://github.com/SpineEventEngine/validation-compiler/issues/199)
 * is addressed, this class should be deprecated and then removed.
 */
public abstract class OptionGeneratorWithConverter : OptionGenerator() {

    /**
     * Converts Protobuf values to their Java representations.
     */
    protected val converter: JavaValueConverter by lazy {
        JavaValueConverter(typeSystem)
    }
}
