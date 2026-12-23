# Protocolo 4 — Registo de pedido de equipamento(s) (F3 — fase 1)

## A. Descrição textual

| Elemento | Especificação |
|---|---|
| **Objectivo** | O técnico do DTI regista um pedido para um solicitante, seleciona equipamentos por código/QR e gera o código do pedido, ficando o pedido em `AGUARDA`. |
| **Entidades** | Cliente Android do técnico (Kotlin), Servidor Kotlin/Spring Boot, Supabase/PostgreSQL. |
| **Mensagens** | O cliente obtém a lista de solicitantes e de locais, consulta equipamentos lidos e envia o pedido; o servidor valida sessão/perfil, deriva o departamento do solicitante e persiste `pedidos` e `pedido_itens`. |
| **Formato** | JSON sobre HTTPS, com `X-Session-Id`. `GET /api/utilizadores?perfil=SOLICITANTE`, `GET /api/locais`, `GET /api/equipamentos/{codigo}` e `POST /api/pedidos` — **sem `departamento_codigo` no POST**. |
| **Acções locais** | **Cliente:** escolhe solicitante e local a partir das listas recebidas, lê QR/código, adiciona/remove equipamentos e envia pedido. **Servidor:** confirma técnico, obtém `departamento_codigo` do utilizador, valida local/equipamentos ativos e cria pedido + itens numa transação. **BD:** grava `status=AGUARDA`. |
| **Excepções** | Sessão inválida (401), perfil não técnico (403), solicitante/local/equipamento inexistente (404), equipamento inativo ou item duplicado (409), campos obrigatórios em falta (400), falha na BD (500). |

### Formato das mensagens

**Request — listar solicitantes**

```http
GET /api/utilizadores?perfil=SOLICITANTE
X-Session-Id: <session_id>
```

```json
[
  {
    "id": "5b9d0a1e-7c42-4f8a-9b13-2f6e4d8a0c77",
    "nome": "Ana Domingos",
    "departamento_codigo": "EINF"
  }
]
```

**Request — listar locais**

```http
GET /api/locais
X-Session-Id: <session_id>
```

```json
[
  {
    "id": "loc-dti",
    "nome": "DTI — Balcão de atendimento",
    "tipo": "GPS",
    "latitude": -8.92035,
    "longitude": 13.18612,
    "raio_m": 50,
    "is_dti": true
  }
]
```

**Request — consultar equipamento lido**

```http
GET /api/equipamentos/EQ-1001
X-Session-Id: <session_id>
```

```json
{
  "codigo": "EQ-1001",
  "nome": "Portátil Dell Latitude 5420",
  "categoria": "Computador portátil",
  "numero_serie": "7HX2KD3",
  "ativo": true
}
```

**Request — registar pedido**

```http
POST /api/pedidos
X-Session-Id: <session_id>
Content-Type: application/json
```

```json
{
  "solicitante_id": "5b9d0a1e-7c42-4f8a-9b13-2f6e4d8a0c77",
  "equipamentos": ["EQ-1001", "EQ-1005"],
  "prazo_devolucao_em": "2026-12-23T17:00:00Z",
  "local_devolucao_id": "loc-dti",
  "observacao": "Uso em aula prática."
}
```

**Response — sucesso (201 Created)**

```json
{
  "pedido_id": "88214056",
  "codigo_pedido": "88214056",
  "status": "AGUARDA",
  "tecnico_id": "4c1f8e2a-9d33-4b7e-8a10-6d5c2f7b9e01",
  "solicitante": {
    "id": "5b9d0a1e-7c42-4f8a-9b13-2f6e4d8a0c77",
    "departamento_codigo": "EINF"
  },
  "equipamentos": ["EQ-1001", "EQ-1005"],
  "criado_em": "2026-12-16T09:15:00Z",
  "prazo_devolucao_em": "2026-12-23T17:00:00Z",
  "local_devolucao": "Balcão do DTI · Edifício A, piso 0"
}
```

## B. Diagrama de sequência

```mermaid
sequenceDiagram
    participant A as Cliente Android (Técnico)
    participant S as Servidor Kotlin/Spring Boot
    participant DB as Supabase/PostgreSQL

    A->>S: GET /api/utilizadores?perfil=SOLICITANTE
    S->>DB: listar utilizadores SOLICITANTE
    DB-->>S: id UUID, nome, departamento
    S-->>A: 200 JSON lista de solicitantes

    A->>S: GET /api/locais (X-Session-Id)
    S->>DB: listar locais globais
    DB-->>S: locais
    S-->>A: 200 JSON lista de locais

    A->>S: GET /api/equipamentos/{codigo} (X-Session-Id)
    S->>DB: consultar equipamento por código
    DB-->>S: dados do equipamento / não encontrado
    S-->>A: 200 JSON equipamento ou 404 erro

    Note over A: Escolhe solicitante e local<br/>não envia departamento_codigo

    A->>S: POST /api/pedidos (solicitante_id, equipamentos, local)
    S->>DB: validar sessão e perfil TECNICO
    S->>DB: obter departamento_codigo do solicitante
    DB-->>S: válido / inválido
    alt Dados válidos
        S->>S: gerar codigo_pedido (8 dígitos)
        S->>DB: INSERT pedidos (status=AGUARDA)
        S->>DB: INSERT pedido_itens (equipamentos)
        DB-->>S: transação concluída
        S-->>A: 201 JSON {pedido_id, codigo_pedido, status}
    else Erro de validação
        S-->>A: 400/403/404/409 JSON {erro}
    end
```
