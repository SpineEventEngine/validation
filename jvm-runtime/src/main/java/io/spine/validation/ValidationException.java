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
import com.google.errorprone.annotations.InlineMe;
import io.spine.base.ErrorWithMessage;

import java.io.Serial;
import java.util.List;

/**
 * An exception that is thrown if a {@code Message} does not pass the validation.
 */
public class ValidationException
        extends RuntimeException implements ErrorWithMessage<ValidationError> {

    @Serial
    private static final long serialVersionUID = 0L;

    /**
     * List of the constraint violations that were found during the validation.
     */
    private final ImmutableList<ConstraintViolation> constraintViolations;

    /**
     * Creates a new instance with the given violations.
     */
    public ValidationException(Iterable<ConstraintViolation> violations) {
        super();
        this.constraintViolations = ImmutableList.copyOf(violations);
    }

    /**
     * Creates a new instance with the given violation.
     */
    public ValidationException(ConstraintViolation violation) {
        this(ImmutableList.of(violation));
    }

    @SuppressWarnings("unused" /* part of public API of the exception. */)
    public final List<ConstraintViolation> getConstraintViolations() {
        return constraintViolations;
    }

    /**
     * Provides the violation info as a {@link ValidationError}.
     *
     * @deprecated please use {@link #asMessage()}
     */
    @Deprecated
    @InlineMe(replacement = "this.asMessage()")
    public final ValidationError asValidationError() {
        return this.asMessage();
    }

    @Override
    public String getMessage() {
        return getClass().getSimpleName() + ": " + ViolationText.ofAll(constraintViolations);
    }

    /**
     * Provides the violation info as a {@link ValidationError}.
     */
    @Override
    public ValidationError asMessage() {
        return ValidationError.newBuilder()
                .addAllConstraintViolation(constraintViolations)
                .build();
    }
}
