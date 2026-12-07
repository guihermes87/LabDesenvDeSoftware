
-- Usuários de teste (as senhas ficam salvas como hash BCrypt):
--   admin@museu.br    / admin1234   -> Administrador
--   editor@museu.br   / editor1234  -> Editor
--   leitor@gmail.com  / leitor1234  -> Leitor

CREATE DATABASE IF NOT EXISTS CadastroMuseu2
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;
USE CadastroMuseu2;


CREATE TABLE IF NOT EXISTS categoria (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    nome      VARCHAR(255) NOT NULL UNIQUE,
    descricao VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS noticia (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    titulo          VARCHAR(200) NOT NULL,
    resumo          VARCHAR(500) NOT NULL,
    texto           TEXT NOT NULL,
    imagem_capa     VARCHAR(255),
    categoria_id    INT NOT NULL,
    autor           VARCHAR(100),
    data_publicacao DATE,
    situacao        VARCHAR(20) NOT NULL,
    destaque        BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (categoria_id) REFERENCES categoria(id)
);

CREATE TABLE IF NOT EXISTS usuario (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nome          VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    senha         VARCHAR(255) NOT NULL,
    perfil        VARCHAR(50) NOT NULL,
    ativo         BOOLEAN NOT NULL DEFAULT TRUE,
    data_cadastro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------------------
-- Categorias do museu
-- ---------------------------------------------------------------------
INSERT IGNORE INTO categoria (nome, descricao) VALUES
  ('Exposições', 'Mostras temporárias e permanentes do museu'),
  ('Eventos',    'Palestras, lançamentos, visitas guiadas e encontros'),
  ('Acervo',     'Novas peças, doações e restaurações do acervo'),
  ('Comunidade', 'Ações com escolas, parcerias e avisos ao público'),
  ('Oficinas',   'Atividades educativas e cursos para o público');

-- ---------------------------------------------------------------------
-- Usuários de teste (um de cada perfil)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO usuario (nome, email, senha, perfil, ativo) VALUES
  ('Administrador Geral', 'admin@museu.br',   '$2a$10$TcYCQcgIxJQTBN2JhJqts.v.T5jY0L8LGODXcWRlfJ7iC0C9jrAiq', 'Administrador', TRUE),
  ('Equipe do Museu',     'editor@museu.br',  '$2a$10$8LOoSFq5aE1ubz9a14ntZOppWRRz19dFEzLZHtrSmNvyon5I.aWYe', 'Editor',        TRUE),
  ('Leitor da Comunidade','leitor@gmail.com', '$2a$10$JF1sdGqyIGo9hNtnlznjxumKlxbJp4bM7MFtaIYS.cb4ByEVEqpO6', 'Leitor',        TRUE);


