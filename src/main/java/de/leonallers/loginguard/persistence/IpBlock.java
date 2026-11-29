package de.leonallers.loginguard.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * A temporary block for a single IP.
 * <p>
 * A block is active until {@code blockedUntil}. It can only be changed through {@link #extendUntil(Instant)}.
 */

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
        // Required by JPA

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

    /**
     * Extends this block to the given end time.
     * <p>
     * A block is never shortened: if {@code newBlockedUntil} is not later than the current end, the block stays
     * unchanged.
     *
     * @param newBlockedUntil the new end of the block
     */
    public void extendUntil(Instant newBlockedUntil) {
        if (blockedUntil.isBefore(newBlockedUntil)) {
            blockedUntil = newBlockedUntil;
        }
    }

}
