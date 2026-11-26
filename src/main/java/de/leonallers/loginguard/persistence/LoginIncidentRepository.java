package de.leonallers.loginguard.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface LoginIncidentRepository extends JpaRepository<LoginIncident, Long> {

    Optional<LoginIncident> findFirstByIpAndLastAttemptAfterOrderByLastAttemptDesc(String ip, Instant since);

}
