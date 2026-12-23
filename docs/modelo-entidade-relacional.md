# Modelo Entidade-Relacional (Mermaid)

Diagrama entidade-relacional do GesKitInfo, conforme `docs/modelo-banco-de-dados.md` e o enunciado (`docs/enunciado.txt`).

**Nota de coerência:** os IDs de utilizador são **UUID (texto)**, alinhados com o Supabase Auth. A palavra-passe não é guardada na tabela da aplicação — fica no Supabase Auth —, pelo que não existe `senha_hash`.

```mermaid
erDiagram
    DEPARTAMENTOS ||--o{ USUARIOS : "afeta"
    USUARIOS ||--o{ SESSOES : "possui"
    USUARIOS ||--o{ PEDIDOS : "regista (técnico)"
    USUARIOS ||--o{ PEDIDOS : "recebe devolução"
    USUARIOS ||--o{ CUSTODIA : "detém/assume"
    USUARIOS ||--o{ PROBLEMAS_REPORTE : "reporta"
    USUARIOS ||--o{ AJUDAS_DEVOLUCAO : "solicita"
    USUARIOS ||--o{ AJUDAS_DEVOLUCAO : "ajuda"
    USUARIOS ||--o{ REPASSES : "passante"
    USUARIOS ||--o{ REPASSES : "novo solicitante"
    USUARIOS ||--o{ LOCAIS : "regista (técnico)"
    USUARIOS ||--o{ NOTIFICACOES : "destinatário"

    PEDIDOS ||--|{ PEDIDO_ITENS : "contém"
    EQUIPAMENTOS ||--o{ PEDIDO_ITENS : "compõe"
    PEDIDO_ITENS ||--o| PROBLEMAS_REPORTE : "tem problema"
    PEDIDOS ||--|{ CUSTODIA : "histórico de responsabilidade"
    PEDIDOS ||--o{ REPASSES : "é repassado"
    PEDIDOS ||--o{ AJUDAS_DEVOLUCAO : "pedido de ajuda"
    AJUDAS_DEVOLUCAO ||--|{ AJUDA_EVENTOS : "timeline"
    PEDIDOS ||--o{ NOTIFICACOES : "relacionada"
    LOCAIS ||--o{ LOCAL_SSIDS : "identificada por"
    LOCAIS ||--o{ PEDIDOS : "local de devolução"
    LOCAIS ||--o{ REPASSES : "local da operação"

    DEPARTAMENTOS {
        string codigo PK
        string nome
    }
    USUARIOS {
        uuid id PK "ID Supabase Auth"
        string nome
        string email UK "email institucional (único)"
        string departamento_codigo FK
        string perfil "SOLICITANTE | TECNICO — atribuído pelo servidor"
        boolean google
    }
    SESSOES {
        string id PK "ID de sessão gerado no login"
        uuid usuario_id FK
        datetime criado_em
        datetime encerrado_em
        datetime ultimo_acesso_em
    }
    EQUIPAMENTOS {
        string codigo PK
        string nome
        string categoria
        string numero_serie
        string observacoes
        boolean ativo
    }
    PEDIDOS {
        string id PK "código do pedido (8 dígitos)"
        string status "AGUARDA | PENDENTE | DEVOLVIDO | REPASSADO | ARQUIVADO | CANCELADO"
        datetime criado_em
        uuid tecnico_id FK
        uuid solicitante_id FK
        uuid responsavel_atual_id FK
        datetime levantado_em
        datetime prazo_devolucao_em
        string estado_entrega "NORMAL | ATRASADA"
        datetime devolvido_em
        uuid recebido_por_id FK
        datetime repassado_em
        datetime cancelado_em
        string local_devolucao_id FK
        string observacao
        boolean sync_pendente
    }
    PEDIDO_ITENS {
        int id PK
        string pedido_id FK
        string equipamento_codigo FK
    }
    PROBLEMAS_REPORTE {
        int id PK
        int pedido_item_id FK "0..1 por item"
        string tipo
        string descricao
        uuid reportado_por_id FK
        datetime reportado_em
    }
    CUSTODIA {
        int id PK
        string pedido_id FK
        uuid usuario_id FK
        string nome "snapshot"
        string departamento_codigo FK
        datetime data_hora
        string via "LEVANTAMENTO_BALCAO | REPASS_ONLINE | REPASS_OFFLINE"
        int ordem
    }
    REPASSES {
        int id PK
        string pedido_id FK
        uuid passante_id FK
        uuid novo_solicitante_id FK
        string estado "PENDENTE_CONFIRMACAO | CONFIRMADO | RECUSADO | CANCELADO"
        string modo "ONLINE | OFFLINE"
        string codigo_repasse
        datetime criado_em
        datetime confirmado_em
        string local_id FK
        boolean sync_pendente
    }
    AJUDAS_DEVOLUCAO {
        int id PK
        string pedido_id FK
        uuid solicitante_id FK
        uuid ajudador_id FK
        string status "AGUARDANDO | ACEITE | RECUSADO | CANCELADO | DEVOLVIDO_DTI | DEVOLVIDO_SOLICITANTE"
        string metodo "ONLINE | OFFLINE"
        datetime criado_em
        datetime aceite_em
        datetime concluido_em
    }
    AJUDA_EVENTOS {
        int id PK
        int ajuda_id FK
        string tipo
        datetime data_hora
        uuid ator_id FK
        string descricao
    }
    LOCAIS {
        string id PK
        string nome
        string tipo "GPS | WIFI"
        float latitude
        float longitude
        float raio_m
        boolean is_dti
        uuid criado_por_id FK
        datetime criado_em
    }
    LOCAL_SSIDS {
        int id PK
        string local_id FK
        string ssid "SSID ou identificador de beacon BLE"
    }
    NOTIFICACOES {
        int id PK
        uuid destinatario_id FK
        string pedido_id FK
        string titulo
        string texto
        string tipo "LEMBRETE_LOCAL | ATRASO | REPASSE | AJUDA | SISTEMA"
        datetime quando
        boolean lida
        boolean urgente
    }
```
