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
import io.kotest.matchers.string.shouldContain
import io.spine.logging.testing.ConsoleTap
import io.spine.logging.testing.tapConsole
import io.spine.testing.compiler.PipelineSetup
import io.spine.testing.compiler.acceptingOnly
import io.spine.testing.compiler.pipelineParams
import io.spine.testing.compiler.withRequestFile
import io.spine.testing.compiler.withSettingsDir
import io.spine.tools.code.SourceSetName
import io.spine.tools.compiler.params.WorkingDirectory
import io.spine.tools.validation.given.WithDeprecatedIfInvalid
import io.spine.tools.validation.given.WithDeprecatedIsRequired
import java.nio.file.Path
import kotlin.io.path.createDirectories
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Verifies that the validation compiler reports a deprecation warning when the
 * deprecated `(is_required)` and `(if_invalid)` options are used, exercising
 * [IsRequiredReaction][io.spine.tools.validation.option.IsRequiredReaction] and
 * [IfInvalidReaction][io.spine.tools.validation.option.IfInvalidReaction].
 *
 * Both reactions emit their message via `Compilation.warning(...)`, so the test
 * runs the compiler pipeline against a fixture and captures the console output.
 */
@DisplayName("The validation compiler should warn about a deprecated option")
internal class DeprecatedOptionsSpec {

    @TempDir
    lateinit var workingDir: Path

    @Test
    fun `'(is_required)' on a oneof group`() {
        val output = compile(WithDeprecatedIsRequired.getDescriptor())

        output shouldContain "(is_required)"
        output shouldContain "deprecated"
    }

    @Test
    fun `'(if_invalid)' on a field`() {
        val output = compile(WithDeprecatedIfInvalid.getDescriptor())

        output shouldContain "(if_invalid)"
        output shouldContain "deprecated"
    }

    private fun compile(descriptor: Descriptor): String {
        val wd = WorkingDirectory(workingDir)
        val outputDir = workingDir.resolve("output")
        outputDir.createDirectories()
        val params = pipelineParams {
            withRequestFile(wd.requestDirectory.file(SourceSetName("testFixtures")))
            withSettingsDir(wd.settingsDirectory.path)
        }
        val setup = PipelineSetup.byResources(
            params,
            plugins = listOf(object : ValidationPlugin() {}),
            outputRoot = outputDir,
            descriptorFilter = acceptingOnly(descriptor)
        ) {}
        val pipeline = setup.createPipeline()
        return tapConsole {
            pipeline()
        }
    }

    companion object {

        @JvmStatic
        @BeforeAll
        fun installConsoleTap() {
            ConsoleTap.install()
        }
    }
}
