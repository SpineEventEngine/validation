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

import com.google.protobuf.Message;
import io.spine.annotation.Internal;
import io.spine.base.Field;
import io.spine.option.OptionsProto;

import java.util.Collection;

import static com.google.common.base.Preconditions.checkNotNull;
import static io.spine.string.Diags.backtick;
import static io.spine.string.TemplateStrings.format;
import static java.lang.System.lineSeparator;
import static java.util.stream.Collectors.joining;

/**
 * Provides error diagnostic text for a violation of a validation constraint.
 */
public final class ViolationText {

    private final ConstraintViolation violation;

    private ViolationText(ConstraintViolation violation) {
        this.violation = violation;
    }

    /**
     * Creates a new instance of the text for the passed violation.
     */
    public static ViolationText of(ConstraintViolation violation) {
        checkNotNull(violation);
        return new ViolationText(violation);
    }

    /**
     * Creates text with diagnostics for the passed violations; each diagnostics message starts with
     * a new line.
     */
    public static String ofAll(Collection<ConstraintViolation> violations) {
        var result = violations.stream()
                .map(ViolationText::of)
                .map(ViolationText::toString)
                .collect(joining(lineSeparator()));
        return result;
    }

    @Override
    public String toString() {
        var typeName = violation.getTypeName();
        var path = violation.getFieldPath();
        var fieldPath = path.getFieldNameCount() == 0
                        ? ""
                        : Field.withPath(path).toString();
        var formattedMessage = format(violation.getMessage());
        var result = new StringBuilder();
        appendPrefix(result, typeName);
        appendPrefix(result, fieldPath);
        result.append(formattedMessage);
        return result.toString();
    }

    private static void appendPrefix(StringBuilder target, String prefix) {
        if (!prefix.isEmpty()) {
            target.append("At ")
                  .append(backtick(prefix))
                  .append(": ");
        }
    }

    /**
     * Returns a validation error message which may have formatting placeholders.
     *
     * <p>A custom message is returned if it is present in the option.
     * Otherwise, a default message associated with the option is returned.
     *
     * @param option
     *         a validation option used to get the default message
     * @param customMsg
     *         a user-defined error message
     */
    @Internal
    public static String errorMessage(Message option, String customMsg) {
        var defaultMsg = option.getDescriptorForType()
                               .getOptions()
                               .getExtension(OptionsProto.defaultMessage);
        var msg = customMsg.isEmpty() ? defaultMsg : customMsg;
        return msg;
    }
}
