# Modelo de Banco de Dados — GesKitInfo

Documento de referência do modelo relacional (entidades e relações) para a aplicação **GesKitInfo** (gestão de empréstimo/devolução de equipamentos informáticos no ISPTEC).

> **Fase atual (Tarefa #2):** sem rede/servidor real. Os dados são simulados (mock) na camada `data/repository/`. Este modelo serve como base para as entidades do domínio e para a futura persistência (Room/API).

---

## Visão geral

Perfis:
- **Solicitante**: levanta, consulta, devolve, repassa equipamentos e pode pedir ajuda para devolver.
- **Ajudador**: colega (utilizador) que aceita um pedido de ajuda e devolve o equipamento ao DTI (ou devolve ao solicitante). É um papel contextual (não um perfil separado).
- **Técnico (DTI)**: regista pedidos, recebe devoluções e gere locais.

Fluxo principal: um **Pedido** agrupa **Itens** (equipamentos) e mantém uma **Cadeia de Custódia** (quem deteve o pedido e como o recebeu/repassou). Um item pode ter um **Reporte de Problema**. Um pedido pendente pode ter um **Pedido de Ajuda** para devolução.

---

## Entidades

### 1. `departamentos`
Catálogo de departamentos/unidades do ISPTEC.

| Campo  | Tipo | Restrições | Descrição |
|--------|------|------------|-----------|
| codigo | TEXT | PK         | Sigla (ex.: `EINF`, `DTI`) |
| nome   | TEXT | NOT NULL   | Nome do departamento |

> Nota: na implementação atual pode permanecer como `enum` (`Departamento`).

### 2. `usuarios`
Utilizadores da aplicação (solicitantes e técnicos).

| Campo               | Tipo    | Restrições | Descrição |
|---------------------|---------|------------|-----------|
| id                  | UUID/TEXT | PK       | Identificador (alinhado com Supabase Auth) |
| nome                | TEXT    | NOT NULL   | Nome completo |
| email               | TEXT    | NOT NULL, UNIQUE | Email institucional |
| departamento_codigo | TEXT    | FK -> departamentos.codigo | Departamento do utilizador |
| perfil              | TEXT    | NOT NULL   | `SOLICITANTE` ou `TECNICO`, atribuído pelo servidor |
| google              | BOOLEAN | DEFAULT 0  | Conta vinculada ao Google |

> As credenciais ficam no Supabase Auth; esta tabela não guarda `senha_hash`. O cliente não escolhe o perfil no registo.

### 3. `equipamentos`
Equipamentos do DTI que podem ser emprestados.

| Campo         | Tipo    | Restrições | Descrição |
|---------------|---------|------------|-----------|
| codigo        | TEXT    | PK         | Código do equipamento (ex.: `EQ-1001`) |
| nome          | TEXT    | NOT NULL   | Nome/descrição curta |
| categoria     | TEXT    | NOT NULL   | Ex.: Computador portátil, Projector, Periférico, Cabo, Acessório |
| numero_serie  | TEXT    | NOT NULL   | Número de série |
| icone         | TEXT    | NULL       | Chave do ícone na UI |
| observacoes   | TEXT    | NULL       | Observações (ex.: "Inclui mala de transporte") |
| ativo         | BOOLEAN | DEFAULT 1  | Se o equipamento está ativo no catálogo |

### 4. `pedidos`
Pedido de empréstimo registado pelo técnico.

| Campo               | Tipo     | Restrições | Descrição |
|---------------------|----------|------------|-----------|
| id                  | TEXT     | PK         | Número do pedido (8 dígitos, ex.: `30561842`) |
| status              | TEXT     | NOT NULL   | `AGUARDA`, `PENDENTE`, `DEVOLVIDO`, `REPASSADO`, `ARQUIVADO`, `CANCELADO` |
| criado_em           | DATETIME | NOT NULL   | Data/hora de registo |
| tecnico_id          | UUID/TEXT | FK -> usuarios.id | Técnico que registou |
| prazo_devolucao_em  | DATETIME | NULL       | Prazo para devolução |
| devolvido_em        | DATETIME | NULL       | Data/hora da devolução |
| recebido_por_id     | UUID/TEXT | FK -> usuarios.id, NULL | Técnico que recebeu a devolução |
| cancelado_em        | DATETIME | NULL       | Data/hora do cancelamento |
| sync_pendente       | BOOLEAN  | DEFAULT 0  | Repasse offline pendente de sincronização |

**Estados (resumo):**
- `AGUARDA` — pedido registado, aguarda levantamento no balcão.
- `PENDENTE` — equipamento(s) sob responsabilidade de alguém.
- `DEVOLVIDO` — devolvido ao DTI.
- `REPASSADO` — responsabilidade transferida para novo solicitante.
- `ARQUIVADO` — pedido repassado já devolvido ao DTI.
- `CANCELADO` — cancelado pelo técnico.

> **Etiqueta visual (não é status):** `COM AJUDADOR` — mostrada quando existe uma ajuda de devolução ativa/aceite para o pedido. O `status` do pedido permanece `PENDENTE` até devolução ao DTI. Cor sugerida: texto `#6A5A9A` / fundo `#EEEAF6` (sempre com texto).

### 5. `pedido_itens`
Itens (equipamentos) que compõem um pedido.

| Campo              | Tipo    | Restrições | Descrição |
|--------------------|---------|------------|-----------|
| id                 | INTEGER | PK         | Identificador |
| pedido_id          | TEXT    | FK -> pedidos.id, NOT NULL | Pedido |
| equipamento_codigo | TEXT    | FK -> equipamentos.codigo, NOT NULL | Equipamento |

- UNIQUE(`pedido_id`, `equipamento_codigo`)

### 6. `problemas_reporte`
Problema reportado sobre um item de um pedido.

| Campo            | Tipo     | Restrições | Descrição |
|------------------|----------|------------|-----------|
| id               | INTEGER  | PK         | Identificador |
| pedido_item_id   | INTEGER  | FK -> pedido_itens.id, NOT NULL, UNIQUE | Item reportado (0..1 por item) |
| tipo             | TEXT     | NOT NULL   | Tipo do problema |
| descricao        | TEXT     | NOT NULL   | Descrição (mín. 10 caracteres na UI) |
| reportado_por_id | UUID/TEXT | FK -> usuarios.id | Quem reportou |
| reportado_em     | DATETIME | NOT NULL   | Data/hora do reporte |

**Tipos de problema:** Dano físico, Não liga, Ecrã danificado, Bateria fraca, Peça ou acessório em falta, Outro.

### 7. `custodia`
Cadeia de responsabilidade (histórico de quem deteve o pedido).

| Campo               | Tipo     | Restrições | Descrição |
|---------------------|----------|------------|-----------|
| id                  | INTEGER  | PK         | Identificador |
| pedido_id           | TEXT     | FK -> pedidos.id, NOT NULL | Pedido |
| usuario_id          | UUID/TEXT | FK -> usuarios.id, NULL | Utilizador (referência) |
| nome                | TEXT     | NOT NULL   | Nome (snapshot no momento) |
| departamento_codigo | TEXT     | NOT NULL   | Departamento (snapshot) |
| data_hora           | DATETIME | NOT NULL   | Quando recebeu/assumiu |
| via                 | TEXT     | NOT NULL   | Como recebeu |
| ordem               | INTEGER  | NOT NULL   | Posição na cadeia (1 = primeiro levantamento) |

**Valores de `via`:**
- `LEVANTAMENTO_BALCAO` — "Levantamento no balcão do DTI"
- `REPASS_ONLINE` — "Repasse online"
- `REPASS_OFFLINE` — "Repasse offline (WiFi Direct)"

> O responsável actual é a última entrada da cadeia (`MAX(ordem)`). O repasse muda a custódia; a ajuda para devolver **não transfere responsabilidade** (o solicitante continua responsável até devolução ao DTI).

### 8. `ajudas_devolucao`
Pedido de ajuda para devolver um pedido PENDENTE (solicitante pede a um colega).

| Campo                  | Tipo     | Restrições | Descrição |
|------------------------|----------|------------|-----------|
| id                     | INTEGER  | PK         | Identificador |
| pedido_id              | TEXT     | FK -> pedidos.id, NOT NULL | Pedido alvo |
| solicitante_id         | UUID/TEXT | FK -> usuarios.id, NOT NULL | Quem pediu ajuda (responsável) |
| ajudador_id            | UUID/TEXT | FK -> usuarios.id, NOT NULL | Colega escolhido para ajudar |
| status                 | TEXT     | NOT NULL   | Estado da ajuda |
| metodo                 | TEXT     | NOT NULL   | `ONLINE` ou `OFFLINE` |
| criado_em              | DATETIME | NOT NULL   | Pedido enviado |
| aceite_em              | DATETIME | NULL       | Aceite pelo ajudador |
| entregue_ao_ajudador_em| DATETIME | NULL       | Equipamentos entregues ao ajudador |
| concluido_em           | DATETIME | NULL       | Conclusão (DTI ou devolvido ao solicitante) |
| cancelado_em           | DATETIME | NULL       | Cancelado antes da aceitação |
| recusa_em              | DATETIME | NULL       | Recusado pelo ajudador |

**Status de `ajudas_devolucao`:**
- `AGUARDANDO` — enviado, à espera de resposta do ajudador.
- `ACEITE` — ajudador aceitou (ajuda em curso).
- `RECUSADO` — ajudador recusou.
- `CANCELADO` — solicitante cancelou antes da aceitação.
- `DEVOLVIDO_DTI` — ajudador devolveu ao DTI em nome do solicitante.
- `DEVOLVIDO_SOLICITANTE` — ajudador não conseguiu devolver e devolveu ao solicitante.

**Regras de negócio (importantes):**
- Só pode existir **uma ajuda ativa** por pedido (ex.: `AGUARDANDO` ou `ACEITE`). Se já existir, botão "Pedir ajuda" fica desactivado com "Já tem um ajudador neste pedido".
- O ajudador não vê a opção "Pedir ajuda" para esse pedido (ele é o ajudador).
- A ajuda **não transfere responsabilidade**: o solicitante continua responsável até devolução ao DTI.
- O pedido mantém `status = PENDENTE` durante a ajuda.

### 9. `ajuda_eventos`
Linha do tempo / eventos de acompanhamento da ajuda.

| Campo      | Tipo     | Restrições | Descrição |
|------------|----------|------------|-----------|
| id         | INTEGER  | PK         | Identificador |
| ajuda_id   | INTEGER  | FK -> ajudas_devolucao.id, NOT NULL | Ajuda |
| tipo       | TEXT     | NOT NULL   | Tipo de evento |
| data_hora  | DATETIME | NOT NULL   | Quando ocorreu |
| ator_id    | UUID/TEXT | FK -> usuarios.id, NULL | Quem originou o evento |
| descricao  | TEXT     | NULL       | Texto opcional |

**Tipos de evento:** `PEDIDO_ENVIADO`, `ACEITE`, `ENTREGUE_AO_AJUDADOR`, `DEVOLVIDO_AO_DTI`, `DEVOLVIDO_AO_SOLICITANTE`, `RECUSADO`, `CANCELADO`.

### 10. `locais` (gestão do técnico/DTI)
Locais registados para validação de presença (GPS/Wi‑Fi).

| Campo         | Tipo     | Restrições | Descrição |
|---------------|----------|------------|-----------|
| id            | TEXT     | PK         | Identificador |
| nome          | TEXT     | NOT NULL   | Nome do local |
| tipo          | TEXT     | NOT NULL   | `GPS` ou `WIFI` |
| latitude      | REAL     | NULL       | Latitude (GPS) |
| longitude     | REAL     | NULL       | Longitude (GPS) |
| raio_m        | REAL     | NULL       | Raio em metros (GPS) |
| criado_por_id | UUID/TEXT | FK -> usuarios.id | Técnico que registou |
| criado_em     | DATETIME | NOT NULL   | Data/hora |
| is_dti        | BOOLEAN  | DEFAULT 0  | Se é o local do balcão DTI |

### 11. `local_ssids` (apenas para locais tipo WIFI)
Lista de redes Wi‑Fi associadas a um local.

| Campo    | Tipo    | Restrições | Descrição |
|----------|---------|------------|-----------|
| id       | INTEGER | PK         | Identificador |
| local_id | TEXT    | FK -> locais.id, NOT NULL | Local |
| ssid     | TEXT    | NOT NULL   | Nome da rede Wi‑Fi (SSID) |

- UNIQUE(`local_id`, `ssid`)

---

## Relações (cardinalidade)

- `departamentos 1 --- N usuarios`
- `usuarios (tecnico) 1 --- N pedidos` (registou)
- `usuarios 1 --- N pedidos` (recebido_por, opcional)
- `pedidos 1 --- N pedido_itens`
- `equipamentos 1 --- N pedido_itens`
- `pedidos 1 --- N custodia` (cadeia de responsabilidade)
- `usuarios 1 --- N custodia`
- `pedido_itens 1 --- 0..1 problemas_reporte`
- `usuarios 1 --- N problemas_reporte` (reportado_por)
- `pedidos 1 --- N ajudas_devolucao` (histórico; na prática só 1 ativa)
- `usuarios (solicitante) 1 --- N ajudas_devolucao`
- `usuarios (ajudador) 1 --- N ajudas_devolucao`
- `ajudas_devolucao 1 --- N ajuda_eventos`
- `usuarios 1 --- N locais` (criado_por)
- `locais 1 --- N local_ssids`

---

## Enums (referência)

- **Perfil:** `SOLICITANTE`, `TECNICO`
- **PedidoStatus:** `AGUARDA`, `PENDENTE`, `DEVOLVIDO`, `REPASSADO`, `ARQUIVADO`, `CANCELADO`
- **ViaCustodia:** `LEVANTAMENTO_BALCAO`, `REPASS_ONLINE`, `REPASS_OFFLINE`
- **AjudaStatus:** `AGUARDANDO`, `ACEITE`, `RECUSADO`, `CANCELADO`, `DEVOLVIDO_DTI`, `DEVOLVIDO_SOLICITANTE`
- **AjudaMetodo:** `ONLINE`, `OFFLINE`
- **AjudaEventoTipo:** `PEDIDO_ENVIADO`, `ACEITE`, `ENTREGUE_AO_AJUDADOR`, `DEVOLVIDO_AO_DTI`, `DEVOLVIDO_AO_SOLICITANTE`, `RECUSADO`, `CANCELADO`
- **TipoLocal:** `GPS`, `WIFI`
- **TipoProblema:** `DANO_FISICO`, `NAO_LIGA`, `ECRA_DANIFICADO`, `BATERIA_FRACA`, `PECA_ACESSORIO_EM_FALTA`, `OUTRO`

---

## Mapeamento para a app (fase atual)

- **Camada:** `data/model/` (entidades) e `data/repository/` (mocks em memória).
- **Solicitante (Dário):** `usuarios`, `equipamentos`, `pedidos`, `pedido_itens`, `custodia`, `problemas_reporte`, `ajudas_devolucao`, `ajuda_eventos`.
- **Técnico (Paulo):** `pedidos` (registo/receção), `equipamentos`, `locais`/`local_ssids`; ao receber devolução feita por ajudador, mostrar "Devolvido por [Ajudador] em nome de [Solicitante]".
- **Navegação solicitante (a atualizar):** `Meus pedidos | Levantar | Repasses e ajudas | Perfil`.

### Notas de UI relacionadas ao modelo
- Pedido com ajuda ativa/aceite mostra etiqueta **`COM AJUDADOR`** (texto `#6A5A9A`, fundo `#EEEAF6`), mantendo status `PENDENTE`.
- Detalhe do pedido ganha ação **"Pedir ajuda para devolver"** (apenas PENDENTE, sem ajuda ativa) e **linha do tempo** da ajuda.
- "Repasses e ajudas" lista transferências e ajudas em curso (ex.: "A ajudar [nome]").

---

## Glossário

- **SSID (Service Set Identifier):** nome público de uma rede Wi‑Fi (ex.: `ISPTEC-Biblioteca`, `eduroam`). Usado para identificar/validar um local por Wi‑Fi: se o dispositivo deteta um SSID registado, considera-se que está nesse local.
- **Custódia / cadeia de responsabilidade:** histórico ordenado de quem ficou responsável pelo pedido/equipamentos e por que via (levantamento no balcão ou repasse).
- **Ajuda para devolver:** fluxo em que o solicitante pede a um colega para devolver ao DTI em seu nome. O ajudador recebe os equipamentos, mas a **responsabilidade legal do pedido continua do solicitante** até a devolução ao DTI.
- **Mock:** dados fictícios codificados no código, usados para simular o servidor nesta fase (sem rede).
