package de.leonallers.loginguard.api;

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
        Optional<LoginIncident> incidentOptional =
                loginIncidentRepository.findFirstByIpAndLastAttemptAfterOrderByLastAttemptDesc(ip,
                        currentTime.minus(detectionProperties.restTime()));
        LoginIncident incident;
        if (incidentOptional.isPresent()) {
            incident = incidentOptional.get();
            incident.recordFailedAttempt(currentTime);
        } else {
            incident = new LoginIncident(ip, failedAttempts, currentTime, currentTime);
        }
        loginIncidentRepository.save(incident);
    }

}
