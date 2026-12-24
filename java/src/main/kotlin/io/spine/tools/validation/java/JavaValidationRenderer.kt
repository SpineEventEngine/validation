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

import com.google.protobuf.Message
import com.intellij.psi.PsiJavaFile
import io.spine.tools.code.Java
import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.jvm.file.hasJavaRoot
import io.spine.tools.compiler.jvm.javaClassName
import io.spine.tools.compiler.jvm.render.JavaRenderer
import io.spine.tools.compiler.jvm.render.findClass
import io.spine.tools.compiler.jvm.render.findMessageTypes
import io.spine.tools.compiler.render.SourceFile
import io.spine.tools.compiler.render.SourceFileSet
import io.spine.tools.compiler.settings.loadSettings
import io.spine.tools.validation.java.generate.MessageValidationCode
import io.spine.tools.validation.java.generate.OptionGenerator
import io.spine.tools.validation.java.generate.ValidationCodeInjector
import io.spine.tools.validation.java.generate.option.ChoiceGenerator
import io.spine.tools.validation.java.generate.option.DistinctGenerator
import io.spine.tools.validation.java.generate.option.GoesGenerator
import io.spine.tools.validation.java.generate.option.PatternGenerator
import io.spine.tools.validation.java.generate.option.RequireOptionGenerator
import io.spine.tools.validation.java.generate.option.RequiredGenerator
import io.spine.tools.validation.java.generate.option.ValidateGenerator
import io.spine.tools.validation.java.generate.option.bound.MaxGenerator
import io.spine.tools.validation.java.generate.option.bound.MinGenerator
import io.spine.tools.validation.java.generate.option.bound.RangeGenerator
import io.spine.tools.validation.java.generate.option.bound.UnsignedIntegerWarnings
import io.spine.tools.validation.settings.JavaValidationRendererSettings

/**
 * The main Java renderer of the validation library.
 *
 * This renderer is applied to every compilation [Message],
 * even if the message does not have any declared constraints.
 */
internal class JavaValidationRenderer(
    customGenerators: List<OptionGenerator>
) : JavaRenderer() {

    private val codeInjector = ValidationCodeInjector()
    private val querying = this@JavaValidationRenderer
    private val optionGenerators by lazy {
        (builtInGenerators() + customGenerators)
            .onEach { it.inject(querying, typeSystem) }
    }

    override fun render(sources: SourceFileSet) {
        // We receive `grpc` and `kotlin` output sources roots here as well.
        // As for now, we modify only `java` sources.
        if (!sources.hasJavaRoot) {
            return
        }

        // Reset deduplication state so daemon-resident entries from a prior build
        // do not silently suppress warnings emitted by the current render pass.
        UnsignedIntegerWarnings.clear()
        UnsignedIntegerWarnings.setEnabled(unsignedFieldsWarningEnabled())

        findMessageTypes()
            .forEach { message ->
                val code = generateCode(message)
                val file = sources.javaFileOf(message)
                file.render(code)
            }
    }

    /**
     * Returns whether the "unsigned integer types are not supported in Java"
     * warning should be emitted in the current compilation.
     *
     * The Validation Gradle plugin writes a [JavaValidationRendererSettings]
     * settings file with the user-configured suppression flag. If the file is
     * missing (e.g., the renderer is invoked outside the Gradle plugin), the
     * default — warning on — is preserved.
     */
    private fun unsignedFieldsWarningEnabled(): Boolean =
        if (settingsAvailable()) {
            !loadSettings<JavaValidationRendererSettings>().suppressWarnings.unsignedFields
        } else {
            true
        }

    /**
     * Returns code generators for the built-in options.
     *
     * When [validation #199](https://github.com/SpineEventEngine/validation-compiler/issues/199)
     * is addressed, all generators must be created outside of [JavaValidationRenderer],
     * and just passed to the renderer.
     *
     * @see io.spine.tools.validation.java.generate.OptionGeneratorWithConverter
     */
    private fun builtInGenerators(): List<OptionGenerator> = listOf(
        RequiredGenerator(),
        PatternGenerator(),
        GoesGenerator(),
        DistinctGenerator(),
        ValidateGenerator(),
        RangeGenerator(),
        MaxGenerator(),
        MinGenerator(),
        ChoiceGenerator(),
        RequireOptionGenerator(),
    )

    private fun generateCode(message: MessageType): MessageValidationCode {
        val fieldOptions = optionGenerators.flatMap { it.codeFor(message.name) }
        val messageCode = MessageValidationCode(
            message = message.javaClassName(typeSystem),
            constraints = fieldOptions.map { it.constraint },
            fields = fieldOptions.flatMap { it.fields },
            methods = fieldOptions.flatMap { it.methods }
        )
        return messageCode
    }

    private fun SourceFile<Java>.render(code: MessageValidationCode) {
        val psiFile = psi() as PsiJavaFile
        val messageClass = psiFile.findClass(code.message)
        codeInjector.inject(code, messageClass)
        overwrite(psiFile.text)
    }
}
