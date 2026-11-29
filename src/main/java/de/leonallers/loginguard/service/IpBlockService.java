package de.leonallers.loginguard.service;

import de.leonallers.loginguard.config.DetectionProperties;
import de.leonallers.loginguard.persistence.IpBlock;
import de.leonallers.loginguard.persistence.IpBlockRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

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

    public boolean isIpBlocked(String ip) {
        return ipBlockRepository.existsByIpAndBlockedUntilAfter(IpAddresses.normalize(ip), clock.instant());
    }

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

}
