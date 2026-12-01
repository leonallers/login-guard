package de.leonallers.loginguard.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

/**
 * Access to stored login attempts.
 */
public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {

    long countByIpAndSuccessFalseAndAttemptTimeAfter(String ip, Instant since);

    @Modifying
    @Query("DELETE FROM LoginAttempt a WHERE a.attemptTime < :cutoff")
    int deleteOlderThan(@Param("cutoff") Instant cutoff);

}
