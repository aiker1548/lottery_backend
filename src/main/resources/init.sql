CREATE TABLE IF NOT EXISTS draws (
    id          BIGSERIAL PRIMARY KEY,
    status      VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    winning_combination VARCHAR(255),
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS tickets (
    id          BIGSERIAL PRIMARY KEY,
    draw_id     BIGINT       NOT NULL REFERENCES draws(id),
    combination VARCHAR(255) NOT NULL,
    status      VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_tickets_draw_id ON tickets(draw_id);
CREATE INDEX IF NOT EXISTS idx_draws_status    ON draws(status);
