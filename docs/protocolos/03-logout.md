# Protocolo 3 — Logout (F2)

## A. Descrição textual

| Elemento | Especificação |
|---|---|
| **Objectivo** | Encerrar a sessão atual e impedir que o `session_id` continue a autorizar operações F3–F8. |
| **Entidades** | Cliente Android (Kotlin), Servidor Kotlin/Spring Boot e Supabase/PostgreSQL. |
| **Mensagens** | O cliente envia o pedido de logout com o ID de sessão; o servidor marca a sessão como encerrada; o cliente limpa o estado local e volta ao login. |
| **Formato** | JSON sobre HTTPS. `POST /api/auth/logout` com header `X-Session-Id`. Resposta JSON simples de confirmação. |
| **Acções locais** | **Cliente:** envia logout, elimina `session_id`, limpa cache sensível e navega para login. **Servidor:** valida sessão e regista `encerrado_em`. **BD:** atualiza sessão. |
| **Excepções** | Sessão inválida/inexistente (401), sessão já encerrada (409), falha na BD (500), falha de rede (o cliente faz logout local na mesma). |

### Formato das mensagens

**Request**

```http
POST /api/auth/logout
X-Session-Id: <session_id>
Content-Type: application/json
```

```json
{}
```

**Response — sucesso (200 OK)**

```json
{
  "sessao_encerrada": true,
  "encerrado_em": "2026-12-16T10:40:00Z"
}
```

**Response — erro (exemplo)**

```json
{
  "erro": {
    "codigo": "SESSAO_INVALIDA",
    "mensagem": "A sessão não é válida ou já foi encerrada."
  }
}
```

## B. Diagrama de sequência

```mermaid
sequenceDiagram
    participant A as Cliente Android (Kotlin)
    participant S as Servidor Kotlin/Spring Boot
    participant DB as Supabase/PostgreSQL

    A->>S: POST /api/auth/logout (X-Session-Id)
    S->>DB: consultar sessao(session_id)
    DB-->>S: sessão ativa / inválida
    alt Sessão válida
        S->>DB: UPDATE sessoes SET encerrado_em=agora
        DB-->>S: atualizado
        S-->>A: 200 JSON {sessao_encerrada: true}
    else Sessão inválida
        S-->>A: 401/409 JSON {erro: SESSAO_INVALIDA}
    end
    Note over A: Mesmo em erro de rede,<br/>limpa session_id local e volta ao login
```
