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

import com.google.common.collect.ImmutableList;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.protobuf.Any;
import com.google.protobuf.Message;
import io.spine.type.KnownTypes;
import io.spine.type.TypeName;

import java.util.List;

import static com.google.common.base.Preconditions.checkNotNull;
import static io.spine.protobuf.AnyPacker.unpack;

/**
 * This class provides general validation routines.
 */
@SuppressWarnings("UseOfSystemOutOrSystemErr" /*
    We do not want the dependency of Validation Runtime on Spine Logging.
    So we use `System.err` for warnings and errors. */
)
public final class Validate {

    /** Prevents instantiation of this utility class. */
    private Validate() {
    }

    /**
     * Validates the given message according to its definition and returns it if so.
     *
     * @throws ValidationException
     *         if the passed message does not satisfy the constraints
     *         set for it in its Protobuf definition
     */
    @CanIgnoreReturnValue
    public static <M extends Message> M check(M message) throws ValidationException {
        checkNotNull(message);
        var violations = violationsOf(message);
        if (!violations.isEmpty()) {
            throw new ValidationException(violations);
        }
        return message;
    }

    /**
     * Validates the given message according to its definition and configured validators.
     *
     * <p>If the message is {@link Any}, it is unpacked before validation.
     * If the type of the packed message is unknown, the method prints a warning with the name
     * of the type, and validates the {@code Any} itself.
     *
     * @return violations of the validation rules or an empty list if the message is valid
     * @throws IllegalArgumentException
     *         if the message is {@link Any} with an empty or malformed type URL
     * @see ValidatableMessage
     * @see MessageValidator
     */
    @SuppressWarnings("ChainOfInstanceofChecks") // A necessity for covering more cases.
    public static List<ConstraintViolation> violationsOf(Message message) {
        checkNotNull(message);
        var msg = message;
        if (message instanceof Any packed) {
            var typeName = TypeName.ofEnclosed(packed);
            if (KnownTypes.instance().contains(typeName)) {
                msg = unpack(packed);
            } else {
                System.err.printf(
                    "Could not validate packed message of an unknown type `%s`.%n",
                    typeName);
            }
        }
        if (msg instanceof ValidatableMessage validatable) {
            var error = validatable.validate();
            return error.map(ValidationError::getConstraintViolationList)
                        .orElse(ImmutableList.of());
        } else {
            return ValidatorRegistry.validate(msg);
        }
    }
}
