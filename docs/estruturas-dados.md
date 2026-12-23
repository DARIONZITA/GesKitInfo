# Estruturas de Dados Mantidas pelo Cliente e pelo Servidor

> **Versão final prevista no enunciado (`docs/enunciado.txt`).** O GesKitInfo é uma aplicação móvel distribuída: um **servidor central** (aplicação Kotlin/Spring Boot autónoma, acessível pela Internet) mantém o estado global do sistema e um **cliente Android** mantém estado local de sessão, interface, comunicação WiFi Direct e dados em cache/offline.
>
> Na Tarefa #2 estas estruturas são simuladas com dados *mock* em `data/mock/MockData.kt`; o modelo relacional de referência está em `docs/modelo-banco-de-dados.md`.

## 1. Arquitetura de dados (visão geral)

```
[ Cliente Android ]  <-- Internet (4G/Wi-Fi): F1-F8, sessão, notificações -->  [ Servidor Central ]
        |                                                                          |
        |-- WiFi Direct / Bluetooth (F5 repasse, ajuda, beacons BLE simulados) --|
        |-- GPS / SSIDs Wi-Fi detectados (F4 lembretes por localização) ---------|
```

- O **servidor** é a fonte de verdade: utilizadores, sessões, equipamentos, pedidos, locais globais, notificações e histórico/auditoria.
- O **cliente** mantém: ID de sessão, estado da UI, rascunhos de formulários, cópia/cache de dados para apresentação, estado de localização detetada e fila de operações offline (WiFi Direct) por sincronizar.

---

## 2. Estruturas mantidas pelo Servidor (estado global)

### 2.1 Utilizadores (`usuarios`)
Contas criadas em F1 (registo) e autenticadas em F2 (login).

| Campo | Tipo | Descrição |
|---|---|---|
| `id` | UUID (texto) | Identificador único, alinhado com Supabase Auth |
| `nome` / `email` | String | Nome e **email institucional** (nome de utilizador, único) |
| `departamento_codigo` | FK | Área de afetação (`Departamento`: EINF, EELE, DTI, …) |
| `perfil` | Enum | `SOLICITANTE` ou `TECNICO_DTI`, **atribuído pelo servidor** |
| `google` | Boolean | Conta vinculada ao Google Credential Manager |

> As credenciais ficam no **Supabase Auth**; a tabela da aplicação não guarda `senha_hash`.

**Regras do enunciado:** garantir unicidade do email no registo; validar credenciais no login; só utilizadores com sessão válida executam F2–F8. O perfil é **atribuído pelo servidor** — o cliente nunca escolhe `TECNICO`; esse perfil só é definido por admin/configuração e pode emprestar em seu próprio nome se o servidor permitir.

### 2.2 Sessões (`sessoes`)
Criadas no login e encerradas no logout (F2).

| Campo | Tipo | Descrição |
|---|---|---|
| `id` | String/UUID | **ID de sessão** gerado pelo servidor e devolvido ao cliente |
| `usuario_id` | FK | Utilizador associado |
| `criado_em` | DateTime | Início da sessão |
| `encerrado_em` | DateTime? | Fim da sessão (logout) |
| `ultimo_acesso_em` | DateTime | Atividade recente |

Todas as operações F3–F8 são autorizadas apenas com um `id` de sessão válido. O cliente guarda esse ID; o servidor mantém o registo interno de associação sessão ↔ utilizador.

### 2.3 Departamentos (`departamentos`)
Catálogo de unidades do ISPTEC (`codigo`, `nome`), usado no registo, nos pedidos e na cadeia de responsabilidade.

### 2.4 Equipamentos (`equipamentos`)
Catálogo gerido pelo DTI.

| Campo | Tipo | Descrição |
|---|---|---|
| `codigo` | String (PK) | Código lido no equipamento (numérico ou QR) — ex.: `EQ-1001` |
| `nome` / `categoria` / `numero_serie` | String | Dados de identificação |
| `observacoes` | String? | Notas (ex.: inclui mala/cabo) |
| `ativo` | Boolean | Disponibilidade no catálogo |

### 2.5 Pedidos (`pedidos`)
Registo central do empréstimo (F3/F6/F7). Criado pelo técnico, levantado pelo solicitante, devolvido ao DTI ou repassado.

| Campo | Tipo | Descrição |
|---|---|---|
| `id` | String (PK) | **Código do pedido** gerado no registo (8 dígitos; lido por número ou QR) |
| `status` | Enum | `AGUARDA` (registado, aguarda levantamento), `PENDENTE` (alguém é responsável), `DEVOLVIDO`, `REPASSADO`, `ARQUIVADO`, `CANCELADO` |
| `criado_em` / `registado_em` | DateTime | Registo pelo técnico |
| `tecnico_id` | FK | Técnico que registou e entregou |
| `solicitante_id` | FK | Funcionário a quem se destina (pode ser o próprio técnico) |
| `responsavel_atual_id` | FK | Quem detém a responsabilidade neste momento (muda no repasse) |
| `levantado_em` | DateTime? | Confirmação do levantamento pelo solicitante — marca o início da responsabilidade |
| `prazo_devolucao_em` | DateTime | Data/hora limite de devolução (base dos lembretes F4) |
| `estado_entrega` | Enum | `NORMAL` ou `ATRASADA` (usado pelo técnico ao receber e nos lembretes) |
| `devolvido_em` / `recebido_por_id` | DateTime?/FK? | Devolução ao DTI e técnico que recebeu |
| `repassado_em` | DateTime? | Data/hora do repasse (quando aplicável) |
| `cancelado_em` | DateTime? | Cancelamento (antes do levantamento/confirmação) |
| `local_devolucao_id` | FK | Local DTI onde deve ser devolvido |
| `observacao` | String? | Notas do pedido |
| `sync_pendente` | Boolean | Repasse/offline pendente de sincronização com o servidor |

**Estados segundo o enunciado:** `PENDENTE` = solicitante responsável; `DEVOLVIDO` = devolvido ao DTI; `REPASSADO` = responsabilidade transferida para outro funcionário; `ARQUIVADO` = pedido repassado já devolvido ao DTI. `AGUARDA`/`CANCELADO` representam as fases antes do levantamento/cancelamento.

### 2.6 Itens do pedido (`pedido_itens`) e problemas (`problemas_reporte`)
- `pedido_itens`: associação `pedido_id` ↔ `equipamento_codigo` (um pedido contém vários equipamentos).
- `problemas_reporte`: `pedido_item_id`, `tipo`, `descricao`, `reportado_por_id`, `reportado_em`.
  - O solicitante pode reportar problema ao ver detalhes de cada equipamento (levantamento) e o técnico pode reportar ao receber a devolução.
  - Tipos: Dano físico, Não liga, Ecrã danificado, Bateria fraca, Peça/acessório em falta, Outro.

### 2.7 Cadeia de responsabilidade (`custodia`)
Histórico ordenado de quem deteve o pedido e como o recebeu.

| Campo | Tipo | Descrição |
|---|---|---|
| `pedido_id` | FK | Pedido |
| `usuario_id` / `nome` / `departamento_codigo` | FK + snapshot | Quem assumiu (nome e departamento no momento) |
| `data_hora` | DateTime | Quando recebeu/assumiu |
| `via` | Enum | `LEVANTAMENTO_BALCAO`, `REPASS_ONLINE`, `REPASS_OFFLINE` |
| `ordem` | Integer | Posição na cadeia (1 = primeiro levantamento) |

Serve para o técnico ver o solicitante atual após repasse e para mostrar a cadeia no detalhe do pedido.

### 2.8 Repasses (`repasses`)
Registo da operação F5 — **transfere a responsabilidade** de devolução.

| Campo | Tipo | Descrição |
|---|---|---|
| `id` / `pedido_id` | PK/FK | Identificador e pedido alvo |
| `passante_id` | FK | Solicitante original que passa a responsabilidade |
| `novo_solicitante_id` | FK | Funcionário que levanta/recebe e passa a ser responsável |
| `estado` | Enum | `PENDENTE_CONFIRMACAO`, `CONFIRMADO`, `RECUSADO`, `CANCELADO` |
| `modo` | Enum | `ONLINE` (servidor central) ou `OFFLINE` (WiFi Direct/Bluetooth) |
| `codigo_repasse` | String | Código vinculado ao pedido, lido pelo novo solicitante |
| `criado_em` / `confirmado_em` | DateTime? | Geração do código e confirmação do levantamento |
| `local_id` / `local_snapshot` | FK/String | Local associado à operação |
| `sync_pendente` | Boolean | Necessário quando gerado offline |

Regras do enunciado: o passante gera o código (com data/hora/local), o novo solicitante lê o código e confirma que os equipamentos correspondem; **ambos podem cancelar até à confirmação**. Após confirmação, o pedido passa a `REPASSADO` e o técnico vê o novo solicitante como responsável.

### 2.9 Ajudas para devolução (`ajudas_devolucao`, `ajuda_eventos`)
Funcionalidade avançada de *roteamento de retransmissão*: **não transfere responsabilidade** — o solicitante continua responsável até devolução ao DTI.

| Campo | Tipo | Descrição |
|---|---|---|
| `id` / `pedido_id` | PK/FK | Ajuda e pedido alvo |
| `solicitante_id` | FK | Dono da responsabilidade |
| `ajudador_id` | FK | Colega que aceita ajudar |
| `status` | Enum | `AGUARDANDO`, `ACEITE`, `RECUSADO`, `CANCELADO`, `DEVOLVIDO_DTI`, `DEVOLVIDO_SOLICITANTE` |
| `metodo` | Enum | `ONLINE` ou `OFFLINE` |
| `criado_em` / `aceite_em` / `concluido_em` | DateTime? | Marcas temporais da ajuda |

`ajuda_eventos` guarda a linha do tempo (`PEDIDO_ENVIADO`, `ACEITE`, `ENTREGUE_AO_AJUDADOR`, `DEVOLVIDO_AO_DTI`, `DEVOLVIDO_AO_SOLICITANTE`, `RECUSADO`, `CANCELADO`). Limite: **um ajudador ativo por pedido**; o ajudador só pode devolver ao DTI ou ao solicitante, nunca pedir ajuda. Etiqueta visual `COM AJUDADOR` (não é um `status` do pedido).

### 2.10 Locais globais (`locais`, `local_ssids/ids`)
Lista global mantida pelo servidor e partilhada por todos os clientes (F8).

| Campo | Tipo | Descrição |
|---|---|---|
| `id` / `nome` | String | Identificador e nome legível (área do ISPTEC) |
| `tipo` | Enum | `GPS` ou `WIFI` |
| `latitude` / `longitude` / `raio_m` | Real? | Tupla GPS: círculo de raio `m` metros |
| `ssids`/`ids_wifi` | List<String> | SSIDs de roteadores ou **identificadores de beacon BLE** (simulados como nós WiFi Direct no testbed) |
| `is_dti` | Boolean | Local do balcão do DTI (levantamento/devolução) |
| `criado_por_id` / `criado_em` | FK/DateTime | Técnico que registou |

Técnicos podem inserir/excluir locais (inclusive criados por outros técnicos); a localização do DTI é usada para validar presença no levantamento/devolução e para os lembretes F4.

### 2.11 Notificações e lembretes (`notificacoes`)
O servidor (ou o cliente, com base nas regras) gera avisos quando o utilizador está na instituição e tem devolução pendente; se estiver **atrasado**, notifica periodicamente em qualquer local, por notificações e **email**, incluindo email ao DTI com os detalhes do pedido.

| Campo | Tipo | Descrição |
|---|---|---|
| `id` / `destinatario_id` | PK/FK | Utilizador alvo |
| `pedido_id` | FK? | Pedido relacionado |
| `titulo` / `texto` | String | Conteúdo |
| `tipo` | Enum | `LEMBRETE_LOCAL`, `ATRASO`, `REPASSE`, `AJUDA`, `SISTEMA` |
| `quando` / `lida` | DateTime/Boolean | Momento e estado de leitura |

### 2.12 Auditoria/segurança (versão final/avançada)
O enunciado pede comunicação segura (contra espionar, modificar, suprimir ou introduzir pacotes) e **não-repúdio** de pedido, levantamento, repasse e ajuda. O servidor deve manter registos de eventos com autor, timestamp e evidência (assinatura/registo de entrega), além dos controlos de sessão e permissões por perfil.

---

## 3. Estruturas mantidas pelo Cliente (app Android)

### 3.1 Sessão local e credenciais
- `id_sessao` recebido do servidor no login; enviado nas chamadas F3–F8.
- Perfil do utilizador (`SOLICITANTE`/`TECNICO`) e dados basicamente cacheados (nome, departamento).
- Estado de login/out e flag de conta Google (Credential Manager).

### 3.2 Estado de UI (ViewModel/UiState)
Estado observado pela UI Compose, por ecrã (exemplos do projeto atual):

| Ecrã | Estado |
|---|---|
| Login | `LoginUiState` (credenciais, visibilidade da palavra-passe, `perfil`, erro/carregamento) — seletor apenas demo; o servidor ignora o perfil enviado pelo cliente |
| Meus pedidos | `RequestsUiState` (filtro, pedido/equipamento selecionado, problemas reportados, notificações, pedido em devolução) |
| Levantar | `PickupUiState` (passo: ler código → rever → sucesso; código lido, permissão de câmara) |
| Repasses/Ajudas | Estado local do fluxo (pedido/colega escolhido, modo online/offline, aguardar, ativo, timeline) |
| Técnico | `TecnicoNovoPedidoUiState`, `TecnicoReceberUiState`, `LocaisUiState`, `TecnicoPerfilUiState` (rascunhos e passos) |

Navegação: rota atual (`login`/`main`/`tecnico` no `NavHost`) e separador selecionado (`rememberSaveable` na shell).

### 3.3 Cache/réplica local de dados
Para apresentar informação sem esperar pela rede e suportar operação offline, o cliente mantém cópia local de:
- pedidos do utilizador (filtros e detalhe), equipamentos e problemas associados;
- locais recebidos do servidor (GPS/Wi-Fi) — necessários para detetar presença na instituição;
- notificações e estado de leitura;
- lista de colegas/responsáveis e cadeia de custódia já consultada.

Na T2 esta réplica é `MockData` em memória; na versão final seria persistida (ex.: Room/DataStore) e sincronizada com o servidor.

### 3.4 Estado de localização e deteção
- Coordenadas GPS atuais, comparação com `latitude/longitude/raio_m` dos locais.
- SSIDs/BSSIDs detetados e identificadores de beacon BLE recebidos (WiFi Direct no testbed Termite).
- Resultado: “estou num local registado pelo DTI?” → usado para F4 e para validar operações presenciais.

### 3.5 Estado de comunicação WiFi Direct / Bluetooth (offline)
- Dispositivos pares descobertos/emparelhados e conexão ativa.
- Códigos de repasse/ajuda trocados (`codigo_repasse`, código de retorno), com data/hora e local.
- **Fila de operações pendentes** (`sync_pendente`): repasses/ajudas confirmados offline, a enviar ao servidor quando a rede infraestrutural (4G/Wi-Fi) voltar; inclui resolução de conflitos/replicação de estado.

### 3.6 Estado transitório de dispositivo
- Permissões: câmara (CameraX — preview na T2, leitura de QR real na versão final), localização, notificações, WiFi Direct/Bluetooth.
- Código manual de 8 dígitos e formatação visual; leitura de QR.
- Indicadores: loading, toasts, diálogos de confirmação/cancelamento, banner “modo offline / a sincronizar”.
- Rascunhos de formulários (equipamentos selecionados, motivo de problema/ajuda, descrição).

---

## 4. Responsabilidades resumidas

| Dados | Servidor (autoridade) | Cliente (local) |
|---|---|---|
| Contas, unicidade do email, Google | Valida e cria | Credenciais/rascunho + ID de sessão |
| Sessões | Gera/valida/encerra ID de sessão | Guarda e envia o ID |
| Pedidos/equipamentos/problemas | Persiste estado e transições | Cache + UI + rascunhos; envia alterações |
| Repasse (F5) | Media modo online, consolida offline | Gera/lê código, confirma, fila offline |
| Ajuda para devolver | Histórico e eventos | Estado do fluxo e timeline local |
| Locais (GPS/Wi-Fi/BLE) | Lista global, partilhada | Cópia para detetar presença |
| Lembretes (F4) | Regras de atraso/email ao DTI | Notificações locais por localização |
| Auditoria/não-repúdio | Registos com autor/tempo/evidência | Evidênciaslocais enviadas para consolidação |

> **Nota de fase:** a implementação atual (Tarefa #2) cobre apenas GUI + navegação com `MockData` e estado Compose. As estruturas acima descrevem a **versão final** do enunciado, servindo de guia para as fases seguintes (comunicação com servidor, WiFi Direct e funcionalidades avançadas).
