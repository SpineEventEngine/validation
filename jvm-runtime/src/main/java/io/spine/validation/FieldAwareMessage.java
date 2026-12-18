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

import com.google.common.annotations.VisibleForTesting;
import com.google.protobuf.Descriptors;
import com.google.protobuf.Descriptors.FieldDescriptor;
import com.google.protobuf.Message;
import io.spine.annotation.Experimental;
import io.spine.annotation.GeneratedMixin;
import io.spine.annotation.Internal;

import java.util.Objects;

import static com.google.common.base.Preconditions.checkArgument;

/**
 * The mixin for {@link Message Message}s which are aware of their fields and are able to provide
 * their values with no reflection {@linkplain Message#getField(Descriptors.FieldDescriptor)
 * used by Protobuf}.
 *
 * <p>This mixin is an experimental part of the framework and may be changed or
 * removed in the future.
 */
@GeneratedMixin
@Experimental
@Internal
public interface FieldAwareMessage extends Message {

    /**
     * Reads the value of the field.
     *
     * <p>By default, falls back to the {@linkplain Message#getField(Descriptors.FieldDescriptor)
     * original Protobuf method}.
     *
     * @param field
     *         descriptor of the field
     * @return field value
     */
    default Object readValue(FieldDescriptor field) {
        return getField(field);
    }

    /**
     * A test-only method that checks that the implementation of
     * {@link #readValue(Descriptors.FieldDescriptor)} gives the same results as
     * the {@link Message#getField(Descriptors.FieldDescriptor)}.
     */
    @VisibleForTesting
    default boolean checkFieldsReachable() {
        var msgDescriptor = getDescriptorForType();
        var fields = msgDescriptor.getFields();

        for (var field : fields) {
            var value = getField(field);
            var actual = readValue(field);
            var equals = Objects.equals(actual, value);
            checkArgument(
                    equals,
                    "`readValue(field)` is implemented incorrectly for the `%s` field in `%s`.",
                    field, getClass());
        }
        return true;
    }
}
