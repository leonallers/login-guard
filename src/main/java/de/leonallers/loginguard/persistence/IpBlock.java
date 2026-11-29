package de.leonallers.loginguard.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "ip_block")
public class IpBlock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String ip;
    private Instant blockedSince;
    private Instant blockedUntil;

    protected IpBlock() {

    }

    public IpBlock(String ip, Instant blockedSince, Instant blockedUntil) {
        this.ip = ip;
        this.blockedSince = blockedSince;
        this.blockedUntil = blockedUntil;
    }

    public Long getId() {
        return id;
    }

    public String getIp() {
        return ip;
    }

    public Instant getBlockedSince() {
        return blockedSince;
    }

    public Instant getBlockedUntil() {
        return blockedUntil;
    }

    public void extendUntil(Instant newBlockedUntil) {
        blockedUntil = newBlockedUntil;
    }

}
