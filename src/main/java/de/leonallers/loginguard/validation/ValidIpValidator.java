package de.leonallers.loginguard.validation;

import de.leonallers.loginguard.service.IpAddresses;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.net.Inet4Address;
import java.net.InetAddress;

/**
 * Implementation of {@link ValidIp}.
 */
public class ValidIpValidator implements ConstraintValidator<ValidIp, String> {

    @Override
    public boolean isValid(String ip, ConstraintValidatorContext constraintValidatorContext) {
        // null is handled by @NotNull/@NotBlank
        if (ip == null) {
            return true;
        }
        try {
            InetAddress address = IpAddresses.parse(ip);
            // reject non-canonical IPv4 notations like "1111" (= 0.0.4.87),
            // so misbehaving clients get a 400 instead of being silently "fixed".
            if (address instanceof Inet4Address) {
                return address.getHostAddress().equals(ip);
            }
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

}
