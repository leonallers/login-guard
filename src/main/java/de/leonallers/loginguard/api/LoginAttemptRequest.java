package de.leonallers.loginguard.api;

public record LoginAttemptRequest(String ip, String username, Boolean success) {
}
