-- V6: Likes table
CREATE TABLE likes (
    user_id    UUID      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    post_id    UUID      NOT NULL REFERENCES posts(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    PRIMARY KEY (user_id, post_id)
);

CREATE INDEX idx_likes_post ON likes (post_id);
