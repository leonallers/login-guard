package de.leonallers.loginguard.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;

/**
 * Access to stored login attempts.
 */
public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {

    long countByIpAndSuccessFalseAndAttemptTimeAfter(String ip, Instant since);

}
