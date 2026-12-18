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

package io.spine.tools.validation.test

import com.google.auto.service.AutoService
import io.spine.tools.compiler.plugin.Reaction
import io.spine.tools.compiler.plugin.View
import io.spine.tools.validation.java.ValidationOption
import io.spine.tools.validation.java.generate.OptionGenerator

/**
 * Extends the Java validation with the custom `(currency)` option.
 */
@AutoService(ValidationOption::class)
public class CurrencyOption : ValidationOption {

    override val reactions: Set<Reaction<*>> = setOf(CurrencyReaction())

    override val view: Set<Class<out View<*, *, *>>> = setOf(CurrencyView::class.java)

    override val generator: OptionGenerator = CurrencyGenerator()
}
