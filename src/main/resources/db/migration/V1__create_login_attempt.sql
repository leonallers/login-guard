CREATE TABLE login_attempt (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ip varchar(45) NOT NULL,
    username varchar(25) NOT NULL,
    success boolean NOT NULL,
    attempt_time timestamptz NOT NULL
);

CREATE INDEX idx_login_attempt_ip_success_attempt_time
ON login_attempt(ip, success, attempt_time); -- index: =, range: >,<