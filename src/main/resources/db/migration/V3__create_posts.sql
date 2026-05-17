-- V3: Posts table with full-text search
CREATE TABLE posts (
    id            UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    author_id     UUID         NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    category_id   UUID         REFERENCES categories(id) ON DELETE SET NULL,
    title         VARCHAR(255) NOT NULL,
    slug          VARCHAR(300) NOT NULL UNIQUE,
    content       TEXT         NOT NULL,
    cover_url     VARCHAR(500),
    status        VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',
    views_count   INTEGER      NOT NULL DEFAULT 0,
    published_at  TIMESTAMP,
    created_at    TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMP    NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_post_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'SCHEDULED'))
);

-- Full-text search support
ALTER TABLE posts ADD COLUMN search_vector tsvector
    GENERATED ALWAYS AS (to_tsvector('english', coalesce(title, '') || ' ' || coalesce(content, ''))) STORED;

CREATE INDEX idx_posts_search ON posts USING GIN (search_vector);
CREATE INDEX idx_posts_author ON posts (author_id);
CREATE INDEX idx_posts_category ON posts (category_id);
CREATE INDEX idx_posts_status ON posts (status);
CREATE INDEX idx_posts_slug ON posts (slug);
CREATE INDEX idx_posts_published_at ON posts (published_at DESC);
