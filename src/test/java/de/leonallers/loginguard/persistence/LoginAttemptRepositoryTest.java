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

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class LoginAttemptRepositoryTest {

    private final Instant now = Instant.parse("2026-01-01T12:00:00Z");

    @Autowired
    private LoginAttemptRepository loginAttemptRepository;

    @Test
    @DisplayName("Stores a login attempt")
    void save_storesAttempt() {
        String ip = "1.1.1.1";
        LoginAttempt loginAttempt = new LoginAttempt(ip, "leon", true, now);

        loginAttemptRepository.save(loginAttempt);
        long attempts = loginAttemptRepository.count();

        assertThat(attempts).isEqualTo(1L);
    }

    @Test
    @DisplayName("Counts only failed attempts of the IP within the window")
    void countFailedAttempts_onlyCountsMatchingAttemptsInWindow() {
        String ip = "1.1.1.1";
        String otherIp = "2.2.2.2";
        String user = "leon";
        List<LoginAttempt> newAttempts = List.of(new LoginAttempt(ip, user, false, now.minusSeconds(30)),
                new LoginAttempt(ip, user, false, now.minusSeconds(10)), new LoginAttempt(ip, user, true, now),
                new LoginAttempt(ip, user, false, now.minusSeconds(120)), new LoginAttempt(otherIp, "max", false, now));

        loginAttemptRepository.saveAll(newAttempts);
        long attempts = loginAttemptRepository.countByIpAndSuccessFalseAndAttemptTimeAfter(ip, now.minusSeconds(60));

        assertThat(attempts).isEqualTo(2);
    }

    @Test
    @DisplayName("Deletes only attempts older than the cutoff")
    void deleteOlderThan_deletesOnlyExpiredAttempts() {
        String ip = "1.1.1.1";
        String otherIp = "2.2.2.2";
        String user = "leon";
        List<LoginAttempt> newAttempts = List.of(new LoginAttempt(ip, user, false, now.minus(Duration.ofDays(8))),
                new LoginAttempt(otherIp, "max", false, now.minus(Duration.ofDays(1))));

        loginAttemptRepository.saveAll(newAttempts);
        long attempts = loginAttemptRepository.deleteOlderThan(now.minus(Duration.ofDays(7)));
        long values = loginAttemptRepository.count();

        assertThat(attempts).isEqualTo(1);
        assertThat(values).isEqualTo(1);
    }

}
