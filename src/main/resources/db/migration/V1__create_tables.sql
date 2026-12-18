CREATE TABLE clientes (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    telefone VARCHAR(20) NOT NULL,
    cep VARCHAR(8),
    logradouro VARCHAR(150),
    bairro VARCHAR(100),
    cidade VARCHAR(100),
    uf VARCHAR(2)
);

CREATE TABLE ordens_servico (
    id BIGSERIAL PRIMARY KEY,
    cliente_id BIGINT NOT NULL REFERENCES clientes(id),
    equipamento VARCHAR(120) NOT NULL,
    descricao VARCHAR(500) NOT NULL,
    status VARCHAR(20) NOT NULL,
    prioridade VARCHAR(10) NOT NULL,
    data_abertura TIMESTAMP NOT NULL,
    data_conclusao TIMESTAMP
);

CREATE INDEX idx_os_status ON ordens_servico(status);