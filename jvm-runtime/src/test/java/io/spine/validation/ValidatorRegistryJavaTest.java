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

package io.spine.validation;

import com.google.protobuf.Timestamp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;

@DisplayName("`ValidatorRegistry` Java-class API should")
class ValidatorRegistryJavaTest {

    @BeforeEach
    void setUp() {
        ValidatorRegistry.clear();
    }

    @Test
    @DisplayName("allow adding a validator using a Java class")
    void allowAdding() {
        var validator = new TimestampValidator();
        ValidatorRegistry.add(Timestamp.class, validator);

        var validators = ValidatorRegistry.get(Timestamp.class);
        assertThat(validators).containsExactly(validator);
    }

    @Test
    @DisplayName("allow removing a validator using a Java class")
    void allowRemoving() {
        TimestampValidator validator = new TimestampValidator();
        ValidatorRegistry.add(Timestamp.class, validator);
        ValidatorRegistry.remove(Timestamp.class);

        var validators = ValidatorRegistry.get(Timestamp.class);
        assertThat(validators).isEmpty();
    }

    @Test
    @DisplayName("allow querying validators using a Java class")
    void allowQuerying() {
        var validator = new TimestampValidator();
        ValidatorRegistry.add(Timestamp.class, validator);

        var validators = ValidatorRegistry.get(Timestamp.class);
        assertThat(validators).containsExactly(validator);
    }
}
