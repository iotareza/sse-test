CREATE TABLE comments (
    id UUID PRIMARY KEY,
    resource_type VARCHAR(32) NOT NULL,
    resource_id VARCHAR(256) NOT NULL,
    user_id VARCHAR(128) NOT NULL,
    message TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_comments_resource_created
    ON comments (resource_type, resource_id, created_at DESC);
