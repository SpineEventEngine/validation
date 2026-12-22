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

package io.spine.tools.validation.java

import io.spine.annotation.SPI
import io.spine.tools.compiler.plugin.Reaction
import io.spine.tools.compiler.plugin.View
import io.spine.tools.validation.java.generate.OptionGenerator

/**
 * Extends the Validation library with code generation for
 * the custom validation option in Java.
 *
 * Implementations of this interface are discovered via the Java Service Loader
 * mechanism by [JavaValidationPlugin]. Correspondingly, the implementations must be registered in
 * `META-INF/services/io.spine.tools.validation.java.ValidationOption` file.
 * The easy way to create such a file is to use
 * the [AutoService](https://github.com/google/auto/blob/main/service/README.md)
 * annotation processor.
 */
@SPI
public interface ValidationOption {

    /**
     * The [reactions][io.spine.tools.compiler.plugin.Reaction] added by the option.
     */
    public val reactions: Set<Reaction<*>>

    /**
     * The [views][io.spine.tools.compiler.plugin.View] added by the option.
     */
    public val view: Set<Class<out View<*, *, *>>>

    /**
     * The option [generator][OptionGenerator] for Java.
     */
    public val generator: OptionGenerator
}
