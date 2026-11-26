package de.leonallers.loginguard.service;

import de.leonallers.loginguard.api.LoginIncidentService;
import de.leonallers.loginguard.config.DetectionProperties;
import de.leonallers.loginguard.persistence.LoginAttempt;
import de.leonallers.loginguard.persistence.LoginAttemptRepository;
import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.time.Clock;
import java.time.Instant;

@Service
public class LoginAttemptService {

    private final LoginAttemptRepository loginAttemptRepository;
    private final LoginIncidentService loginIncidentService;
    private final DetectionProperties detectionProperties;
    private final Clock clock;

    public LoginAttemptService(LoginAttemptRepository loginAttemptRepository, LoginIncidentService loginIncidentService,
            DetectionProperties detectionProperties, Clock clock) {
        this.loginAttemptRepository = loginAttemptRepository;
        this.loginIncidentService = loginIncidentService;
        this.detectionProperties = detectionProperties;
        this.clock = clock;
    }

    public boolean registerAttempt(String ip, String username, boolean success) {
        String ipAddress = InetAddress.ofLiteral(ip).getHostAddress();
        Instant currentTime = Instant.now(clock);
        LoginAttempt attempt = new LoginAttempt(ipAddress, username, success, currentTime);
        loginAttemptRepository.save(attempt);
        long attempts = loginAttemptRepository.countByIpAndSuccessFalseAndAttemptTimeAfter(ipAddress,
                currentTime.minusSeconds(detectionProperties.window().toSeconds()));
        boolean suspicious = attempts >= detectionProperties.maxFailedAttempts();
        if (suspicious) {
            loginIncidentService.recordSuspiciousAttempt(ipAddress, Math.toIntExact(attempts));
        }
        return suspicious;
    }

}
