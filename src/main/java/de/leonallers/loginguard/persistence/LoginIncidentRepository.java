package de.leonallers.loginguard.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

/**
 * Access to stored login incidents.
 */
public interface LoginIncidentRepository extends JpaRepository<LoginIncident, Long> {

    /**
     * Returns the active incident for the given IP, i.e. the one whose last attempt lies after {@code since}.
     * <p>
     * Normally there is at most one; {@code findFirst ... OrderBy ... Desc} keeps this robust if concurrent requests
     * ever create two.
     */
    Optional<LoginIncident> findFirstByIpAndLastAttemptAfterOrderByLastAttemptDesc(String ip, Instant since);

}
