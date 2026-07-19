## Purpose

API REST para consulta de cidades brasileiras — listagem paginada, busca por código IBGE e listagem por estado. Expõe endpoints que retornam DTOs de cidade em formato JSON, com o estado aninhado, sem expor IDs internos de persistência.

## Requirements

### Requirement: Listar cidades paginada e ordenada
O sistema SHALL retornar cidades de forma paginada, com ordenação configurável.

#### Scenario: Listagem paginada ordenada por nome
- **WHEN** o cliente faz `GET /api/cidades?page=0&size=20&sort=nome`
- **THEN** o sistema retorna HTTP 200 com um array JSON de `CidadeDTO` contendo até 20 itens, ordenados alfabeticamente por nome, cada item incluindo `codigoIbge`, `nome` e o objeto `estado` completo (`codigoIbge`, `nome`, `sigla`)

#### Scenario: Listagem paginada ordenada por código IBGE
- **WHEN** o cliente faz `GET /api/cidades?page=0&size=20&sort=codigoIbge`
- **THEN** o sistema retorna HTTP 200 com um array JSON de `CidadeDTO` contendo até 20 itens, ordenados numericamente por código IBGE

#### Scenario: Listagem sem dados
- **WHEN** o cliente faz `GET /api/cidades?page=0&size=20&sort=nome` e não há cidades cadastradas
- **THEN** o sistema retorna HTTP 200 com um array JSON vazio

#### Scenario: Parâmetros de paginação padrão
- **WHEN** o cliente faz `GET /api/cidades` sem especificar page, size ou sort
- **THEN** o sistema assume `page=0`, `size=20`, `sort=nome`

### Requirement: Buscar cidade por código IBGE
O sistema SHALL permitir busca de uma cidade pelo seu código IBGE.

#### Scenario: Cidade encontrada
- **WHEN** o cliente faz `GET /api/cidades/3550308`
- **THEN** o sistema retorna HTTP 200 com o `CidadeDTO` correspondente, incluindo o estado completo aninhado

#### Scenario: Cidade não encontrada
- **WHEN** o cliente faz `GET /api/cidades/9999999`
- **THEN** o sistema retorna HTTP 404

### Requirement: Listar cidades por estado
O sistema SHALL retornar todas as cidades de um estado, sem paginação, a partir da UF.

#### Scenario: Cidades de um estado com resultados
- **WHEN** o cliente faz `GET /api/cidades/estado/SP`
- **THEN** o sistema retorna HTTP 200 com um array JSON de `CidadeDTO` contendo todas as cidades do estado SP, cada uma incluindo o estado completo aninhado

#### Scenario: Estado sem cidades cadastradas
- **WHEN** o cliente faz `GET /api/cidades/estado/MG` e o estado MG existe mas não tem cidades
- **THEN** o sistema retorna HTTP 200 com um array JSON vazio

#### Scenario: Estado não encontrado
- **WHEN** o cliente faz `GET /api/cidades/estado/XX`
- **THEN** o sistema retorna HTTP 404
