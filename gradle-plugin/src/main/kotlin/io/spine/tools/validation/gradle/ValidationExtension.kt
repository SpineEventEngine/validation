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

package io.spine.tools.validation.gradle

import javax.inject.Inject
import org.gradle.api.Action
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Property

/**
 * The extension added to the [RootExtension][io.spine.tools.gradle.root.RootExtension]
 * by the [ValidationGradlePlugin].
 */
public abstract class ValidationExtension @Inject public constructor(objects: ObjectFactory) {

    /**
     * Tells if Validation compiler is enabled in the project.
     *
     * Defaults to `true`. Set to `false` to disable validation code generation
     * for this project, while keeping the runtime dependency.
     */
    public val enabled: Property<Boolean> = objects.property(Boolean::class.java)

    /**
     * Configuration for the Java target of the Validation Compiler.
     */
    public val java: Java = objects.newInstance(Java::class.java)

    init {
        enabled.convention(true)
    }

    /**
     * Configures the Java target of the Validation Compiler using a Gradle DSL block.
     *
     * Equivalent to mutating [java] directly.
     */
    public fun java(action: Action<Java>) {
        action.execute(java)
    }

    /**
     * Configuration for the Java target of the Validation Compiler.
     *
     * Holds per-target settings consumed by the
     * `io.spine.tools.validation.java.JavaValidationRenderer`.
     */
    public abstract class Java @Inject public constructor(objects: ObjectFactory) {

        /**
         * Per-kind toggles for suppressing warnings emitted by the Java
         * target of the Validation Compiler.
         *
         * Configure via the nested [suppressWarnings] block:
         * ```kotlin
         * spine {
         *     validation {
         *         java {
         *             suppressWarnings {
         *                 unsignedFields.set(true)
         *             }
         *         }
         *     }
         * }
         * ```
         */
        public val suppressWarnings: SuppressWarnings =
            objects.newInstance(SuppressWarnings::class.java)

        /**
         * Configures per-kind warning suppression toggles using a Gradle DSL block.
         *
         * Equivalent to mutating [suppressWarnings] directly.
         */
        public fun suppressWarnings(action: Action<SuppressWarnings>) {
            action.execute(suppressWarnings)
        }

        /**
         * Holds the per-kind warning suppression toggles for the Java target
         * of the Validation Compiler.
         *
         * Each property defaults to `false` — the warning is emitted. Set a
         * property to `true` to silence the warning in the build output
         * without disabling validation itself.
         */
        public abstract class SuppressWarnings
        @Inject public constructor(objects: ObjectFactory) {

            /**
             * Suppress the "unsigned integer types are not supported in Java"
             * warning for `uint32`/`uint64` fields constrained by `(range)`,
             * `(min)`, or `(max)`.
             *
             * Defaults to `false`. Set to `true` to silence the warning when
             * unsigned integers are used intentionally and the Java-side
             * handling has been considered.
             */
            public val unsignedFields: Property<Boolean> =
                objects.property(Boolean::class.java)

            init {
                unsignedFields.convention(false)
            }
        }
    }

    public companion object {

        /**
         * The name of the extension.
         */
        public const val NAME: String = "validation"
    }
}
