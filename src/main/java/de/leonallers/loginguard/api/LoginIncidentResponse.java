package de.leonallers.loginguard.api;

import de.leonallers.loginguard.persistence.LoginIncident;

import java.time.Instant;

/**
 * A login incident as returned by the API.
 *
 * @param ip             the attacking IP, in normalized form
 * @param failedAttempts total failed attempts of this incident
 * @param firstAttempt   time of the first failed attempt
 * @param lastAttempt    time of the most recent failed attempt
 */
public record LoginIncidentResponse(String ip, int failedAttempts, Instant firstAttempt, Instant lastAttempt) {

    public static LoginIncidentResponse from(LoginIncident incident) {
        return new LoginIncidentResponse(incident.getIp(), incident.getFailedAttempts(), incident.getFirstAttempt(),
                incident.getLastAttempt());
    }

}
