CREATE TABLE login_incident (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ip varchar(45) NOT NULL,
    failed_attempts int NOT NULL,
    first_attempt timestamptz NOT NULL,
    last_attempt timestamptz NOT NULL,
    CONSTRAINT chk_failed_attempts CHECK (failed_attempts > 0),
    CONSTRAINT chk_first_attempt_before_last_attempt CHECK (first_attempt <= last_attempt)
);

CREATE INDEX idx_login_incident_ip_last_attempt
ON login_incident(ip, last_attempt);