package de.leonallers.loginguard.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LoginAttemptRequest(@NotBlank String ip, @NotBlank @Size(min = 1, max = 25) String username,
                                  @NotNull Boolean success) {
}
