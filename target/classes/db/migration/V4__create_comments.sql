-- V4: Comments table
CREATE TABLE comments (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    post_id     UUID      NOT NULL REFERENCES posts(id) ON DELETE CASCADE,
    author_id   UUID      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    parent_id   UUID      REFERENCES comments(id) ON DELETE CASCADE,
    body        TEXT      NOT NULL,
    is_deleted  BOOLEAN   NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_comments_post ON comments (post_id);
CREATE INDEX idx_comments_author ON comments (author_id);
CREATE INDEX idx_comments_parent ON comments (parent_id);
