CREATE INDEX idx_login_attempt_attempt_time
ON login_attempt(attempt_time);

CREATE INDEX idx_login_incident_last_attempt
ON login_incident(last_attempt);