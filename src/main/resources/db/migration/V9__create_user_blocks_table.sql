CREATE TABLE user_blocks (
    blocker_id BIGINT NOT NULL,
    blocked_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL,

    CONSTRAINT pk_user_blocks
        PRIMARY KEY (blocker_id, blocked_id),

    CONSTRAINT chk_user_blocks_different_users
        CHECK (blocker_id <> blocked_id),

    CONSTRAINT fk_user_blocks_blocker
        FOREIGN KEY (blocker_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_user_blocks_blocked
        FOREIGN KEY (blocked_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_user_blocks_blocked_id
    ON user_blocks(blocked_id);