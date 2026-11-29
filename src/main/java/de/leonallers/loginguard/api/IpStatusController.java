package de.leonallers.loginguard.api;

import de.leonallers.loginguard.service.IpBlockService;
import de.leonallers.loginguard.validation.ValidIp;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint for client applications to check an IP before a login attempt.
 */
@RestController
@RequestMapping("/api/ip-status")
public class IpStatusController {

    private final IpBlockService ipBlockService;

    public IpStatusController(IpBlockService ipBlockService) {
        this.ipBlockService = ipBlockService;
    }

    /**
     * Returns whether the given IP is currently blocked.
     * <p>
     * Responds with {@code 200 OK}, or {@code 400 Bad Request} if the IP is invalid.
     */
    @GetMapping("/{ip}")
    public IpStatusResponse getIpStatus(@PathVariable @NotBlank @ValidIp @Size(min = 7, max = 45) String ip) {
        return new IpStatusResponse(ip, ipBlockService.isIpBlocked(ip));
    }

}
