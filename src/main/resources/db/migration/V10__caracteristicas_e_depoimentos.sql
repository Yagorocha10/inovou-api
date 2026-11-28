ALTER TABLE produto ADD COLUMN caracteristicas VARCHAR(1000) NOT NULL DEFAULT '';

CREATE TABLE depoimento (
    id        BIGSERIAL PRIMARY KEY,
    autor     VARCHAR(80)  NOT NULL,
    produto   VARCHAR(120),
    nota      INTEGER      NOT NULL CHECK (nota BETWEEN 1 AND 5),
    texto     VARCHAR(400) NOT NULL,
    ativo     BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMP    NOT NULL
);

CREATE INDEX idx_depoimento_ativo_criado ON depoimento (ativo, criado_em DESC);
