package de.leonallers.loginguard.service;

import de.leonallers.loginguard.config.DetectionProperties;
import de.leonallers.loginguard.persistence.LoginIncident;
import de.leonallers.loginguard.persistence.LoginIncidentRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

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
