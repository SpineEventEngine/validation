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

import io.spine.tools.compiler.plugin.Plugin
import io.spine.tools.compiler.plugin.Reaction
import io.spine.tools.compiler.plugin.View
import io.spine.tools.compiler.plugin.ViewRepository
import io.spine.tools.compiler.render.Renderer
import io.spine.tools.validation.bound.MaxFieldView
import io.spine.tools.validation.bound.MaxReaction
import io.spine.tools.validation.bound.MinFieldView
import io.spine.tools.validation.bound.MinReaction
import io.spine.tools.validation.bound.RangeFieldView
import io.spine.tools.validation.bound.RangeReaction
import io.spine.tools.validation.option.ChoiceGroupView
import io.spine.tools.validation.option.ChoiceReaction
import io.spine.tools.validation.option.DistinctFieldView
import io.spine.tools.validation.option.DistinctReaction
import io.spine.tools.validation.option.GoesFieldView
import io.spine.tools.validation.option.GoesReaction
import io.spine.tools.validation.option.IfHasDuplicatesReaction
import io.spine.tools.validation.option.IfInvalidReaction
import io.spine.tools.validation.option.IfSetAgainReaction
import io.spine.tools.validation.option.IsRequiredReaction
import io.spine.tools.validation.option.PatternFieldView
import io.spine.tools.validation.option.PatternReaction
import io.spine.tools.validation.option.RequireMessageView
import io.spine.tools.validation.option.RequireReaction
import io.spine.tools.validation.option.SetOnceFieldView
import io.spine.tools.validation.option.SetOnceReaction
import io.spine.tools.validation.option.ValidateReaction
import io.spine.tools.validation.option.ValidatedFieldView
import io.spine.tools.validation.option.required.IfMissingReaction
import io.spine.tools.validation.option.required.RequiredFieldView
import io.spine.tools.validation.option.required.RequiredReaction

/**
 * The basic implementation of ProtoData validation plugin, which builds
 * language-agnostic representation of the declared constraints.
 *
 * The concrete implementations should provide [renderers], which implement
 * these constraints for a specific programming language.
 */
public abstract class ValidationPlugin(
    renderers: List<Renderer<*>> = emptyList(),
    views: Set<Class<out View<*, *, *>>> = setOf(),
    viewRepositories: Set<ViewRepository<*, *, *>> = setOf(),
    reactions: Set<Reaction<*>> = setOf(),
) : Plugin(
    renderers = renderers,
    views = views + setOf(
        RequiredFieldView::class.java,
        PatternFieldView::class.java,
        GoesFieldView::class.java,
        DistinctFieldView::class.java,
        ValidatedFieldView::class.java,
        RangeFieldView::class.java,
        MaxFieldView::class.java,
        MinFieldView::class.java,
        SetOnceFieldView::class.java,
        ChoiceGroupView::class.java,
        RequireMessageView::class.java,
    ),
    viewRepositories = viewRepositories,
    reactions = reactions + setOf<Reaction<*>>(
        RequiredReaction(),
        IfMissingReaction(),
        RangeReaction(),
        MinReaction(),
        MaxReaction(),
        DistinctReaction(),
        IfHasDuplicatesReaction(),
        ValidateReaction(),
        IfInvalidReaction(),
        PatternReaction(),
        ChoiceReaction(),
        IsRequiredReaction(),
        GoesReaction(),
        SetOnceReaction(),
        IfSetAgainReaction(),
        RequireReaction()
    )
) // Plugin
