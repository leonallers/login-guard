package de.leonallers.loginguard.api;

public record LoginAttemptResponse(String ip, boolean blocked) {
}
