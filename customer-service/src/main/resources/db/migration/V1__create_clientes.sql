CREATE TABLE clientes (
    id UUID PRIMARY KEY,
    tipo_pessoa VARCHAR(2) NOT NULL,
    documento VARCHAR(14) NOT NULL,
    nome VARCHAR(200) NOT NULL,
    data_nascimento DATE,
    data_constituicao DATE,
    razao_social VARCHAR(200),
    nome_fantasia VARCHAR(200),
    logradouro VARCHAR(200) NOT NULL,
    numero VARCHAR(30) NOT NULL,
    complemento VARCHAR(100),
    bairro VARCHAR(100) NOT NULL,
    cidade VARCHAR(100) NOT NULL,
    uf VARCHAR(2) NOT NULL,
    cep VARCHAR(8) NOT NULL,
    email VARCHAR(200),
    telefone VARCHAR(30),
    status VARCHAR(20) NOT NULL,
    criado_em TIMESTAMPTZ NOT NULL
);

CREATE UNIQUE INDEX uk_clientes_documento ON clientes (documento);
