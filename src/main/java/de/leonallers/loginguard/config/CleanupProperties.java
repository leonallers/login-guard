package de.leonallers.loginguard.config;

import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.time.DurationMax;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@ConfigurationProperties(prefix = "loginguard.cleanup")
@Validated
public record CleanupProperties(@NotNull @DurationMin(days = 7) @DurationMax(days = 30) Duration attemptRetention,
                                @NotNull @DurationMin(days = 14) Duration incidentRetention) {
}
