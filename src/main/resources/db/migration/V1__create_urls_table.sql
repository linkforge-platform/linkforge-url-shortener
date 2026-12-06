CREATE TABLE urls(
    id   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    original_url  VARCHAR(2048) NOT NULL,
    short_code    VARCHAR(20) NOT NULL UNIQUE,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at    TIMESTAMP WITH TIME ZONE,
    click_count   BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT    chk_urls_click_count CHECK (click_count>=0)
);

CREATE INDEX idx_urls_created_at ON urls(created_at);
