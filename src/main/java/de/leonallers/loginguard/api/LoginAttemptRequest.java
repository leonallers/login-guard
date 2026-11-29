package de.leonallers.loginguard.api;

import de.leonallers.loginguard.validation.ValidIp;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * A login attempt as reported by a client application.
 *
 * @param ip       the client's IP address (IPv4 or IPv6)
 * @param username the username used in the attempt
 * @param success  whether the login succeeded
 */
public record LoginAttemptRequest(@NotBlank @ValidIp String ip, @NotBlank @Size(min = 1, max = 25) String username,
                                  @NotNull Boolean success) {
}
