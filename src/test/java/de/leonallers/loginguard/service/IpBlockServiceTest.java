package de.leonallers.loginguard.service;

import de.leonallers.loginguard.config.DetectionProperties;
import de.leonallers.loginguard.persistence.IpBlock;
import de.leonallers.loginguard.persistence.IpBlockRepository;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class IpBlockServiceTest {

    private final Instant now = Instant.parse("2026-01-01T12:00:00Z");
    @Mock
    private IpBlockRepository ipBlockRepository;
    private IpBlockService service;
    private DetectionProperties properties;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(now, ZoneOffset.UTC);
        properties = new DetectionProperties(Duration.ofSeconds(60), 10, Duration.ofHours(24), Duration.ofMinutes(15));
        service = new IpBlockService(ipBlockRepository, properties, clock);
    }

    @Test
    @DisplayName("Creates new ip block")
    void noActiveBlock_createsNewBlock() {
        ArgumentCaptor<IpBlock> captor = ArgumentCaptor.forClass(IpBlock.class);

        String ip = "192.168.1.1";
        service.blockIp(ip);

        verify(ipBlockRepository).save(captor.capture());
        IpBlock saved = captor.getValue();

        assertThat(saved.getIp()).isEqualTo(ip);
        assertThat(saved.getBlockedSince()).isEqualTo(now);
        assertThat(saved.getBlockedUntil()).isEqualTo(now.plus(properties.blockingTime()));
    }

    @Test
    @DisplayName("Extends blocked until time from blocked ip")
    void activeBlock_isExtended() {
        ArgumentCaptor<IpBlock> captor = ArgumentCaptor.forClass(IpBlock.class);
        String ip = "192.178.10.1";
        Instant blockedSince = now.minus(Duration.ofMinutes(10));
        IpBlock existing = new IpBlock(ip, blockedSince, now.plus(Duration.ofMinutes(5)));

        when(ipBlockRepository.findFirstByIpAndBlockedUntilAfterOrderByBlockedUntilDesc(ip, now)).thenReturn(
                Optional.of(existing));

        service.blockIp(ip);
        verify(ipBlockRepository).save(captor.capture());
        IpBlock saved = captor.getValue();

        assertThat(saved.getBlockedSince()).isEqualTo(blockedSince);
        assertThat(saved.getBlockedUntil()).isEqualTo(now.plus(properties.blockingTime()));
        assertThat(saved).isSameAs(existing);
    }

    @Test
    @DisplayName("Returns true for blocked ip address")
    void activeBlock_isBlockedReturnsTrue() {
        String ip = "172.168.1.1";

        when(ipBlockRepository.existsByIpAndBlockedUntilAfter(ip, now)).thenReturn(true);

        assertThat(service.isIpBlocked(ip)).isTrue();
    }

    @Test
    @DisplayName("Returns false for not blocked ip address")
    void noActiveBlock_isBlockedReturnsFalse() {
        String ip = "172.168.1.1";

        boolean blocked = service.isIpBlocked(ip);

        assertThat(blocked).isFalse();
    }

    @Test
    @DisplayName("Normalizes ipv6 short format before the lookup")
    void ipv6ShortForm_isNormalizedBeforeLookup() {
        String ipShort = "2001:db8::1";
        String ipNormalized = "2001:db8:0:0:0:0:0:1";

        service.isIpBlocked(ipShort);

        verify(ipBlockRepository).existsByIpAndBlockedUntilAfter(ipNormalized, now);
    }


    @Test
    @DisplayName("Deletes block older than the retention period")
    void deleteExpiredAttempts_usesRetentionCutoff() {
        when(ipBlockRepository.deleteExpiredBefore(now)).thenReturn(3);

        int deleted = service.deleteExpiredBlocks();

        assertThat(deleted).isEqualTo(3);
    }

}
