package de.leonallers.loginguard.scheduling;

import de.leonallers.loginguard.service.IpBlockService;
import de.leonallers.loginguard.service.LoginAttemptService;
import de.leonallers.loginguard.service.LoginIncidentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CleanupJob {

    private static final Logger logger = LoggerFactory.getLogger(CleanupJob.class);
    private final IpBlockService ipBlockService;
    private final LoginAttemptService loginAttemptService;
    private final LoginIncidentService loginIncidentService;

    public CleanupJob(IpBlockService ipBlockService, LoginAttemptService loginAttemptService,
            LoginIncidentService loginIncidentService) {
        this.ipBlockService = ipBlockService;
        this.loginAttemptService = loginAttemptService;
        this.loginIncidentService = loginIncidentService;
    }

    @Scheduled(cron = "${loginguard.cleanup.cron}")
    public void deleteExpiredData() {
        int deletedAttempts = loginAttemptService.deleteExpiredAttempts();
        int deletedIncidents = loginIncidentService.deleteExpiredIncidents();
        int deletedBlocks = ipBlockService.deleteExpiredBlocks();
        logger.info("Cleanup finished: {} attempts, {} incidents, {} blocks deleted", deletedAttempts, deletedIncidents,
                deletedBlocks);
    }

}
