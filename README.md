# brasil-local

Mirror local de dados geográficos brasileiros (estados e municípios) obtidos da [BrasilAPI](https://brasilapi.com.br), servidos via API REST.

## Stack

- Java 25
- [Quarkus](https://quarkus.io/) 3.37
- Hibernate ORM com Panache
- SQLite
- Maven

## Pré-requisitos

- Java 25+

## Executar

```bash
./mvnw quarkus:dev
```

A aplicação sobe em `http://localhost:8080`. O Dev UI do Quarkus fica em `http://localhost:8080/q/dev/`.

## Popular o banco de dados

O banco começa vazio. Para importar todos os estados e municípios da BrasilAPI:

```bash
curl -X POST http://localhost:8080/api/importacao
```

A importação é síncrona e retorna um relatório por UF:

```json
[
  { "uf": "SP", "estadoImportado": true, "cidadesImportadas": true, "totalCidades": 645, "erro": null },
  { "uf": "RJ", "estadoImportado": true, "cidadesImportadas": true, "totalCidades": 92, "erro": null }
]
```

Os dados persistem entre reinicializações (banco SQLite local `brasil-local.db`).

## Endpoints da API

### Estados

| Método | URL | Descrição |
|--------|-----|-----------|
| `GET` | `/api/estados` | Lista todos os estados |
| `GET` | `/api/estados?codigoIbge=35` | Busca estado pelo código IBGE |
| `GET` | `/api/estados?uf=SP` | Busca estado pela sigla (case-insensitive) |

**Resposta:**
```json
{ "codigoIbge": 35, "nome": "São Paulo", "sigla": "SP" }
```

### Cidades

| Método | URL | Descrição |
|--------|-----|-----------|
| `GET` | `/api/cidades` | Lista paginada (page, size, sort=nome|codigoIbge) |
| `GET` | `/api/cidades/{codigoIbge}` | Busca cidade pelo código IBGE |
| `GET` | `/api/cidades/estado/{uf}` | Lista todas as cidades de um estado |

**Resposta:**
```json
{
  "codigoIbge": 3550308,
  "nome": "São Paulo",
  "estado": { "codigoIbge": 35, "nome": "São Paulo", "sigla": "SP" }
}
```

### Importação

| Método | URL | Descrição |
|--------|-----|-----------|
| `POST` | `/api/importacao` | Importa estados e municípios da BrasilAPI |

## Build

```bash
./mvnw package
```

Para gerar executável nativo:

```bash
./mvnw package -Dnative
```

## Testes

```bash
./mvnw test
```
