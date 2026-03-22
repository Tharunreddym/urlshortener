CREATE TABLE urls (
    id         BIGSERIAL    PRIMARY KEY,
    short_code VARCHAR(10)  NOT NULL UNIQUE,
    long_url   TEXT         NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE clicks (
    id         BIGSERIAL    PRIMARY KEY,
    short_code VARCHAR(10)  NOT NULL,
    clicked_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    ip_address VARCHAR(45),
    user_agent TEXT
);

CREATE INDEX idx_clicks_short_code ON clicks(short_code);
CREATE INDEX idx_clicks_clicked_at ON clicks(clicked_at);
CREATE INDEX idx_urls_short_code    ON urls(short_code);
