package de.leonallers.loginguard.service;

import de.leonallers.loginguard.config.DetectionProperties;
import de.leonallers.loginguard.persistence.IpBlock;
import de.leonallers.loginguard.persistence.IpBlockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

/**
 * Manages temporary IP blocks.
 * <p>
 * Suspicious IPs are blocked for a configurable duration. Further suspicious attempts during an active block extend it
 * instead of creating a new one.
 */
@Service
public class IpBlockService {

    private final IpBlockRepository ipBlockRepository;
    private final DetectionProperties detectionProperties;
    private final Clock clock;

    public IpBlockService(IpBlockRepository ipBlockRepository, DetectionProperties detectionProperties, Clock clock) {
        this.ipBlockRepository = ipBlockRepository;
        this.detectionProperties = detectionProperties;
        this.clock = clock;
    }

    /**
     * Returns whether the given IP is currently blocked.
     * <p>
     * An IP counts as blocked as long as it has a block that has not expired yet. Used by the pre-login check.
     *
     * @param ip the IP address; normalized before use
     *
     * @return {@code true} if the IP is blocked, otherwise {@code false}
     *
     * @throws IllegalArgumentException if {@code ip} is not a valid IP literal
     */
    public boolean isIpBlocked(String ip) {
        return ipBlockRepository.existsByIpAndBlockedUntilAfter(IpAddresses.normalize(ip), clock.instant());
    }

    /**
     * Blocks the given IP for the configured blocking time.
     * <p>
     * If the IP already has an active block, that block is extended so that it ends one blocking time from now.
     * Otherwise, a new block is created.
     *
     * @param ip the IP address; normalized before use
     *
     * @throws IllegalArgumentException if {@code ip} is not a valid IP literal
     */
    public void blockIp(String ip) {
        Instant now = clock.instant();
        String ipAddress = IpAddresses.normalize(ip);
        Instant newBlockedUntil = now.plus(detectionProperties.blockingTime());
        Optional<IpBlock> blockOptional =
                ipBlockRepository.findFirstByIpAndBlockedUntilAfterOrderByBlockedUntilDesc(ipAddress, now);
        IpBlock block;
        if (blockOptional.isPresent()) {
            block = blockOptional.get();
            block.extendUntil(newBlockedUntil);
        } else {
            block = new IpBlock(ipAddress, now, newBlockedUntil);
        }
        ipBlockRepository.save(block);
    }

    @Transactional
    public int deleteExpiredBlocks() {
        return ipBlockRepository.deleteExpiredBefore(clock.instant());
    }

}
