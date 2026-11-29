package de.leonallers.loginguard.api;

import de.leonallers.loginguard.service.LoginAttemptService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint for client applications to report login attempts.
 * <p>
 * Called after each login attempt, successful or not.
 */
@RestController
@RequestMapping("/api/login-attempts")
public class LoginAttemptController {

    private final LoginAttemptService loginAttemptService;

    public LoginAttemptController(LoginAttemptService loginAttemptService) {
        this.loginAttemptService = loginAttemptService;
    }

    /**
     * Reports a login attempt.
     * <p>
     * Responds with {@code 201 Created} and whether the IP is now blocked, or {@code 400 Bad Request} if the request is
     * invalid.
     */
    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public LoginAttemptResponse newLoginAttempt(@Valid @RequestBody LoginAttemptRequest loginAttemptRequest) {
        String ip = loginAttemptRequest.ip();
        boolean blocked =
                loginAttemptService.registerAttempt(ip, loginAttemptRequest.username(), loginAttemptRequest.success());
        return new LoginAttemptResponse(ip, blocked);
    }

}
