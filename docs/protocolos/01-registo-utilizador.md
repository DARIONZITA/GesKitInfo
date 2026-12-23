# Protocolo 1 — Registo de utilizador (F1)

## A. Descrição textual

| Elemento | Especificação |
|---|---|
| **Objectivo** | Criar uma conta no GesKitInfo, garantindo email institucional único e departamento válido. **O perfil é atribuído pelo servidor**: o cliente não pode registar-se como técnico. |
| **Entidades** | Cliente Android (Kotlin), Servidor Kotlin/Spring Boot, Supabase Auth, Supabase/PostgreSQL e, opcionalmente, Google. |
| **Mensagens** | O cliente envia nome, email, departamento e credenciais/token Google; o servidor cria a identidade, atribui o perfil e grava o utilizador; devolve confirmação ou erro. |
| **Formato** | JSON sobre HTTPS. `POST /api/registo` com `nome`, `email`, `departamento_codigo`, `password` **ou** `google_id_token` — **sem campo `perfil`**. Response com `id` (UUID), `email`, `perfil` atribuído ou erro. |
| **Acções locais** | **Cliente:** recolhe campos, nunca envia `perfil`. **Servidor:** ignora qualquer `perfil` recebido, define `SOLICITANTE` por omissão e só permite `TECNICO` por admin/configuração. **Supabase Auth:** cria conta/valida Google. **BD:** persiste utilizador com ID UUID. |
| **Excepções** | Email duplicado (409), campos inválidos (400), token Google inválido (401), falha de autenticação (502), falha na BD (500), timeout (504). Se o cliente enviar `perfil`, o valor é ignorado ou rejeitado com 400. |

### Formato das mensagens

**Request — registo com credenciais**

```http
POST /api/registo
Content-Type: application/json
```

```json
{
  "nome": "Ana Domingos",
  "email": "ana.domingos@isptec.co.ao",
  "departamento_codigo": "EINF",
  "password": "********"
}
```

**Request — registo com Google**

```json
{
  "nome": "Ana Domingos",
  "email": "ana.domingos@isptec.co.ao",
  "departamento_codigo": "EINF",
  "google_id_token": "<token-do-google-credential-manager>"
}
```

**Response — sucesso (201 Created)**

```json
{
  "id": "5b9d0a1e-7c42-4f8a-9b13-2f6e4d8a0c77",
  "nome": "Ana Domingos",
  "email": "ana.domingos@isptec.co.ao",
  "departamento_codigo": "EINF",
  "perfil": "SOLICITANTE",
  "google": false,
  "criado_em": "2026-12-16T10:30:00Z"
}
```

**Response — erro (exemplo)**

```json
{
  "erro": {
    "codigo": "EMAIL_DUPLICADO",
    "mensagem": "Este email já está registado."
  }
}
```

## B. Diagrama de sequência

```mermaid
sequenceDiagram
    participant A as Cliente Android (Kotlin)
    participant S as Servidor Kotlin/Spring Boot
    participant AU as Supabase Auth
    participant DB as Supabase/PostgreSQL
    participant G as Google

    A->>S: POST /api/registo (nome, email, departamento, password ou idToken)
    S->>S: ignorar perfil enviado e atribuir SOLICITANTE
    alt Registo com password
        S->>AU: criarUtilizador(email, password)
        AU-->>S: userId UUID ou erro
    else Registo com Google
        A->>G: Credential Manager (obter idToken)
        G-->>A: google_id_token
        A->>S: POST /api/registo (google_id_token)
        S->>AU: validarGoogle(idToken)
        AU-->>S: userId UUID ou erro
    end
    S->>DB: INSERT usuarios (id UUID, nome, email, departamento, perfil atribuído)
    DB-->>S: utilizador guardado
    S-->>A: 201 JSON {id, email, perfil}
    Note over A: Perfil recebido é o atribuído pelo servidor<br/>não define privilégios no cliente
```
