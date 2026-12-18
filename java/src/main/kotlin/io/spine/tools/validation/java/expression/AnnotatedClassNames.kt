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

package io.spine.tools.validation.java.expression

import io.spine.tools.compiler.jvm.AnnotatedClassName
import io.spine.tools.compiler.jvm.ClassName
import org.jspecify.annotations.Nullable

/**
 * The [ClassName] of [org.jspecify.annotations.Nullable].
 */
public val NullableAnnotation: ClassName = ClassName(Nullable::class)

/**
 * The [TypeNameClass] annotated with [NullableAnnotation].
 */
public val NullableTypeNameClass: AnnotatedClassName =
    AnnotatedClassName(TypeNameClass, NullableAnnotation)
