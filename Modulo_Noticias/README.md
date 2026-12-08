# Módulo de Notícias — Museu Treze de Maio

Aplicação desktop em **Java + JavaFX** para o Museu Treze de Maio (Santa Maria/RS) publicar notícias sobre exposições, eventos, acervo, comunidade e oficinas. A equipe do museu cadastra e publica as notícias, e os usuários cadastrados (pesquisadores e comunidade negra santa-mariense) acompanham as publicações pelo feed.

Trabalho da disciplina de Ciência da Computação — UFN.

## Funcionalidades

- **Visitante:** abre o sistema, entra com e-mail e senha ou cria uma conta (sempre como Leitor).
- **Login e perfis de acesso:** cada perfil vê apenas os menus permitidos.
- **Cadastro de notícias:** título, resumo, texto, imagem de capa (arquivo escolhido no computador), categoria, autor, data de publicação, situação (Rascunho, Publicada ou Arquivada) e destaque.
- **Cadastro de categorias:** Exposições, Eventos, Acervo, Comunidade e Oficinas (e outras que a equipe criar).
- **Feed:** lista só as notícias publicadas, com as de destaque primeiro; busca por título e categoria; leitura completa com imagem.
- **Usuários:** cadastro, edição, ativação/desativação e busca (Administrador); "Meus dados" com troca de senha (todos).
- **Segurança:** senhas salvas com hash BCrypt; todo acesso ao banco usa `PreparedStatement`.

| Perfil | O que acessa |
|---|---|
| Leitor | Feed e Meus dados |
| Editor (equipe do museu) | Feed, Meus dados, notícias e categorias |
| Administrador | Tudo do Editor + gerenciamento de usuários |

## Tecnologias

- Java 17+ e JavaFX 21 (telas em FXML)
- Maven
- MySQL 8 (JDBC com `PreparedStatement`, padrão DAO)
- Spring Security Crypto (somente o `BCryptPasswordEncoder`, para o hash das senhas)


## Como executar

### 1. Banco de dados

1. Instale o **MySQL Server 8** e o **MySQL Workbench**.
2. No Workbench, abra `sql/cadastromuseu2.sql` e execute o script inteiro (⚡).
   Ele cria o banco `CadastroMuseu2`, as tabelas, as categorias, três usuários de teste e notícias de exemplo.

### 2. Conexão

Abra `src/main/java/inf/museu/modulo_noticias/conexao/Conexao.java` e informe o usuário e a senha do **seu** MySQL:

```java
DriverManager.getConnection("jdbc:mysql://127.0.0.1:3306/CadastroMuseu2?...", "root", "SUA_SENHA_DO_MYSQL");
```

### 3. Executar

- **IntelliJ IDEA / NetBeans:** abra a pasta do projeto, recarregue o Maven (*Reload All Maven Projects*) e execute a classe `inf.museu.modulo_noticias.Launcher`.


### Usuários de teste


| admin@museu.br | admin1234 | Administrador |

| editor@museu.br | editor1234 | Editor |

| leitor@gmail.com | leitor1234 | Leitor |

## Documentação

A pasta `docs/` contém a Especificação de Requisitos (ERS), o modelo do banco, o protótipo das telas e o relatório final.

## Integrantes

- Guilherme Bacin Hermes
- Maria Antônia Espinosa Woltmann
