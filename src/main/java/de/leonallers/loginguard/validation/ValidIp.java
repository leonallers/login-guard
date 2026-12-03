package de.leonallers.loginguard.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validates that a string is a valid IPv4 or IPv6 address.
 * <p>
 * IPv4 addresses must use the canonical dotted notation (e.g. {@code 192.168.1.1}); other notations such as
 * {@code 1111} are rejected. IPv6 addresses may use any valid notation, including the short form. {@code null} is
 * considered valid, combine with {@code @NotBlank} to require a value.
 */
@Target({ ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidIpValidator.class)
public @interface ValidIp {

    String message() default "must be a valid IPv4 or IPv6 address";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
