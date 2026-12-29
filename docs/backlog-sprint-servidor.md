# Backlog do Sprint — Comunicação com o Servidor (Etapa 3)

## 1. Objetivo
Implementar o **servidor central** e estender a aplicação móvel para **comunicar com o servidor**, substituindo progressivamente os dados mock por dados reais.

Fonte (enunciado): `docs/enunciado.txt`, secção **4. Etapas de Desenvolvimento**:
> “3. Comunicação com o servidor: implemente o servidor central e estenda a aplicação móvel para se comunicar com o servidor.”

Data de preparação: 2026-12-23.

## 2. Contexto / base já existente
- GUI T2 (Compose) concluída para solicitante e técnico, com navegação e dados mock (`app/src/main/java/ao/co/isptec/aplm/geskitinfo/data/mock/MockData.kt`).
- Arquitetura alvo definida: `docs/arquitetura-cliente-servidor.md`  
  **Android Kotlin/Jetpack Compose (MVVM)** + **Spring Boot em Kotlin** + **Supabase (Auth/Postgres)**, comunicação **REST/JSON**.
- Modelo de dados: `docs/modelo-entidade-relacional.md`, `docs/modelo-banco-de-dados.md`, `docs/estruturas-dados.md`.
- Protocolos definidos: `docs/protocolos/01-registo-utilizador.md` … `05-levantamento-equipamentos.md`.
- Decisões já tomadas:
  - servidor atribui o perfil (cliente não escolhe perfil no registo real);
  - autenticação por sessão (`X-Session-Id`), sessão exclusiva;
  - IDs de utilizador UUID/texto (alinhados com Supabase Auth);
  - sem `senha_hash` na BD da app (credenciais no Supabase Auth);
  - comprovativo do técnico por polling (`GET /api/pedidos/{id}/comprovativo`).

## 3. Definição de Pronto (DoD)
Uma tarefa só está concluída quando:
- [ ] código implementado e revisto (PR/merge aprovado);
- [ ] compila (`./gradlew :app:compileDebugKotlin` no Android; `./gradlew build`/`mvn test` no servidor);
- [ ] endpoint/documentação atualizada em `docs/protocolos/` quando o contrato mudar;
- [ ] erros tratados (mensagens claras na UI, códigos HTTP corretos no servidor);
- [ ] testado manualmente no fluxo principal (cenário sucesso + 1 cenário de erro);
- [ ] sem credenciais/segredos hardcoded no repositório (usar `.env`/variáveis de ambiente).

## 4. Equipa (3 pessoas)
| Pessoa | Foco principal | Responsabilidade |
|---|---|---|
| **Pessoa 1 (Backend — Fundação/Auth)** | Servidor Spring Boot + Supabase + segurança | Criar base do servidor, BD, autenticação/sessão e infraestrutura comum. |
| **Pessoa 2 (Backend — Domínio GesKitInfo)** | Endpoints de negócio | Implementar pedidos, levantamento, devolução, locais e regras de negócio no servidor. |
| **Pessoa 3 (Android — Integração)** | Cliente Android + rede | Implementar camada de rede/armazenamento de sessão e ligar ecrãs Compose ao servidor. |

> Os nomes podem ser ajustados (3) conforme a organização do grupo.

## 5. Backlog por pessoa

### 5.1 Pessoa 1 — Backend (Fundação & Autenticação)
| ID | P | Tarefa | Detalhe / entrega | Dependência | Est. |
|---|---:|---|---|---|---:|
| B1-01 | P0 | Criar projeto servidor Spring Boot (Kotlin) | Pasta `server/` (ou repo separado, conforme decisão), Gradle/Maven, Java/Kotlin config, estrutura `controller/service/repository/dto`. | — | M |
| B1-02 | P0 | Configurar ligação ao Supabase/Postgres | Variáveis de ambiente (`SUPABASE_URL`, `SUPABASE_*_KEY`, `DB_*`), cliente/driver, perfil `local`/`dev`. Sem segredos no git. | B1-01 | M |
| B1-03 | P0 | Criar esquema da BD (migrações) | Tabelas base: `departamentos`, `usuarios`, `sessoes` (e as necessárias ao domínio) alinhadas com `docs/modelo-banco-de-dados.md`. Migração Flyway/Liquibase. | B1-02 | M |
| B1-04 | P0 | Implementar `POST /api/auth/registar` | Conforme `docs/protocolos/01-registo-utilizador.md`. Validar campos, email único, criar utilizador no Supabase Auth + registo em `usuarios`; perfil atribuído pelo servidor. | B1-03 | M |
| B1-05 | P0 | Implementar `POST /api/auth/login` | Conforme `docs/protocolos/02-login.md`. Validar credenciais no Supabase Auth, criar sessão exclusiva, devolver `sessionId` + dados do utilizador. | B1-03 | M |
| B1-06 | P0 | Implementar `POST /api/auth/logout` | Conforme `docs/protocolos/03-logout.md`. Invalidar sessão (`X-Session-Id`); idempotente/erro tratado. | B1-05 | S |
| B1-07 | P0 | Middleware de autenticação/sessão | Intercetor/filtro que valida `X-Session-Id`, injeta utilizador autenticado; respostas 401/403 padronizadas. | B1-05 | M |
| B1-08 | P1 | Tratamento global de erros + CORS + logging | `@ControllerAdvice` com formato de erro JSON (`erro`, `mensagem`), CORS para dev, logs básicos de pedidos. | B1-01 | S |
| B1-09 | P1 | Seed de dados de desenvolvimento | Script/dados iniciais: departamentos, técnico, solicitante, equipamentos, local DTI (para demo). | B1-03 | S |
| B1-10 | P1 | README de execução do servidor | Como configurar `.env`, correr localmente, endpoints disponíveis, exemplos curl/Postman. | B1-06 | S |

### 5.2 Pessoa 2 — Backend (Domínio GesKitInfo)
| ID | P | Tarefa | Detalhe / entrega | Dependência | Est. |
|---|---:|---|---|---|---:|
| B2-01 | P0 | Modelos/DTOs/repositórios do domínio | Entidades/DTOs para utilizador, local, equipamento, pedido, pedido_item, problema; mapeamento alinhado com docs. | B1-03 | M |
| B2-02 | P0 | `GET /api/utilizadores?perfil=SOLICITANTE` | Lista solicitantes para seleção no registo de pedido (protocolo 04). Protegido por sessão; só técnico. | B1-07, B2-01 | S |
| B2-03 | P0 | `GET /api/locais` | Lista locais registados (protocolo 04 / F8). Protegido por sessão. | B1-07, B2-01 | S |
| B2-04 | P0 | `POST /api/pedidos` (registar pedido) | Conforme `docs/protocolos/04-registo-pedido-equipamentos.md`. Técnico autenticado, valida solicitante/equipamentos/local, cria pedido `AGUARDA`, devolve QR/código. | B1-07, B2-01 | L |
| B2-05 | P0 | `GET /api/pedidos` e `GET /api/pedidos/{id}` | Listagem/detalhe para solicitante e técnico (F6/F7), com filtros por estado/perfil. | B1-07, B2-01 | M |
| B2-06 | P0 | `GET /api/pedidos/{id}/comprovativo` (polling) | Suporte ao comprovativo do técnico quando pedido sai de `AGUARDA` (protocolo 04). | B2-04 | S |
| B2-07 | P0 | `POST /api/levantamentos/validar` e `/confirmar` | Conforme `docs/protocolos/05-levantamento-equipamentos.md`. Valida código/QR, posse (403 `NAO_E_SOLICITANTE`), confirma levantamento, regista responsável. | B1-07, B2-04 | L |
| B2-08 | P1 | Endpoints de devolução/receção | Registar devolução (solicitante) e confirmar receção (técnico), atualizando estado para `DEVOLVIDO`. | B2-07 | M |
| B2-09 | P1 | Endpoints de locais (F8) | `POST/GET /api/locais` (+ detalhe) para técnico registar local GPS/Wi‑Fi e listar. | B1-07, B2-01 | M |
| B2-10 | P1 | Regras de estado e validações | Transições válidas (`AGUARDA→PENDENTE→DEVOLVIDO/REPASSADO/ARQUIVADO/CANCELADO`), mensagens de erro, testes unitários das regras. | B2-04 | M |

### 5.3 Pessoa 3 — Android (Integração com o Servidor)
| ID | P | Tarefa | Detalhe / entrega | Dependência | Est. |
|---|---:|---|---|---|---:|
| A3-01 | P0 | Adicionar camada de rede | Retrofit (ou Ktor) + kotlinx.serialization/Gson/Moshi, `ApiClient`, `BASE_URL` configurável (`BuildConfig`), logging em debug. | B1-01 | M |
| A3-02 | P0 | Armazenamento de sessão | Guardar/ler/limpar `sessionId` e dados mínimos do utilizador (DataStore; EncryptedSharedPreferences opcional). Sem guardar palavra-passe. | A3-01 | S |
| A3-03 | P0 | AuthRepository + DTOs auth | Implementar chamadas de registo/login/logout; mapear erros (`EMAIL_JA_EXISTE`, credenciais inválidas, sem rede). | B1-04,B1-05,B1-06 | M |
| A3-04 | P0 | Ligar Login/Signup/Logout ao servidor | Substituir comportamento mock: login real, registo real, logout chama servidor e limpa sessão; manter UX/loading/toast. | A3-03 | M |
| A3-05 | P0 | Intercetor `X-Session-Id` + tratamento 401 | Adicionar header de sessão automaticamente; em 401 limpar sessão e navegar para login. | A3-02 | S |
| A3-06 | P1 | Repositório remoto de pedidos/locais | Endpoints de listar/registar pedido, detalhe, locais, utilizadores; modelos DTO ↔ UI. | B2-02..B2-06 | M |
| A3-07 | P1 | Integrar ecrãs do técnico ao servidor | Novo pedido, pedidos, locais, perfil: carregar/enviar dados reais (manter mock apenas como fallback de dev). | A3-06 | L |
| A3-08 | P1 | Integrar ecrãs do solicitante ao servidor | Meus pedidos, levantamento, devolução: usar API real; polling do comprovativo quando aplicável. | A3-06 | L |
| A3-09 | P1 | Estados de UI (loading/erro/vazio/offline) | Padronizar `UiState` com loading/erro/retry; mensagens para sem rede/timeout/401/403. | A3-04 | M |
| A3-10 | P1 | Testes manuais + atualização de docs | Roteiro de teste end-to-end (registo→login→pedido→levantamento), atualizar `docs/notas-relatorio.md` com estado real da Etapa 3. | A3-07,A3-08 | S |

## 6. Plano de integração (ordem sugerida)
1. **Semana/dia 1 — Fundação (paralelo):** B1-01..B1-03, A3-01..A3-02.
2. **Semana/dia 2 — Auth ponta-a-ponta:** B1-04..B1-07, A3-03..A3-05 (primeira demo: login/registo/logout reais).
3. **Semana/dia 3 — Domínio pedidos:** B2-01..B2-06, A3-06..A3-07.
4. **Semana/dia 4 — Levantamento/devolução + estabilização:** B2-07..B2-10, A3-08..A3-10.
5. **Buffer:** correções de contrato, bugs de integração, preparação da demo/relatório.

**Dependências críticas:** A3-04 depende de B1-04/05/06; A3-07/A3-08 dependem de B2-02..B2-07.

## 7. Riscos e notas
- **Contrato API divergente:** qualquer mudança de endpoint deve atualizar `docs/protocolos/` no mesmo PR.
- **Segredos:** não commitar chaves Supabase/DB; usar `.env` local e variáveis de ambiente.
- **Perfil:** remover/ignorar seleção de perfil no registo real (servidor atribui); o seletor atual do login é apenas demo T2 e deve ser alinhado com a resposta do servidor.
- **CORS/rede local:** definir `BASE_URL` para emulador (`10.0.2.2`) e dispositivo físico.
- **Offline/repasse (F5):** modo offline/Wi‑Fi Direct é etapa posterior (Etapa 4); neste sprint apenas preparar contratos/estado, sem implementar Wi‑Fi Direct.
- **Escopo:** se o tempo apertar, priorizar P0 (auth + registo de pedido + levantamento + listagem). P1 fica como extensão do sprint.

## 8. Critério de demonstração do sprint
A demo da Etapa 3 é considerada pronta quando for possível:
1. Registar utilizador real (servidor/Supabase).
2. Fazer login e logout reais (sessão válida/inválida).
3. Técnico registar um pedido real e ver na lista.
4. Solicitante validar/confirmar levantamento real.
5. Dados persistirem no servidor (não apenas mock local). 
