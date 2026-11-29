package de.leonallers.loginguard.service;

import de.leonallers.loginguard.config.DetectionProperties;
import de.leonallers.loginguard.persistence.LoginIncident;
import de.leonallers.loginguard.persistence.LoginIncidentRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Tracks login incidents, i.e. ongoing attacks from a single IP.
 * <p>
 * An incident is updated as long as suspicious attempts keep coming in. After a configurable rest period without
 * suspicious activity, the next suspicious attempt starts a new incident.
 */
@Service
public class LoginIncidentService {

    private final LoginIncidentRepository loginIncidentRepository;
    private final DetectionProperties detectionProperties;
    private final Clock clock;

    public LoginIncidentService(LoginIncidentRepository loginIncidentRepository,
            DetectionProperties detectionProperties, Clock clock) {
        this.loginIncidentRepository = loginIncidentRepository;
        this.detectionProperties = detectionProperties;
        this.clock = clock;
    }

    public List<LoginIncident> getAllIncidents() {
        return loginIncidentRepository.findAll();
    }

    /**
     * Records a suspicious attempt for the given IP.
     * <p>
     * If the IP has an incident whose last attempt lies within the rest period, that incident is updated. Otherwise, a
     * new incident is created, starting with the number of failed attempts already counted.
     *
     * @param ip             the IP address; normalized before use
     * @param failedAttempts failed attempts counted within the detection window
     *
     * @throws IllegalArgumentException if {@code ip} is not a valid IP literal
     */
    public void recordSuspiciousAttempt(String ip, int failedAttempts) {
        Instant currentTime = Instant.now(clock);
        String ipAddress = IpAddresses.normalize(ip);
        Optional<LoginIncident> incidentOptional =
                loginIncidentRepository.findFirstByIpAndLastAttemptAfterOrderByLastAttemptDesc(ipAddress,
                        currentTime.minus(detectionProperties.restTime()));
        LoginIncident incident;
        if (incidentOptional.isPresent()) {
            incident = incidentOptional.get();
            incident.recordFailedAttempt(currentTime);
        } else {
            incident = new LoginIncident(ipAddress, failedAttempts, currentTime, currentTime);
        }
        loginIncidentRepository.save(incident);
    }

}
