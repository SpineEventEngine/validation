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

import com.google.protobuf.Message
import io.spine.testing.compiler.AbstractCompilationErrorTest
import io.spine.tools.compiler.ast.Field
import io.spine.tools.compiler.plugin.Plugin
import io.spine.tools.compiler.protobuf.descriptor
import io.spine.tools.compiler.protobuf.field
import kotlin.reflect.KClass

/**
 * An abstract base for compilation error tests of [ValidationPlugin].
 */
internal abstract class CompilationErrorTest : AbstractCompilationErrorTest() {

    override fun plugins(): List<Plugin> = listOf(
        object : ValidationPlugin() {}
    )
}

/**
 * Asserts that the given [message] does not compile.
 *
 * @param message The class of the message to compile.
 * @param fieldName The name of the field to use for assertions.
 * @param errorMessageAssertions Assertions to run upon the returned error message.
 */
internal fun CompilationErrorTest.assertCompilationFails(
    message: KClass<out Message>,
    fieldName: String = "value",
    errorMessageAssertions: String.(Field) -> Unit
) {
    val descriptor = message.descriptor
    val error = assertCompilationFails(descriptor)
    val field = descriptor.field(fieldName)
    error.message!!.errorMessageAssertions(field)
}
