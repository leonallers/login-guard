package de.leonallers.loginguard.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Provides the {@link Clock} used for all time-based decisions.
 * <p>
 * Services get the clock injected instead of calling {@code Instant.now()} directly, so tests can use a fixed clock.
 * Times are always in UTC.
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

}