package de.leonallers.loginguard.service;

import de.leonallers.loginguard.config.CleanupProperties;
import de.leonallers.loginguard.config.DetectionProperties;
import de.leonallers.loginguard.persistence.LoginAttempt;
import de.leonallers.loginguard.persistence.LoginAttemptRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

/**
 * Records reported login attempts and detects brute-force behavior.
 * <p>
 * An IP is considered suspicious once its failed attempts within the configured window reach the threshold. Suspicious
 * IPs are recorded as an incident and blocked.
 */
@Service
public class LoginAttemptService {

    private final LoginAttemptRepository loginAttemptRepository;
    private final LoginIncidentService loginIncidentService;
    private final DetectionProperties detectionProperties;
    private final CleanupProperties cleanupProperties;
    private final IpBlockService ipBlockService;
    private final Clock clock;

    public LoginAttemptService(LoginAttemptRepository loginAttemptRepository, LoginIncidentService loginIncidentService,
            DetectionProperties detectionProperties, CleanupProperties cleanupProperties, IpBlockService ipBlockService,
            Clock clock) throws IllegalArgumentException {
        this.loginAttemptRepository = loginAttemptRepository;
        this.loginIncidentService = loginIncidentService;
        this.detectionProperties = detectionProperties;
        this.cleanupProperties = cleanupProperties;
        if (this.cleanupProperties.attemptRetention().compareTo(this.detectionProperties.window()) < 0) {
            throw new IllegalArgumentException("attempt retention must not be shorter than the detection window");
        }
        this.ipBlockService = ipBlockService;
        this.clock = clock;
    }

    /**
     * Records a login attempt and checks whether the IP is now suspicious.
     * <p>
     * The attempt time is set server-side; client clocks are not trusted. Only failed attempts count towards the
     * threshold, including the one recorded by this call. If the threshold is reached, an incident is recorded and the
     * IP is blocked.
     *
     * @param ip       the IP address; normalized before use
     * @param username the username used in the attempt
     * @param success  whether the login attempt succeeded
     *
     * @return {@code true} if the IP is suspicious and has been blocked
     *
     * @throws IllegalArgumentException if {@code ip} is not a valid IP literal
     */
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

    @Transactional
    public int deleteExpiredAttempts() {
        return loginAttemptRepository.deleteOlderThan(clock.instant().minus(cleanupProperties.attemptRetention()));
    }

}
