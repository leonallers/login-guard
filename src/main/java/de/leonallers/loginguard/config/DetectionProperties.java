package de.leonallers.loginguard.config;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.time.DurationMax;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Configuration for brute-force detection, bound to {@code loginguard.detection.*}.
 *
 * @param window            time span in which failed attempts are counted
 * @param maxFailedAttempts failed attempts within the window that mark an IP as suspicious
 * @param restTime          inactivity after which a new incident is started
 * @param blockingTime      how long a suspicious IP is blocked
 */
@ConfigurationProperties(prefix = "loginguard.detection")
@Validated
public record DetectionProperties(@NotNull @DurationMin(seconds = 1) @DurationMax(hours = 24) Duration window,
                                  @NotNull @Positive int maxFailedAttempts,
                                  @NotNull @DurationMin(seconds = 1) @DurationMax(hours = 24) Duration restTime,
                                  @NotNull @DurationMin(minutes = 1) @DurationMax(minutes = 15) Duration blockingTime) {
}
