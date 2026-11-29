package de.leonallers.loginguard.api;

import de.leonallers.loginguard.validation.ValidIp;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LoginAttemptRequest(@NotBlank @ValidIp String ip, @NotBlank @Size(min = 1, max = 25) String username,
                                  @NotNull Boolean success) {
}
