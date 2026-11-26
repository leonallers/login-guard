package de.leonallers.loginguard.service;

import de.leonallers.loginguard.persistence.LoginAttempt;
import de.leonallers.loginguard.persistence.LoginAttemptRepository;
import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.time.Instant;

@Service
public class LoginAttemptService {

    private final LoginAttemptRepository loginAttemptRepository;

    public LoginAttemptService(LoginAttemptRepository loginAttemptRepository) {
        this.loginAttemptRepository = loginAttemptRepository;
    }

    public void registerAttempt(String ip, String username, boolean success) {
        InetAddress ipAddress = InetAddress.ofLiteral(ip);
        LoginAttempt attempt = new LoginAttempt(ipAddress.getHostAddress(), username, success, Instant.now());
        loginAttemptRepository.save(attempt);
    }

}
