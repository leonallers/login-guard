package de.leonallers.loginguard.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface IpBlockRepository extends JpaRepository<IpBlock, Long> {

    Optional<IpBlock> findFirstByIpAndBlockedUntilAfterOrderByBlockedUntilDesc(String ip, Instant now);

    boolean existsByIpAndBlockedUntilAfter(String ip, Instant now);

}
