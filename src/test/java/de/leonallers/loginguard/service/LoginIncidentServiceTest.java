package de.leonallers.loginguard.service;

import de.leonallers.loginguard.config.CleanupProperties;
import de.leonallers.loginguard.config.DetectionProperties;
import de.leonallers.loginguard.persistence.LoginIncident;
import de.leonallers.loginguard.persistence.LoginIncidentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LoginIncidentServiceTest {

    private final Instant now = Instant.parse("2026-01-01T12:00:00Z");
    @Mock
    private LoginIncidentRepository loginIncidentRepository;
    private LoginIncidentService service;
    private DetectionProperties detectionProperties;
    private CleanupProperties cleanupProperties;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(now, ZoneOffset.UTC);
        detectionProperties =
                new DetectionProperties(Duration.ofSeconds(60), 10, Duration.ofHours(24), Duration.ofMinutes(15));
        cleanupProperties = new CleanupProperties(Duration.ofDays(7), Duration.ofDays(90));
        service = new LoginIncidentService(loginIncidentRepository, detectionProperties, cleanupProperties, clock);
    }

    @Test
    @DisplayName("Creates new incident when no active incident exists")
    void noActiveIncident_createsNewIncident() {
        ArgumentCaptor<LoginIncident> captor = ArgumentCaptor.forClass(LoginIncident.class);

        String ip = "192.168.1.10";
        int failedAttempts = 10;
        service.recordSuspiciousAttempt(ip, failedAttempts);

        verify(loginIncidentRepository).save(captor.capture());
        LoginIncident saved = captor.getValue();

        assertThat(saved.getIp()).isEqualTo(ip);
        assertThat(saved.getFailedAttempts()).isEqualTo(failedAttempts);
        assertThat(saved.getFirstAttempt()).isEqualTo(now);
        assertThat(saved.getLastAttempt()).isEqualTo(now);
    }

    @Test
    @DisplayName("Updates existing incident within rest period")
    void activeIncident_isUpdated() {
        ArgumentCaptor<LoginIncident> captor = ArgumentCaptor.forClass(LoginIncident.class);
        String ip = "192.168.1.10";
        int failedAttempts = 10;
        LoginIncident existing =
                new LoginIncident(ip, failedAttempts, now.minus(Duration.ofHours(1)), now.minus(Duration.ofHours(1)));
        when(loginIncidentRepository.findFirstByIpAndLastAttemptAfterOrderByLastAttemptDesc(ip,
                now.minus(detectionProperties.restTime()))).thenReturn(Optional.of(existing));

        service.recordSuspiciousAttempt(ip, failedAttempts);
        verify(loginIncidentRepository).save(captor.capture());
        LoginIncident saved = captor.getValue();

        assertThat(saved).isSameAs(existing);
        assertThat(saved.getFailedAttempts()).isEqualTo(failedAttempts + 1);
        assertThat(saved.getFirstAttempt()).isEqualTo(now.minus(Duration.ofHours(1)));
        assertThat(saved.getLastAttempt()).isEqualTo(now);
    }

    @Test
    @DisplayName("Deletes incident older than the retention period")
    void deleteExpiredAttempts_usesRetentionCutoff() {
        Instant cutoff = now.minus(cleanupProperties.incidentRetention());
        when(loginIncidentRepository.deleteOlderThan(cutoff)).thenReturn(5);

        int deleted = service.deleteExpiredIncidents();

        assertThat(deleted).isEqualTo(5);
    }

    // --- testing construction of [CleanupProperties] ---

    @Test
    @DisplayName("Rejects incident retention shorter than rest time")
    void incidentRetentionShorterThanRestTime_throwsIllegalArgumentException() {
        Clock clock = Clock.fixed(now, ZoneOffset.UTC);
        DetectionProperties detectionProperties1 =
                new DetectionProperties(Duration.ofSeconds(60), 10, Duration.ofHours(24), Duration.ofMinutes(15));
        CleanupProperties cleanupProperties1 = new CleanupProperties(Duration.ofDays(7), Duration.ofHours(10));
        assertThatThrownBy(
                () -> new LoginIncidentService(loginIncidentRepository, detectionProperties1, cleanupProperties1,
                        clock)).isInstanceOf(IllegalArgumentException.class);
    }

}
