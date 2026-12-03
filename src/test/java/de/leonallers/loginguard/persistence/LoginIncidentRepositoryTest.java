package de.leonallers.loginguard.persistence;

import de.leonallers.loginguard.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class LoginIncidentRepositoryTest {

    private final Instant now = Instant.parse("2026-01-01T12:00:00Z");

    @Autowired
    private LoginIncidentRepository loginIncidentRepository;

    @Test
    @DisplayName("Finds incident whose last attempt lies within the rest period")
    void findActiveIncident_returnsIncidentWithinRestPeriod() {
        LoginIncident incident = new LoginIncident("1.1.1.1", 8, now.minus(Duration.ofDays(1)), now.minusSeconds(3600));

        loginIncidentRepository.save(incident);
        Optional<LoginIncident> found =
                loginIncidentRepository.findFirstByIpAndLastAttemptAfterOrderByLastAttemptDesc("1.1.1.1",
                        now.minus(Duration.ofDays(1)));

        assertThat(found).contains(incident);
    }

    @Test
    @DisplayName("Ignores incident whose last attempt lies outside the rest period")
    void findActiveIncident_ignoresIncidentOutsideRestPeriod() {
        LoginIncident incident =
                new LoginIncident("1.1.1.1", 8, now.minus(Duration.ofDays(4)), now.minus(Duration.ofDays(2)));

        loginIncidentRepository.save(incident);
        Optional<LoginIncident> found =
                loginIncidentRepository.findFirstByIpAndLastAttemptAfterOrderByLastAttemptDesc("1.1.1.1",
                        now.minus(Duration.ofDays(1)));

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("Deletes only incidents older than the cutoff")
    void deleteOlderThan_deletesOnlyExpiredIncidents() {
        List<LoginIncident> incidents =
                List.of(new LoginIncident("1.1.1.1", 8, now.minus(Duration.ofDays(4)), now.minus(Duration.ofDays(2))),
                        new LoginIncident("2.2.2.2", 6, now.minus(Duration.ofDays(2)), now));

        loginIncidentRepository.saveAll(incidents);
        int deleted = loginIncidentRepository.deleteOlderThan(now.minus(Duration.ofDays(1)));
        long left = loginIncidentRepository.count();

        assertThat(deleted).isEqualTo(1);
        assertThat(left).isEqualTo(1);
    }

}
