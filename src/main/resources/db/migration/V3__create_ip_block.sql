CREATE TABLE ip_block(
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ip varchar(45) NOT NULL,
    blocked_since timestamptz NOT NULL,
    blocked_until timestamptz NOT NULL,
    CONSTRAINT chk_blocked_since_before_blocked_until CHECK (blocked_since < blocked_until)
);

CREATE INDEX idx_ip_block_ip_blocked_until
ON ip_block(ip, blocked_until);
