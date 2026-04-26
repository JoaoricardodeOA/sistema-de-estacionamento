-- =============================================================
-- Sistema de Estacionamento - Schema PostgreSQL (compativel com JPA/Hibernate)
-- Execute como superusuario (postgres) ou dono do banco.
-- =============================================================

-- Banco (rode separadamente se ainda nao existir):
-- CREATE DATABASE estacionamento;
-- \c estacionamento

DROP TABLE IF EXISTS movimentacoes CASCADE;
DROP TABLE IF EXISTS vagas CASCADE;
DROP TABLE IF EXISTS veiculos CASCADE;

-- Tabela unica usada por herdar Carro/Moto/Caminhonete via SINGLE_TABLE.
CREATE TABLE veiculos (
    id     BIGSERIAL PRIMARY KEY,
    placa  VARCHAR(10) NOT NULL UNIQUE,
    modelo VARCHAR(80) NOT NULL,
    cor    VARCHAR(40) NOT NULL,
    tipo   VARCHAR(20) NOT NULL
        CHECK (tipo IN ('CARRO', 'MOTO', 'CAMINHONETE'))
);

CREATE TABLE vagas (
    id      BIGSERIAL PRIMARY KEY,
    numero  INTEGER NOT NULL UNIQUE,
    ocupada BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE movimentacoes (
    id            BIGSERIAL PRIMARY KEY,
    veiculo_id    BIGINT NOT NULL REFERENCES veiculos(id),
    vaga_id       BIGINT NOT NULL REFERENCES vagas(id),
    data_entrada  TIMESTAMP NOT NULL,
    data_saida    TIMESTAMP,
    valor_pago    NUMERIC(10, 2)
);

-- Indices uteis para o uso da aplicacao.
CREATE INDEX idx_mov_veiculo_aberto
    ON movimentacoes (veiculo_id)
    WHERE data_saida IS NULL;

CREATE INDEX idx_mov_vaga_aberto
    ON movimentacoes (vaga_id)
    WHERE data_saida IS NULL;

-- Vagas iniciais (1 ate 10). O proprio sistema tambem cria essas vagas
-- na primeira execucao caso a tabela esteja vazia.
INSERT INTO vagas (numero, ocupada) VALUES
    (1, FALSE), (2, FALSE), (3, FALSE), (4, FALSE), (5, FALSE),
    (6, FALSE), (7, FALSE), (8, FALSE), (9, FALSE), (10, FALSE);
