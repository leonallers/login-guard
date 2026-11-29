package de.leonallers.loginguard.service;

import de.leonallers.loginguard.config.DetectionProperties;
import de.leonallers.loginguard.persistence.LoginAttempt;
import de.leonallers.loginguard.persistence.LoginAttemptRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;

@Service
public class LoginAttemptService {

    private final LoginAttemptRepository loginAttemptRepository;
    private final LoginIncidentService loginIncidentService;
    private final DetectionProperties detectionProperties;
    private final IpBlockService ipBlockService;
    private final Clock clock;

    public LoginAttemptService(LoginAttemptRepository loginAttemptRepository, LoginIncidentService loginIncidentService,
            DetectionProperties detectionProperties, IpBlockService ipBlockService, Clock clock) {
        this.loginAttemptRepository = loginAttemptRepository;
        this.loginIncidentService = loginIncidentService;
        this.detectionProperties = detectionProperties;
        this.ipBlockService = ipBlockService;
        this.clock = clock;
    }

    public boolean registerAttempt(String ip, String username, boolean success) {
        String ipAddress = IpAddresses.normalize(ip);
        Instant currentTime = Instant.now(clock);
        LoginAttempt attempt = new LoginAttempt(ipAddress, username, success, currentTime);
        loginAttemptRepository.save(attempt);
        long attempts = loginAttemptRepository.countByIpAndSuccessFalseAndAttemptTimeAfter(ipAddress,
                currentTime.minusSeconds(detectionProperties.window().toSeconds()));
        boolean suspicious = attempts >= detectionProperties.maxFailedAttempts();
        if (suspicious) {
            loginIncidentService.recordSuspiciousAttempt(ipAddress, Math.toIntExact(attempts));
            ipBlockService.blockIp(ipAddress);
        }
        return suspicious;
    }

}
