## Purpose

Interface de abstração para provedores de dados de localidades (UFs e municípios brasileiros), desacoplando os consumidores da implementação específica. A primeira implementação consome a BrasilAPI (https://brasilapi.com.br).

## Requirements

### Requirement: Interface de provider de localidades
O sistema SHALL definir uma interface de provider de localidades com operações para buscar todas as UFs do Brasil e buscar os municípios de uma UF, retornando dados normalizados (código IBGE, nome, sigla) independentes do formato do provedor externo. Os consumidores (serviço de importação) MUST depender apenas da interface, nunca de uma implementação concreta.

#### Scenario: Consumo via interface
- **WHEN** o serviço de importação precisa de dados de localidades
- **THEN** ele obtém as UFs e os municípios exclusivamente através da interface do provider, sem referenciar a implementação BrasilAPI

#### Scenario: Dados normalizados de UF
- **WHEN** o provider retorna UFs
- **THEN** cada UF contém código IBGE numérico, sigla e nome, sem estruturas específicas do provedor externo

#### Scenario: Dados normalizados de município
- **WHEN** o provider retorna municípios de uma UF
- **THEN** cada município contém código IBGE e nome

### Requirement: Implementação BrasilAPI
O sistema SHALL fornecer uma implementação da interface de provider que consome a BrasilAPI, usando `GET {baseUrl}/api/ibge/uf/v1` para UFs e `GET {baseUrl}/api/ibge/municipios/v1/{siglaUF}` para municípios. A URL base MUST ser configurável via `application.properties`, e as chamadas MUST ter timeout de conexão e leitura configurados.

#### Scenario: Busca de UFs na BrasilAPI
- **WHEN** o provider BrasilAPI busca as UFs
- **THEN** ele chama `GET /api/ibge/uf/v1` e mapeia cada item (`id` → código IBGE, `sigla`, `nome`) para o modelo normalizado

#### Scenario: Busca de municípios na BrasilAPI
- **WHEN** o provider BrasilAPI busca os municípios da UF "SC"
- **THEN** ele chama `GET /api/ibge/municipios/v1/SC` e mapeia cada item (`codigo_ibge`, `nome`) para o modelo normalizado

#### Scenario: Falha da API externa
- **WHEN** a BrasilAPI responde com erro HTTP ou excede o timeout
- **THEN** o provider propaga uma exceção identificando a operação e a UF afetada (quando aplicável)
