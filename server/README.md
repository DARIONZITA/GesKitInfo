# GesKitInfo — Servidor Central (Etapa 3)

Servidor **Spring Boot em Kotlin** do GesKitInfo (REST/JSON), base das tarefas **B1-01 … B1-08** do backlog (`docs/backlog-sprint-servidor.md`).
Liga-se ao projeto Supabase `gesKitInfo` (Auth + PostgreSQL) com **Spring Data JPA / Hibernate** (`ddl-auto: validate`: o esquema pertence às migrações SQL); **as credenciais dos utilizadores ficam apenas no Supabase Auth** (não existe `senha_hash` na base de dados).

## Requisitos
- **JDK 21**
- Gradle wrapper incluído (`./gradlew` / `.\gradlew.bat`, Gradle 9.6) — não é preciso ter Gradle instalado.

## Configuração
Copiar `server/.env.example` para `server/.env` e preencher os valores no próprio ficheiro (nunca commitar `.env`, já ignorado pelo `.gitignore`):

| Variável | Descrição | Valor por omissão |
|---|---|---|
| `SERVER_PORT` | Porta HTTP | `8080` |
| `CORS_ALLOWED_ORIGINS` | Origens permitidas (separadas por `,`) | `*` |
| `SUPABASE_URL` | URL do projeto Supabase | — |
| `SUPABASE_PUBLISHABLE_KEY` | Chave pública (validar login/Google) | — |
| `SUPABASE_SERVICE_ROLE_KEY` | Chave de serviço (**só no servidor**) | — |
| `SUPABASE_JWKS_URL` | JWKS do projeto (uso futuro) | — |
| `DB_URL` | JDBC do Postgres (pooler IPv4) | — |
| `DB_USER` | Utilizador Postgres | — |
| `DB_PASSWORD` | Palavra-passe Postgres; se vazia usa `SUPABASE_DB_PASSWORD` | `SUPABASE_DB_PASSWORD` |

O `application.yml` importa automaticamente `file:.env[.properties]` a partir da pasta `server/`.

## Executar
```powershell
cd server
.\gradlew.bat bootRun
```
Ou gerar e executar o JAR:
```powershell
.\gradlew.bat build
java -jar build/libs/geskitinfo-server-0.1.0.jar
```
Por omissão escuta em `http://localhost:8080`.

Teste rápido:
```powershell
.\gradlew.bat build    # os testes usam o perfil "test" (H2 em memória), sem precisar de .env
Invoke-RestMethod http://localhost:8080/api/health
# {"status":"UP","servico":"GesKitInfo"}
```

## Endpoints implementados (Fase 4)

| Método | Caminho | Autenticação | Contrato |
|---|---|---|---|
| `GET` | `/api/health` | pública | Estado do servidor |
| `POST` | `/api/registo` (ou `/api/auth/registar`) | pública | `docs/protocolos/01-registo-utilizador.md` |
| `POST` | `/api/auth/login` | pública | `docs/protocolos/02-login.md` |
| `POST` | `/api/auth/google` | pública | `docs/protocolos/02-login.md` |
| `POST` | `/api/auth/logout` | `X-Session-Id` | `docs/protocolos/03-logout.md` |

**Regras importantes:**
- O **perfil é sempre atribuído pelo servidor** (`SOLICITANTE` no registo); qualquer campo `perfil` enviado pelo cliente é ignorado. `TECNICO` só é definido por admin/configuração.
- Cada login cria uma **sessão exclusiva**: as sessões anteriores do mesmo utilizador são encerradas.
- Todos os endpoints futuros (F3–F8) são protegidos automaticamente pelo `SessaoFilter`, que valida `X-Session-Id` e disponibiliza `UsuarioAutenticado.doRequest(request)` aos controladores.
- Formato de erro: `{"erro":{"codigo":"...","mensagem":"..."}}`.

### Exemplos (PowerShell, sem segredos no comando)
```powershell
$body = @{
  nome = "Ana Domingos"
  email = "ana.domingos@isptec.co.ao"
  departamento_codigo = "EINF"
  password = "********"
} | ConvertTo-Json

# Registo (devolve 201 + perfil SOLICITANTE atribuído pelo servidor)
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/registo `
  -ContentType "application/json" -Body $body

# Login (devolve session_id, usuario_id, perfil, departamento_codigo)
$login = Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/login `
  -ContentType "application/json" -Body '{"email":"ana.domingos@isptec.co.ao","password":"********"}'

# Chamadas protegidas usam o cabeçalho X-Session-Id
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/logout `
  -Headers @{ "X-Session-Id" = $login.session_id }
```

## Estrutura
```
server/src/main/kotlin/ao/co/isptec/aplm/geskitinfo/server/
├── GesKitInfoServerApplication.kt   # entry point
├── config/
│   ├── CorsConfig.kt                # CORS para /api/**
│   ├── GlobalExceptionHandler.kt    # formato ApiError { erro: { codigo, mensagem } }
│   └── SupabaseProperties.kt        # binding das chaves SUPABASE_*
├── controller/
│   ├── AuthController.kt            # /api/registo, /api/auth/login, /google, /logout
│   └── HealthController.kt          # GET /api/health
├── service/
│   ├── AuthService.kt               # regras de registo, sessão exclusiva e logout
│   └── SupabaseAuthClient.kt        # HTTP ao Supabase Auth (GoTrue)
├── entity/
│   ├── Departamento.kt              # @Entity -> public.departamentos
│   ├── Usuario.kt                   # @Entity -> public.usuarios (id = UUID do Supabase Auth)
│   └── Sessao.kt                    # @Entity -> public.sessoes
├── repository/
│   ├── DepartamentoRepository.kt    # JpaRepository
│   ├── UsuarioRepository.kt         # JpaRepository
│   └── SessaoRepository.kt          # JpaRepository + @Query de sessão
├── dto/
│   ├── AuthDtos.kt                  # request/response + AuthIdentity
│   └── UsuarioAutenticado.kt        # utilizador validado no request
└── security/
    └── SessaoFilter.kt              # validação de X-Session-Id em /api/**
```

## Contratos
Os endpoints seguem `docs/protocolos/01..05*.md` e o modelo de dados em `docs/modelo-banco-de-dados.md`.
A migração da base de dados está em `supabase/migrations/20261228130057_init_geskitinfo.sql` (aplicada ao projeto online).
