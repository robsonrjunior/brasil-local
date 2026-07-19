# documentacao-readme

## Purpose

O projeto deve possuir documentação clara no arquivo README.md que comunique seu propósito, stack, endpoints e instruções de uso para novos desenvolvedores.

## Requirements

### Requirement: README documenta o projeto

O projeto SHALL possuir um arquivo `README.md` na raiz que documente o propósito, stack tecnológica, endpoints da API e instruções de uso da aplicação.

#### Scenario: README contém descrição do projeto

- **WHEN** um desenvolvedor acessa o repositório
- **THEN** o README.md descreve que a aplicação é um mirror local de dados geográficos brasileiros obtidos da BrasilAPI

#### Scenario: README documenta a stack tecnológica

- **WHEN** um desenvolvedor lê o README
- **THEN** ele identifica as tecnologias utilizadas: Quarkus, Java, Hibernate/Panache, SQLite

#### Scenario: README lista os endpoints da API

- **WHEN** um desenvolvedor consulta o README
- **THEN** ele encontra a lista de endpoints com método HTTP, URL e descrição do que cada um faz

#### Scenario: README contém instruções para executar o projeto

- **WHEN** um desenvolvedor deseja rodar o projeto
- **THEN** ele encontra comandos para executar em modo dev (`./mvnw quarkus:dev`), empacotar (`./mvnw package`) e gerar nativo (`./mvnw package -Dnative`)

#### Scenario: README contém instruções para popular o banco

- **WHEN** um desenvolvedor deseja popular o banco de dados
- **THEN** ele encontra instruções para fazer `POST /api/importacao` e a descrição de que isso importa estados e cidades da BrasilAPI

#### Scenario: README contém instruções para rodar testes

- **WHEN** um desenvolvedor deseja executar os testes
- **THEN** ele encontra o comando `./mvnw test` documentado no README
