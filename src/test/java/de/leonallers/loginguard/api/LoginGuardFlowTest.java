package de.leonallers.loginguard.api;

import de.leonallers.loginguard.TestcontainersConfiguration;
import de.leonallers.loginguard.persistence.IpBlockRepository;
import de.leonallers.loginguard.persistence.LoginAttemptRepository;
import de.leonallers.loginguard.persistence.LoginIncidentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.time.Instant;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public class LoginGuardFlowTest {

    private static final Instant START = Instant.parse("2026-01-01T12:00:00Z");
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private LoginAttemptRepository loginAttemptRepository;
    @Autowired
    private LoginIncidentRepository loginIncidentRepository;
    @Autowired
    private IpBlockRepository ipBlockRepository;
    @Autowired
    private MutableClock clock;

    @BeforeEach
    void setup() {
        loginAttemptRepository.deleteAll();
        loginIncidentRepository.deleteAll();
        ipBlockRepository.deleteAll();
        clock.setInstant(START);
    }

    private void reportFailedAttempt(String ip) throws Exception {
        mockMvc.perform(post("/api/login-attempts").contentType(MediaType.APPLICATION_JSON).content("""
                {"ip": "%s", "username": "leon", "success": false}""".formatted(ip))).andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Rejects an invalid IP with 400")
    void reportAttempt_invalidIp_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/login-attempts").contentType(MediaType.APPLICATION_JSON).content("""
                {"ip": "ABC", "username": "leon", "success": false}
                """)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors[0].field").value("ip"));
    }

    @Test
    @DisplayName("Rejects an invalid IP with 400 for ip status check")
    void ipStatus_invalidIp_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/ip-status/1111")).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Does not block an IP below the threshold")
    void belowThreshold_ipIsNotBlocked() throws Exception {
        for (int i = 1; i <= 9; i++) {
            reportFailedAttempt("1.1.1.1");
        }
        mockMvc.perform(get("/api/ip-status/1.1.1.1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.blocked").value(false));

    }

    @Test
    @DisplayName("Blocks an IP at the threshold and records an incident")
    void atThreshold_ipIsBlockedAndIncidentCreated() throws Exception {
        String ip = "192.168.1.7";
        for (int i = 1; i <= 10; i++) {
            reportFailedAttempt(ip);
        }

        mockMvc.perform(get("/api/ip-status/{ip}", ip)).andExpect(status().isOk())
                .andExpect(jsonPath("$.blocked").value(true));

        mockMvc.perform(get("/api/login-incidents")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].ip").value(ip));
    }

    @Test
    @DisplayName("Unblocks an IP after the blocking time has passed")
    void blockExpires_afterBlockingTime() throws Exception {
        String ip = "2001:db8::1";
        for (int i = 1; i <= 10; i++) {
            reportFailedAttempt(ip);
        }

        mockMvc.perform(get("/api/ip-status/{ip}", ip)).andExpect(jsonPath("$.blocked").value(true));

        clock.advance(Duration.ofMinutes(16));

        mockMvc.perform(get("/api/ip-status/{ip}", ip)).andExpect(jsonPath("$.blocked").value(false));
    }

    // --- testing [ApiExceptionHandler] ---

    @Test
    @DisplayName("Reports a missing success field as a field error")
    void reportAttempt_missingSuccess_returnsFieldError() throws Exception {
        mockMvc.perform(post("/api/login-attempts").contentType(MediaType.APPLICATION_JSON).content("""
                        {"ip": "192.168.1.1", "username": "leon"}""")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("success"));
    }

    @Test
    @DisplayName("Rejects a boolean sent as string")
    void reportAttempt_successAsString_returnsMalformedBody() throws Exception {
        mockMvc.perform(post("/api/login-attempts").contentType(MediaType.APPLICATION_JSON).content("""
                        {"ip": "192.168.1.1", "username": "leon", "success": "false"}""")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Malformed request body"));
    }

    @Test
    @DisplayName("Reports an invalid IP in the path as a field error")
    void ipStatus_invalidIp_returnsFieldError() throws Exception {
        mockMvc.perform(get("/api/ip-status/uiz1231oi23h")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field").value(hasItem("ip")));
    }

    @Test
    @DisplayName("Does not reveal internal class names for malformed JSON")
    void reportAttempt_malformedJson_hidesInternals() throws Exception {
        mockMvc.perform(post("/api/login-attempts").contentType(MediaType.APPLICATION_JSON).content("""
                        {"ip": , "username": "leon", "success": "false"}""")).andExpect(status().isBadRequest())
                .andExpect(content().string(not(containsString("de.leonallers"))));
    }

    @TestConfiguration
    static class TestClockConfig {
        @Bean
        @Primary
        MutableClock testClock() {
            return new MutableClock(Instant.parse("2026-01-01T12:00:00Z"));
        }
    }

}

