package de.leonallers.loginguard.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * A single login attempt reported by a client application.
 * <p>
 * Attempts are never changed after they are stored. The IP is stored in normalized form and the attempt time is set
 * server-side.
 */

@Entity
@Table(name = "login_attempt")
public class LoginAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String ip;
    private String username;
    private boolean success;
    private Instant attemptTime;

    protected LoginAttempt() {
        // Required by JPA
    }

    public LoginAttempt(String ip, String username, boolean success, Instant attemptTime) {
        this.ip = ip;
        this.username = username;
        this.success = success;
        this.attemptTime = attemptTime;
    }

    public Long getId() {
        return id;
    }

    public String getIp() {
        return ip;
    }

    public String getUsername() {
        return username;
    }

    public boolean isSuccess() {
        return success;
    }

    public Instant getAttemptTime() {
        return attemptTime;
    }

}
