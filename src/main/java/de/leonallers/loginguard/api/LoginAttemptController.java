package de.leonallers.loginguard.api;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/login-attempts")
public class LoginAttemptController {

    @PostMapping
    public LoginAttemptRequest newLoginAttempt(@RequestBody LoginAttemptRequest loginAttemptRequest) {
        return loginAttemptRequest;
    }

}
