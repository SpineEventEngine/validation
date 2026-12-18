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

import com.google.errorprone.annotations.Immutable;
import com.google.protobuf.Message;
import io.spine.base.FieldPath;
import io.spine.type.TypeName;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * A message with validation constraints.
 *
 * <p>Please see {@code spine/options.proto} for the definitions of validation options.
 */
@Immutable
public interface ValidatableMessage extends Message {

    /**
     * Validates this message according to the rules in the Protobuf definition.
     *
     * @return an error or {@link Optional#empty()} if no violations found
     */
    default Optional<ValidationError> validate() {
        var noParentPath = FieldPath.getDefaultInstance();
        return validate(noParentPath, null);
    }

    /**
     * Validates this message according to the rules in the Protobuf definition.
     *
     * <p>Use this overload when validating a message as part of another message's validation.
     * Any constraint violations reported by this method will include the path to the original
     * field and the name of the message that initiated in-depth validation.
     *
     * <p>Note: passing {@code parentPath} without {@code parentName}, or vice versa,
     * does not make sense. Both must either be provided or omitted together.
     *
     * @param parentPath
     *         The path to the parent field that initiated in-depth validation.
     *         Can be the default instance, which means no parent path.
     * @param parentName
     *         The name of the parent type that initiated in-depth validation
     *         Can be {@code null}, which means no parent name.
     *
     * @return an error or {@link Optional#empty()} if no violations found
     */
    Optional<ValidationError> validate(FieldPath parentPath, @Nullable TypeName parentName);
}
