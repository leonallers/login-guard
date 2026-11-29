package de.leonallers.loginguard.api;

/**
 * Response to a reported login attempt.
 * <p>
 * Intentionally only states whether the IP is blocked. Thresholds and attempt counts are not revealed, so attackers
 * cannot tune their rate to stay below them.
 *
 * @param ip      the IP as sent by the client
 * @param blocked whether the IP is now blocked
 */
public record LoginAttemptResponse(String ip, boolean blocked) {
}
