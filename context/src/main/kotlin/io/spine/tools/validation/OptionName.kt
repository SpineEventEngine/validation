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

/**
 * Path to the name field in `*OptionDiscovered` events.
 *
 * The main purpose of this constant is to set the field path when
 * filtering incoming events by the option name. It is usually used
 * in a pair with the constant containing the option name.
 *
 * An example of an event filtering in a reaction:
 *
 * ```
 *     @React
 *     override fun whenever(
 *         @Where(field = OPTION_NAME, equals = REQUIRED)
 *         event: FieldOptionDiscovered,
 *     ): EitherOf2<RequiredFieldDiscovered, NoReaction> {
 * ```
 */
public const val OPTION_NAME: String = "option.name"
