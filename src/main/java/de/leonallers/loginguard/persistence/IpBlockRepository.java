package de.leonallers.loginguard.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

/**
 * Access to stored IP blocks.
 */
public interface IpBlockRepository extends JpaRepository<IpBlock, Long> {

    /**
     * Returns the active block for the given IP, i.e. the one that has not expired at {@code now}.
     * <p>
     * Normally there is at most one; {@code findFirst ... OrderBy ... Desc} keeps this robust if concurrent requests
     * ever create two.
     */

    Optional<IpBlock> findFirstByIpAndBlockedUntilAfterOrderByBlockedUntilDesc(String ip, Instant now);

    boolean existsByIpAndBlockedUntilAfter(String ip, Instant now);

}
