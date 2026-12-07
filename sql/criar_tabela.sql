CREATE DATABASE IF NOT EXISTS rinha_robos
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE rinha_robos;

CREATE TABLE IF NOT EXISTS robo (
    codigo INT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    ataque INT NOT NULL,
    defesa INT NOT NULL,
    energia INT NOT NULL,
    vitorias INT NOT NULL DEFAULT 0,
    derrotas INT NOT NULL DEFAULT 0,
    total_combates INT NOT NULL DEFAULT 0,
    pontos INT NOT NULL DEFAULT 0,
    tipo VARCHAR(20) NOT NULL,
    CONSTRAINT chk_robo_codigo CHECK (codigo > 0),
    CONSTRAINT chk_robo_nome CHECK (CHAR_LENGTH(TRIM(nome)) > 0),
    CONSTRAINT chk_robo_ataque CHECK (ataque BETWEEN 10 AND 30),
    CONSTRAINT chk_robo_defesa CHECK (defesa BETWEEN 0 AND 20),
    CONSTRAINT chk_robo_energia CHECK (energia BETWEEN 0 AND 100),
    CONSTRAINT chk_robo_vitorias CHECK (vitorias >= 0),
    CONSTRAINT chk_robo_derrotas CHECK (derrotas >= 0),
    CONSTRAINT chk_robo_total CHECK (total_combates >= 0),
    CONSTRAINT chk_robo_pontos CHECK (pontos >= 0),
    CONSTRAINT chk_robo_tipo CHECK (tipo IN ('Ofensivo', 'Defensivo', 'Equilibrado'))
) ENGINE=InnoDB;
