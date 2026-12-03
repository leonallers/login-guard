# LoginGuard

A small service that detects brute-force login attempts.

Applications report their login attempts to LoginGuard. If an IP has too many failed attempts in a short time, LoginGuard records an incident and blocks the IP for a while. Before a login, applications can ask whether an IP is currently blocked.

Built with Java 25, Spring Boot, PostgreSQL and Flyway.

## API

**Report a login attempt** (after each login)

```
POST /api/login-attempts
{"ip": "192.168.1.10", "username": "leon", "success": false}

201 Created
{"ip": "192.168.1.10", "blocked": false}
```

**Check an IP** (before a login)

```
GET /api/ip-status/192.168.1.10

200 OK
{"ip": "192.168.1.10", "blocked": true}
```

**List incidents**

```
GET /api/login-incidents
```

Invalid requests return `400` with [problem details](https://www.rfc-editor.org/rfc/rfc9457) listing the invalid fields.

## How it works

- Only failed attempts are counted, within a sliding window (default: 10 failures in 60 seconds).
- When an IP reaches the threshold, it is blocked (default: 15 minutes) and an incident is recorded.
- Further failed attempts extend the block and update the incident.
- After 24 hours without suspicious activity, the next attack starts a new incident.
- A scheduled job deletes old data: attempts after 7 days, incidents after 90 days, blocks once they expire.

## Design decisions

- **The server sets the timestamp.** Client clocks are not trusted.
- **IPs are normalized.** `2001:db8::1` and `2001:db8:0:0:0:0:0:1` are treated as the same IP, so attackers can't avoid detection by changing the notation.
- **Strict input.** Non-standard IPv4 notations like `1111` and booleans sent as strings are rejected.
- **Minimal responses.** Clients only learn whether an IP is blocked, not the thresholds or attempt counts.
- **No internal details in errors.** Unexpected errors return a generic `500`; details go to the log.

## Configuration

All values are set in `application.properties`:

```properties
loginguard.detection.window=60s
loginguard.detection.max-failed-attempts=10
loginguard.detection.rest-time=24h
loginguard.detection.blocking-time=15m

loginguard.cleanup.attempt-retention=7d
loginguard.cleanup.incident-retention=90d
loginguard.cleanup.cron=0 0 * * * *
```

The app refuses to start if a retention period is shorter than the time it depends on (e.g. attempt retention shorter than the detection window).

## Running

Requires Docker. PostgreSQL is started automatically via Docker Compose.

```bash
./mvnw spring-boot:run
```

Tests (unit tests and integration tests with Testcontainers):

```bash
./mvnw test
```

## Limitations

- Many users can share one IP (offices, mobile networks), so a strict threshold can block innocent users.
- With IPv6, an attacker can easily switch addresses within their own range.
- Two simultaneous requests for the same IP could create duplicate incidents.

For production use, tools like [fail2ban](https://github.com/fail2ban/fail2ban) or [CrowdSec](https://www.crowdsec.net/) are the better choice. This project was built to understand how such detection works.