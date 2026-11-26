package de.leonallers.loginguard.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "login_incident")
public class LoginIncident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String ip;
    private int failedAttempts;
    private Instant firstAttempt;
    private Instant lastAttempt;

    protected LoginIncident() {
    }

    public LoginIncident(String ip, int failedAttempts, Instant firstAttempt, Instant lastAttempt) {
        this.ip = ip;
        this.failedAttempts = failedAttempts;
        this.firstAttempt = firstAttempt;
        this.lastAttempt = lastAttempt;
    }

    public long getId() {
        return id;
    }

    public String getIp() {
        return ip;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public Instant getFirstAttempt() {
        return firstAttempt;
    }

    public Instant getLastAttempt() {
        return lastAttempt;
    }

    public void recordFailedAttempt(Instant at) {
        failedAttempts++;
        lastAttempt = at;
    }

}
