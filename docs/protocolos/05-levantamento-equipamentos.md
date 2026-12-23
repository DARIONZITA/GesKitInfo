# Protocolo 5 — Levantamento de equipamento(s) (F3 — fase 2)

## A. Descrição textual

| Elemento | Especificação |
|---|---|
| **Objectivo** | O solicitante lê o código do pedido apresentado pelo técnico, confere os equipamentos e confirma o levantamento, passando a ser responsável por eles (`PENDENTE`). |
| **Entidades** | Cliente Android do solicitante (Kotlin), Servidor Kotlin/Spring Boot, Supabase/PostgreSQL e cliente Android do técnico (consulta o comprovativo por polling). |
| **Mensagens** | O cliente envia o código lido; o servidor devolve o pedido e itens apenas ao responsável; o cliente reporta problema e confirma/cancela; o servidor atualiza pedido e cadeia de custódia. O técnico consulta o comprovativo com `GET`. |
| **Formato** | JSON sobre HTTPS, com `X-Session-Id`. `GET /api/pedidos/codigo/{codigo}`, `POST /api/pedidos/{id}/problemas`, `POST /api/pedidos/{id}/levantamento`, `POST /api/pedidos/{id}/cancelamento` e `GET /api/pedidos/{id}/comprovativo`. |
| **Acções locais** | **Cliente:** lê QR/código manual, mostra pedido/equipamentos, reporta problema, confirma ou cancela. **Servidor:** valida sessão, estado e posse (`usuario_id == solicitante_id`); grava problemas, atualiza `status`, `levantado_em` e `custodia`. **BD:** persiste alterações. |
| **Excepções** | Sem sessão (401), utilizador autenticado mas não é o solicitante (403), código inválido (404), pedido já levantado/cancelado (409), divergência de equipamentos (409), falha ao gravar problema (500), timeout (504). Cancelamento antes da confirmação é uma saída normal. |

### Formato das mensagens

**Request — ler código do pedido**

```http
GET /api/pedidos/codigo/88214056
X-Session-Id: <session_id>
```

**Response — pedido para conferência**

```json
{
  "pedido_id": "88214056",
  "codigo_pedido": "88214056",
  "status": "AGUARDA",
  "solicitante_id": "5b9d0a1e-7c42-4f8a-9b13-2f6e4d8a0c77",
  "tecnico": "Mário Kiala",
  "solicitante": "Ana Domingos",
  "equipamentos": [
    { "codigo": "EQ-1001", "nome": "Portátil Dell Latitude 5420" },
    { "codigo": "EQ-1005", "nome": "Carregador USB-C 65 W" }
  ],
  "prazo_devolucao_em": "2026-12-23T17:00:00Z",
  "local_devolucao": "Balcão do DTI · Edifício A, piso 0"
}
```

**Response — erro de posse (403 Forbidden)**

```json
{
  "erro": {
    "codigo": "NAO_E_SOLICITANTE",
    "mensagem": "Este pedido não pertence ao utilizador da sessão."
  }
}
```

**Request — reportar problema (opcional, antes de confirmar)**

```http
POST /api/pedidos/88214056/problemas
X-Session-Id: <session_id>
Content-Type: application/json
```

```json
{
  "equipamento_codigo": "EQ-1001",
  "tipo": "DANO_FISICO",
  "descricao": "Marca visível na tampa."
}
```

**Request — confirmar levantamento**

```http
POST /api/pedidos/88214056/levantamento
X-Session-Id: <session_id>
Content-Type: application/json
```

```json
{
  "confirmado": true
}
```

**Response — sucesso (200 OK)**

```json
{
  "pedido_id": "88214056",
  "status": "PENDENTE",
  "levantado_em": "2026-12-16T14:30:00Z",
  "responsavel_id": "5b9d0a1e-7c42-4f8a-9b13-2f6e4d8a0c77",
  "comprovativo_solicitante": {
    "mensagem": "Operação realizada com sucesso.",
    "codigo_pedido": "88214056",
    "prazo_devolucao": "2026-12-23T17:00:00Z",
    "local_devolucao": "Balcão do DTI · Edifício A, piso 0",
    "tecnico": "Mário Kiala",
    "nota": "Cuide dos equipamentos e devolva no prazo."
  }
}
```

**Request — técnico consulta comprovativo (polling)**

```http
GET /api/pedidos/88214056/comprovativo
X-Session-Id: <session_id_tecnico>
```

```json
{
  "estado": "CONFIRMADO",
  "comprovativo_tecnico": {
    "mensagem": "Levantamento confirmado.",
    "solicitante": "Ana Domingos",
    "departamento": "Engenharia Informática",
    "codigo_pedido": "88214056",
    "levantado_em": "2026-12-16T14:30:00Z"
  }
}
```

> REST é request/response: o servidor não envia o comprovativo “por push” para outro telemóvel. O cliente do técnico consulta o estado periodicamente até receber `CONFIRMADO` (ou `202` com `estado: AGUARDA`).

## B. Diagrama de sequência

```mermaid
sequenceDiagram
    participant A as Cliente Android (Solicitante)
    participant S as Servidor Kotlin/Spring Boot
    participant DB as Supabase/PostgreSQL
    participant T as Cliente Android (Técnico)

    A->>S: GET /api/pedidos/codigo/{codigo} (X-Session-Id)
    S->>DB: consultar pedido por código
    DB-->>S: pedido + equipamentos
    S->>S: validar usuario_id da sessão == solicitante_id
    alt Utilizador não é o responsável
        S-->>A: 403 JSON {erro: NAO_E_SOLICITANTE}
    else Utilizador autorizado
        S-->>A: 200 JSON pedido para conferência
        Note over A: Solicitante vê detalhes dos equipamentos

        opt Reportar problema
            A->>S: POST /api/pedidos/{id}/problemas (JSON)
            S->>DB: INSERT problemas_reporte
            DB-->>S: guardado
            S-->>A: 201 JSON {reportado: true}
        end

        alt Confirmar levantamento
            A->>S: POST /api/pedidos/{id}/levantamento
            S->>DB: UPDATE pedidos (PENDENTE, levantado_em)
            S->>DB: INSERT custodia (via=LEVANTAMENTO_BALCAO)
            DB-->>S: transação concluída
            S-->>A: 200 JSON comprovativo do solicitante
        else Cancelar antes da confirmação
            A->>S: POST /api/pedidos/{id}/cancelamento
            S->>DB: UPDATE pedidos (CANCELADO, cancelado_em)
            DB-->>S: cancelado
            S-->>A: 200 JSON {status: CANCELADO}
        end
    end

    loop Polling do técnico até CONFIRMADO
        T->>S: GET /api/pedidos/{id}/comprovativo (X-Session-Id técnico)
        S->>DB: consultar estado do pedido
        DB-->>S: AGUARDA / CONFIRMADO
        S-->>T: 202 {estado: AGUARDA} ou 200 comprovativo
    end
```
