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
public class IpBlockRepositoryTest {

    private final Instant now = Instant.parse("2026-01-01T12:00:00Z");

    @Autowired
    private IpBlockRepository ipBlockRepository;

    @Test
    @DisplayName("Detects an active block")
    void existsActiveBlock_returnsTrueForActiveBlock() {
        String ip = "1.1.1.1";
        IpBlock block = new IpBlock(ip, now, now.plusSeconds(60));

        ipBlockRepository.save(block);
        boolean blocked = ipBlockRepository.existsByIpAndBlockedUntilAfter(ip, now);

        assertThat(blocked).isTrue();
    }

    @Test
    @DisplayName("Ignores an expired block")
    void existsActiveBlock_returnsFalseForExpiredBlock() {
        String ip = "1.1.1.1";
        IpBlock block = new IpBlock(ip, now.minus(Duration.ofDays(1)), now.minusSeconds(60));

        ipBlockRepository.save(block);
        boolean blocked = ipBlockRepository.existsByIpAndBlockedUntilAfter(ip, now);

        assertThat(blocked).isFalse();
    }

    @Test
    @DisplayName("Deletes only expired blocks")
    void deleteExpiredBefore_deletesOnlyExpiredBlocks() {
        String ip = "1.1.1.1";
        List<IpBlock> blocks = List.of(new IpBlock(ip, now.minus(Duration.ofDays(1)), now.plusSeconds(60)),
                new IpBlock("2.2.2.2", now.minus(Duration.ofDays(1)), now.minusSeconds(60)));

        ipBlockRepository.saveAll(blocks);
        int deleted = ipBlockRepository.deleteExpiredBefore(now);
        long values = ipBlockRepository.count();
        boolean blocked = ipBlockRepository.existsByIpAndBlockedUntilAfter(ip, now);

        assertThat(deleted).isEqualTo(1);
        assertThat(values).isEqualTo(1);
        assertThat(blocked).isTrue();
    }

}

