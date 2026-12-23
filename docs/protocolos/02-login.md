# Protocolo 2 — Login (F2)

## A. Descrição textual

| Elemento | Especificação |
|---|---|
| **Objectivo** | Autenticar o utilizador e criar um ID de sessão válido, exigido para executar F3–F8. |
| **Entidades** | Cliente Android (Kotlin), Servidor Kotlin/Spring Boot, Supabase Auth, Supabase/PostgreSQL e, opcionalmente, Google. |
| **Mensagens** | O cliente envia credenciais ou token Google; o servidor valida junto do Supabase Auth, cria a sessão e devolve `session_id`, `usuario_id` e o **perfil gravado no servidor**. |
| **Formato** | JSON sobre HTTPS. `POST /api/auth/login` ou `POST /api/auth/google`; o cliente **não envia perfil**. Resposta com `session_id`, `usuario_id` (UUID), `perfil`, `departamento_codigo`. |
| **Acções locais** | **Cliente:** envia credenciais, guarda `session_id` e navega para a área do perfil devolvido pelo servidor. **Servidor:** valida identidade, gera sessão e devolve autorização. **BD:** grava sessão ativa. |
| **Excepções** | Credenciais inválidas (401), conta inexistente (404), Google inválido (401), sessão não criada (500), indisponibilidade do Supabase (502), timeout (504). |

> O seletor visual **Solicitante/Técnico** da UI é apenas demonstração da GUI. No protocolo final, o servidor ignora qualquer escolha do cliente e usa o perfil persistido.

### Formato das mensagens

**Request — login com credenciais**

```http
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "email": "ana.domingos@isptec.co.ao",
  "password": "********"
}
```

**Request — login com Google**

```http
POST /api/auth/google
Content-Type: application/json
```

```json
{
  "google_id_token": "<token-do-google-credential-manager>"
}
```

**Response — sucesso (200 OK)**

```json
{
  "session_id": "sess_9f3a2b",
  "usuario_id": "5b9d0a1e-7c42-4f8a-9b13-2f6e4d8a0c77",
  "nome": "Ana Domingos",
  "perfil": "SOLICITANTE",
  "departamento_codigo": "EINF",
  "criado_em": "2026-12-16T10:35:00Z"
}
```

**Response — erro (exemplo)**

```json
{
  "erro": {
    "codigo": "CREDENCIAIS_INVALIDAS",
    "mensagem": "Email ou palavra-passe incorrectos."
  }
}
```

> Nas chamadas seguintes (F3–F8), o cliente envia `X-Session-Id: <session_id>` e o servidor valida-o antes de executar a operação.

## B. Diagrama de sequência

```mermaid
sequenceDiagram
    participant A as Cliente Android (Kotlin)
    participant S as Servidor Kotlin/Spring Boot
    participant AU as Supabase Auth
    participant DB as Supabase/PostgreSQL
    participant G as Google

    alt Login com password
        A->>S: POST /api/auth/login (email, password)
        S->>AU: validarCredenciais(email, password)
        AU-->>S: válido / inválido
    else Login com Google
        A->>G: Credential Manager (obter idToken)
        G-->>A: google_id_token
        A->>S: POST /api/auth/google (idToken)
        S->>AU: validarGoogle(idToken)
        AU-->>S: válido / inválido
    end
    alt Autenticação válida
        S->>S: gerar session_id
        S->>DB: INSERT sessoes(session_id, usuario_id UUID, criado_em)
        DB-->>S: sessão guardada
        S-->>A: 200 JSON {session_id, usuario_id, perfil gravado}
        Note over A: Navega conforme perfil devolvido pelo servidor<br/>seletor da UI não é autoridade
    else Autenticação inválida
        AU-->>S: erro
        S-->>A: 401 JSON {erro: CREDENCIAIS_INVALIDAS}
    end
```
