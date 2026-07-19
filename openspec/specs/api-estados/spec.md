## Purpose

API REST para consulta de estados brasileiros — listagem e busca por código IBGE ou UF. Expõe endpoints que retornam DTOs de estado em formato JSON, sem expor IDs internos de persistência.

## Requirements

### Requirement: Listar todos os estados
O sistema SHALL retornar a lista completa de estados brasileiros cadastrados.

#### Scenario: Lista de estados com dados
- **WHEN** o cliente faz `GET /api/estados`
- **THEN** o sistema retorna HTTP 200 com um array JSON de `EstadoDTO`, cada item contendo `codigoIbge`, `nome` e `sigla`

#### Scenario: Lista de estados vazia
- **WHEN** o cliente faz `GET /api/estados` e não há estados cadastrados
- **THEN** o sistema retorna HTTP 200 com um array JSON vazio

### Requirement: Buscar estado por código IBGE
O sistema SHALL permitir busca de um estado pelo seu código IBGE via query parameter.

#### Scenario: Estado encontrado por código IBGE
- **WHEN** o cliente faz `GET /api/estados?codigoIbge=35`
- **THEN** o sistema retorna HTTP 200 com o `EstadoDTO` correspondente

#### Scenario: Estado não encontrado por código IBGE
- **WHEN** o cliente faz `GET /api/estados?codigoIbge=999`
- **THEN** o sistema retorna HTTP 404

### Requirement: Buscar estado por UF
O sistema SHALL permitir busca de um estado pela sua sigla (UF) via query parameter.

#### Scenario: Estado encontrado por UF
- **WHEN** o cliente faz `GET /api/estados?uf=SP`
- **THEN** o sistema retorna HTTP 200 com o `EstadoDTO` correspondente

#### Scenario: Estado não encontrado por UF
- **WHEN** o cliente faz `GET /api/estados?uf=XX`
- **THEN** o sistema retorna HTTP 404
