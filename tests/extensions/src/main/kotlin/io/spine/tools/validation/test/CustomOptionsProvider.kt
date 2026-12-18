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

package io.spine.tools.validation.test

import com.google.auto.service.AutoService
import com.google.protobuf.ExtensionRegistry
import io.spine.option.OptionsProvider
import io.spine.tools.validation.test.money.MoneyOptionsProto

/**
 * Registers custom options declared in this module.
 */
@AutoService(OptionsProvider::class)
public open class CustomOptionsProvider : OptionsProvider {

    override fun registerIn(registry: ExtensionRegistry) {
        FancyOptionsProto.registerAllExtensions(registry)
        MoneyOptionsProto.registerAllExtensions(registry)
    }
}
