## Purpose

Endpoint de importação que repopula o banco de estados e municípios a partir do provider de localidades, com coleta concorrente, tabelas temporárias + swap atômico e relatório por UF.

## Requirements

### Requirement: Endpoint único de importação
O sistema SHALL expor `POST /api/importacao` como único endpoint para repopular o banco: apaga os dados atuais e os recria a partir do provider de localidades. A resposta MUST ser síncrona — o endpoint só responde após toda a coleta e o swap terminarem.

#### Scenario: Importação completa bem-sucedida
- **WHEN** `POST /api/importacao` é chamado e o provider responde com sucesso para as UFs e para os municípios de todas as UFs
- **THEN** o sistema responde 200 com um array contendo todas as UFs, cada uma com `estadoImportado=true` e `cidadesImportadas=true`, e os dados ficam disponíveis em `/api/estados` e `/api/cidades`

#### Scenario: Falha ao buscar a lista de UFs
- **WHEN** a busca da lista de UFs no provider falha
- **THEN** o sistema responde 502 com uma mensagem de erro e os dados existentes nas tabelas oficiais permanecem intactos

#### Scenario: Importação concorrente bloqueada
- **WHEN** `POST /api/importacao` é chamado enquanto outra importação está em andamento
- **THEN** o sistema responde 409 sem iniciar nova coleta

### Requirement: Ordem de coleta e concorrência limitada
A importação SHALL buscar primeiro a lista de UFs e, em seguida, os municípios de todas as UFs, executando no máximo 5 requisições de municípios simultaneamente.

#### Scenario: UFs antes de municípios
- **WHEN** uma importação inicia
- **THEN** a busca de municípios só começa após a lista de UFs ter sido obtida com sucesso

#### Scenario: Limite de 5 requisições simultâneas
- **WHEN** os municípios das 27 UFs são coletados
- **THEN** em nenhum momento existem mais de 5 requisições de municípios em andamento simultaneamente

### Requirement: Swap por tabelas temporárias
A importação SHALL gravar os dados coletados em tabelas temporárias e, ao final, efetivar a troca por rename dentro de uma única transação, de forma que as tabelas oficiais nunca fiquem vazias ou ausentes para leitores. Em caso de falha durante a gravação ou o swap, a transação MUST ser revertida, preservando os dados anteriores.

#### Scenario: Consulta durante a importação
- **WHEN** `GET /api/estados` é chamado enquanto uma importação está em andamento
- **THEN** a resposta contém os dados anteriores à importação, nunca uma lista vazia por causa da importação

#### Scenario: Swap efetivado ao final
- **WHEN** a coleta termina e o swap é executado com sucesso
- **THEN** as tabelas oficiais passam a conter exatamente os dados coletados e as tabelas temporárias não existem mais

#### Scenario: Falha durante o swap
- **WHEN** ocorre um erro ao gravar nas tabelas temporárias ou ao renomear
- **THEN** as tabelas oficiais permanecem com os dados anteriores

#### Scenario: Importações consecutivas
- **WHEN** `POST /api/importacao` é executado duas vezes em sequência com sucesso
- **THEN** ambas terminam com sucesso e as consultas refletem os dados da última importação

### Requirement: Relatório por UF
A resposta da importação SHALL ser um array com uma entrada por UF, ordenado por sigla, contendo: `uf` (sigla), `estadoImportado` (boolean), `cidadesImportadas` (boolean), `totalCidades` (inteiro) e `erro` (string ou null). Quando a busca de municípios de uma UF falha, a UF MUST ser importada mesmo assim, com `cidadesImportadas=false` e `erro` preenchido, sem impedir a importação das demais UFs.

#### Scenario: Relatório de sucesso total
- **WHEN** todas as UFs e municípios são coletados com sucesso
- **THEN** cada entrada do array tem `estadoImportado=true`, `cidadesImportadas=true`, `totalCidades` maior que zero e `erro=null`

#### Scenario: Falha parcial nos municípios de uma UF
- **WHEN** a busca de municípios de uma UF falha e as demais têm sucesso
- **THEN** a entrada dessa UF tem `estadoImportado=true`, `cidadesImportadas=false`, `totalCidades=0` e `erro` preenchido, e as demais UFs têm seus municípios importados normalmente

### Requirement: Persistência entre reinícios
Os dados importados SHALL persistir entre reinícios da aplicação — o schema do banco MUST NOT ser recriado de forma destrutiva na inicialização fora do ambiente de testes.

#### Scenario: Restart preserva dados importados
- **WHEN** a aplicação é reiniciada após uma importação bem-sucedida
- **THEN** `/api/estados` e `/api/cidades` continuam retornando os dados importados
