package de.leonallers.loginguard.api;

import de.leonallers.loginguard.service.LoginIncidentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoint for listing detected login incidents.
 */
@RestController
@RequestMapping("/api/login-incidents")
public class LoginIncidentController {

    private final LoginIncidentService loginIncidentService;

    public LoginIncidentController(LoginIncidentService loginIncidentService) {
        this.loginIncidentService = loginIncidentService;
    }

    /**
     * Returns all recorded incidents.
     */
    @GetMapping
    public List<LoginIncidentResponse> getAllIncidents() {
        return loginIncidentService.getAllIncidents().stream().map(LoginIncidentResponse::from).toList();
    }

}
