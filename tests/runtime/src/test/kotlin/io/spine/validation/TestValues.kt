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

package io.spine.validation

import com.google.protobuf.ByteString
import com.google.protobuf.StringValue
import io.spine.testing.TestValues.randomString

/**
 * Creates a new [StringValue] instance with random content.
 */
fun newStringValue(): StringValue = StringValue.of(randomString())

/**
 * Creates a new [StringValue] instance with random content.
 */
fun newByteString(): ByteString = ByteString.copyFromUtf8(randomString())
