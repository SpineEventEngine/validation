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

package io.spine.tools.validation.java.generate.option.bound

import io.spine.annotation.VisibleForTesting
import io.spine.tools.compiler.ast.File
import io.spine.tools.compiler.ast.Span
import java.util.concurrent.ConcurrentHashMap

/**
 * Reports unsigned-integer warnings once per source location.
 *
 * The deduplication set and the [enabled] flag are process-wide. Callers MUST
 * invoke [clear] at the start of every compilation run; otherwise, in a
 * long-running Gradle daemon, the set carries over between builds and silently
 * suppresses warnings on subsequent runs.
 *
 * Whether warnings are emitted at all is controlled by [enabled], which the
 * `JavaValidationRenderer` sets from the `JavaValidationRendererSettings`
 * settings written by the Validation Gradle plugin. When disabled, [report]
 * becomes a no-op.
 */
internal object UnsignedIntegerWarnings {

    private val reported = ConcurrentHashMap.newKeySet<String>()

    @Volatile
    private var enabled: Boolean = true

    /**
     * Turns reporting on or off for the current compilation pass.
     *
     * Reset to `true` by [clear]; the renderer calls [setEnabled] after [clear]
     * to apply the user-configured value from
     * `JavaValidationRendererSettings.suppressWarnings.unsignedFields`.
     */
    fun setEnabled(enabled: Boolean) {
        this.enabled = enabled
    }

    fun report(file: File, span: Span, warning: () -> Unit) {
        report(key(file, span), warning)
    }

    @VisibleForTesting
    fun report(key: String, warning: () -> Unit) {
        if (!enabled) {
            return
        }
        if (reported.add(key)) {
            warning()
        }
    }

    /**
     * Drops all recorded source locations and restores the default
     * "warnings on" state.
     *
     * Must be invoked before each compilation pass starts so that daemon-resident
     * state does not leak between Gradle builds and silently suppress warnings.
     */
    fun clear() {
        reported.clear()
        enabled = true
    }

    private fun key(file: File, span: Span): String = "$file:$span"
}
