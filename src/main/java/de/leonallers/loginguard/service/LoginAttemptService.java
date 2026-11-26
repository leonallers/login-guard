package de.leonallers.loginguard.service;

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
    private final DetectionProperties detectionProperties;
    private final Clock clock;

    public LoginAttemptService(LoginAttemptRepository loginAttemptRepository, DetectionProperties detectionProperties,
            Clock clock) {
        this.loginAttemptRepository = loginAttemptRepository;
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
        return attempts >= detectionProperties.maxFailedAttempts();
    }

}
