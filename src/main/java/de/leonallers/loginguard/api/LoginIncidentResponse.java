package de.leonallers.loginguard.api;

import de.leonallers.loginguard.persistence.LoginIncident;

import java.time.Instant;

public record LoginIncidentResponse(String ip, int failedAttempts, Instant firstAttempt, Instant lastAttempt) {

    public static LoginIncidentResponse from(LoginIncident incident) {
        return new LoginIncidentResponse(incident.getIp(), incident.getFailedAttempts(), incident.getFirstAttempt(),
                incident.getLastAttempt());
    }
}
