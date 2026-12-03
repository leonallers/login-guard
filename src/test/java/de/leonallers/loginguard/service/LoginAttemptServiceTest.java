package de.leonallers.loginguard.service;

import de.leonallers.loginguard.config.CleanupProperties;
import de.leonallers.loginguard.config.DetectionProperties;
import de.leonallers.loginguard.persistence.LoginAttempt;
import de.leonallers.loginguard.persistence.LoginAttemptRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginAttemptServiceTest {

    private final Instant now = Instant.parse("2026-01-01T12:00:00Z");
    @Mock
    private LoginAttemptRepository loginAttemptRepository;
    @Mock
    private LoginIncidentService loginIncidentService;
    @Mock
    private IpBlockService ipBlockService;
    private LoginAttemptService service;
    private DetectionProperties detectionProperties;
    private CleanupProperties cleanupProperties;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(now, ZoneOffset.UTC);
        detectionProperties =
                new DetectionProperties(Duration.ofSeconds(60), 10, Duration.ofHours(24), Duration.ofMinutes(15));
        cleanupProperties = new CleanupProperties(Duration.ofDays(7), Duration.ofDays(90));
        service = new LoginAttemptService(loginAttemptRepository, loginIncidentService, detectionProperties,
                cleanupProperties, ipBlockService, clock);
    }

    @Test
    @DisplayName("IP below threshold won't be blocked")
    void belowThreshold_returnsFalse() {
        String ip = "192.168.1.10";
        // Arrange
        when(loginAttemptRepository.countByIpAndSuccessFalseAndAttemptTimeAfter(ip,
                now.minus(detectionProperties.window()))).thenReturn(9L);
        // Act
        boolean blocked = service.registerAttempt(ip, "leon", false);
        // Assert
        assertThat(blocked).isFalse();
    }

    @Test
    @DisplayName("IP at threshold should be blocked")
    void atThreshold_returnsTrue() {
        String ip = "1.1.1.1";
        when(loginAttemptRepository.countByIpAndSuccessFalseAndAttemptTimeAfter(ip,
                now.minus(detectionProperties.window()))).thenReturn(10L);

        boolean blocked = service.registerAttempt(ip, "leon", false);

        assertThat(blocked).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = { "1.1.", "192.168.10.1.1", "", "ABC" })
    @DisplayName("Throws XYZ exception for invalid ip")
    void invalidIp_throwsException(String ip) {
        assertThatThrownBy(() -> service.registerAttempt(ip, "leon", false)).isInstanceOf(
                IllegalArgumentException.class);
        verifyNoInteractions(loginAttemptRepository);
    }

    @Test
    @DisplayName("Normalize shorted IPv6 address")
    void ipv6ShortForm_isNormalizedBeforeCounting() {
        String shortForm = "2001:db8::1";
        String normalized = "2001:db8:0:0:0:0:0:1";

        service.registerAttempt(shortForm, "leon", false);

        verify(loginAttemptRepository).countByIpAndSuccessFalseAndAttemptTimeAfter(normalized,
                now.minus(detectionProperties.window()));
    }

    @Test
    @DisplayName("Saved entity contains the correct values")
    void registerAttempt_savesCorrectEntity() {
        ArgumentCaptor<LoginAttempt> captor = ArgumentCaptor.forClass(LoginAttempt.class);
        String ip = "192.168.1.10";
        String username = "leon";

        service.registerAttempt(ip, username, false);

        verify(loginAttemptRepository).save(captor.capture());
        LoginAttempt saved = captor.getValue();

        assertThat(saved.getIp()).isEqualTo(ip);
        assertThat(saved.getUsername()).isEqualTo(username);
        assertThat(saved.isSuccess()).isFalse();
        assertThat(saved.getAttemptTime()).isEqualTo(now);
    }

    @Test
    @DisplayName("Deletes attempts older than the retention period")
    void deleteExpiredAttempts_usesRetentionCutoff() {
        Instant cutoff = now.minus(cleanupProperties.attemptRetention());
        when(loginAttemptRepository.deleteOlderThan(cutoff)).thenReturn(5);

        int deleted = service.deleteExpiredAttempts();

        assertThat(deleted).isEqualTo(5);
    }

    // --- testing usage of [LoginIncidentService] ---

    @Test
    @DisplayName("Records incident when threshold is reached")
    void atThreshold_recordsSuspiciousAttempt() {
        String ip = "192.168.10.1";

        when(loginAttemptRepository.countByIpAndSuccessFalseAndAttemptTimeAfter(ip,
                now.minus(detectionProperties.window()))).thenReturn(10L);

        service.registerAttempt(ip, "leon", false);

        verify(loginIncidentService).recordSuspiciousAttempt(ip, 10);
    }

    @Test
    @DisplayName("Does not record incident below threshold")
    void belowThreshold_doesNotRecordIncident() {
        String ip = "192.168.1.10";

        when(loginAttemptRepository.countByIpAndSuccessFalseAndAttemptTimeAfter(ip,
                now.minus(detectionProperties.window()))).thenReturn(2L);

        service.registerAttempt(ip, "leon", false);

        verifyNoInteractions(loginIncidentService);
    }

    // --- testing usage of [IpBlockService] ---

    @Test
    @DisplayName("Blocks ip address when threshold is reached")
    void atThreshold_blockIpAddress() {
        String ip = "192.168.10.1";
        when(loginAttemptRepository.countByIpAndSuccessFalseAndAttemptTimeAfter(ip,
                now.minus(detectionProperties.window()))).thenReturn(10L);

        service.registerAttempt(ip, "leon", false);

        verify(ipBlockService).blockIp(ip);
    }

    @Test
    @DisplayName("Does not block ip address below threshold")
    void belowThreshold_doesNotBlockIpAddress() {
        String ip = "192.168.10.1";
        when(loginAttemptRepository.countByIpAndSuccessFalseAndAttemptTimeAfter(ip,
                now.minus(detectionProperties.window()))).thenReturn(9L);

        service.registerAttempt(ip, "leon", false);

        verifyNoInteractions(ipBlockService);
    }

    // --- testing construction of [CleanupProperties] ---

    @Test
    @DisplayName("Throws IllegalArgumentException to attempt retention before duration window")
    void attemptRetentionEndsBeforeDurationWindow_throwsIllegalArgumentException() {
        Clock clock = Clock.fixed(now, ZoneOffset.UTC);
        DetectionProperties detectionProperties1 =
                new DetectionProperties(Duration.ofSeconds(60), 10, Duration.ofHours(24), Duration.ofMinutes(15));
        CleanupProperties cleanupProperties1 = new CleanupProperties(Duration.ofSeconds(7), Duration.ofDays(90));
        assertThatThrownBy(
                () -> new LoginAttemptService(loginAttemptRepository, loginIncidentService, detectionProperties1,
                        cleanupProperties1, ipBlockService, clock)).isInstanceOf(IllegalArgumentException.class);
    }

}
