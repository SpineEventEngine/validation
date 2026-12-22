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

import io.spine.tools.validation.ValidationPlugin
import io.spine.tools.validation.java.setonce.SetOnceRenderer
import java.util.ServiceLoader

/**
 * An implementation of [ValidationPlugin] for Java language.
 *
 * The validation constraints for Java are implemented with two renderers:
 *
 * 1. [JavaValidationRenderer][io.spine.tools.validation.java.JavaValidationRenderer]
 *   is the main renderer for Java. It renders the validation
 *   code for all options that perform an assertion upon a message field value.
 *
 * 2. [SetOnceRenderer][io.spine.tools.validation.java.setonce.SetOnceRenderer]
 *   is responsible for the validation code of `(set_once)` option.
 *   It is a standalone renderer because it significantly differs from the rest of constraints.
 *   Its implementation modifies the message builder behavior, affecting every setter or merge
 *   method that can change the field value.
 */
@Suppress("unused") // Accessed via reflection.
public open class JavaValidationPlugin : ValidationPlugin(
    renderers = listOf(
        JavaValidationRenderer(customGenerators = customOptions.map { it.generator }),
        SetOnceRenderer()
    ),
    views = customOptions.flatMap { it.view }.toSet(),
    reactions = customOptions.flatMap { it.reactions }.toSet(),
)

/**
 * Dynamically discovered instances of custom [ValidationOption]s.
 */
private val customOptions: List<ValidationOption> by lazy {
    ServiceLoader.load(ValidationOption::class.java)
        .filterNotNull()
}
