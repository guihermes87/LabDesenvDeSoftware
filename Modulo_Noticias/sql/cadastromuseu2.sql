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

SET SQL_SAFE_UPDATES = 0;
UPDATE usuario SET data_cadastro = NOW() WHERE data_cadastro < '1000-01-01';
SET SQL_SAFE_UPDATES = 1;

UPDATE usuario SET senha = '$2a$10$JF1sdGqyIGo9hNtnlznjxumKlxbJp4bM7MFtaIYS.cb4ByEVEqpO6' WHERE email = 'leitor@gmail.com';

INSERT INTO noticia (titulo, resumo, texto, imagem_capa, categoria_id, autor, data_publicacao, situacao, destaque) VALUES
('Museu recebe acervo fotográfico de clube social centenário',
    'Doação reúne mais de 300 fotografias de bailes e festas das décadas de 1950 a 1980.',
    'O Museu Treze de Maio recebeu a doação de um acervo com mais de 300 fotografias de bailes, desfiles e encontros realizados por clubes sociais negros de Santa Maria. As imagens passarão por catalogação e higienização antes de serem expostas ao público em 2027.',
    'https://picsum.photos/seed/acervofoto/800/450.jpg',
    (SELECT id FROM categoria WHERE nome = 'Acervo'),
    'Equipe do Museu', '2026-12-02', 'Publicada', FALSE),

('Sarau Vozes do Treze reúne poesia e música no sábado',
    'Evento gratuito abre o palco para artistas da comunidade negra santa-mariense.',
    'Neste sábado, a partir das 18h, o museu promove o Sarau Vozes do Treze, com apresentações de poesia, música e dança de artistas locais. A entrada é gratuita e quem quiser se apresentar pode se inscrever na recepção do museu até sexta-feira.',
    'https://picsum.photos/seed/sarau/800/450.jpg',
    (SELECT id FROM categoria WHERE nome = 'Eventos'),
    'Equipe do Museu', '2026-12-06', 'Publicada', TRUE),

('Projeto leva estudantes da rede pública para visitas guiadas',
    'Parceria com escolas da região prevê visitas mensais ao longo de 2027.',
    'Um novo projeto de educação patrimonial vai trazer turmas de escolas públicas de Santa Maria para visitas guiadas ao museu. As visitas incluem uma conversa sobre a história da comunidade negra da cidade e uma atividade prática com objetos do acervo.',
    'https://picsum.photos/seed/escolas/800/450.jpg',
    (SELECT id FROM categoria WHERE nome = 'Comunidade'),
    'Equipe do Museu', '2026-12-04', 'Publicada', FALSE),

('Exposição Memórias do Trabalho entra em cartaz',
    'Mostra apresenta ferramentas, documentos e relatos de trabalhadores negros da ferrovia.',
    'A exposição Memórias do Trabalho reúne ferramentas, carteiras de trabalho, fotografias e depoimentos de trabalhadores negros que atuaram na ferrovia de Santa Maria. A mostra fica aberta de terça a sábado, das 9h às 17h, até o fim de março.',
    'https://picsum.photos/seed/ferrovia/800/450.jpg',
    (SELECT id FROM categoria WHERE nome = 'Exposições'),
    'Equipe do Museu', '2026-12-07', 'Publicada', FALSE);