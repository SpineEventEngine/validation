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
import io.kotest.matchers.string.shouldNotContain
import io.spine.logging.testing.ConsoleTap
import io.spine.logging.testing.tapConsole
import io.spine.testing.compiler.PipelineSetup
import io.spine.testing.compiler.acceptingOnly
import io.spine.testing.compiler.pipelineParams
import io.spine.testing.compiler.withRequestFile
import io.spine.testing.compiler.withSettingsDir
import io.spine.tools.code.SourceSetName
import io.spine.tools.compiler.ast.qualifiedName
import io.spine.tools.compiler.params.WorkingDirectory
import io.spine.tools.compiler.protobuf.field
import io.spine.tools.validation.given.EntityWithInt32Id
import java.nio.file.Path
import kotlin.io.path.createDirectories
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

@DisplayName("Assumed `(required)` entity IDs should")
internal class AssumedRequiredIdSpec {

    @TempDir
    lateinit var workingDir: Path

    @Test
    fun `not emit a warning for an int32 field`() {
        val descriptor = EntityWithInt32Id.getDescriptor()
        val output = compile(descriptor)
        val field = descriptor.field("id")

        output shouldNotContain field.qualifiedName
        output shouldNotContain "should not be declared as `(required)`"
        output shouldNotContain "assumed to be required"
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
