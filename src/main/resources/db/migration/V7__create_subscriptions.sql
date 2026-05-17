-- V7: Subscriptions table
CREATE TABLE subscriptions (
    follower_id UUID      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    author_id   UUID      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    PRIMARY KEY (follower_id, author_id),
    CONSTRAINT chk_no_self_subscribe CHECK (follower_id != author_id)
);

CREATE INDEX idx_subscriptions_follower ON subscriptions (follower_id);
CREATE INDEX idx_subscriptions_author ON subscriptions (author_id);
