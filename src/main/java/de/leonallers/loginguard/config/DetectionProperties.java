package de.leonallers.loginguard.config;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.time.DurationMax;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@ConfigurationProperties(prefix = "loginguard.detection")
@Validated
public record DetectionProperties(@NotNull @DurationMin(seconds = 1) @DurationMax(hours = 24) Duration window,
                                  @NotNull @Positive int maxFailedAttempts,
                                  @NotNull @DurationMin(seconds = 1) @DurationMax(hours = 24) Duration restTime,
                                  @NotNull @DurationMin(minutes = 1) @DurationMax(minutes = 15) Duration blockingTime) {
}
