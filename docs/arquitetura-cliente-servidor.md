# Arquitetura Cliente-Servidor — GesKitInfo

Diagrama da arquitetura final prevista: cliente Android em Kotlin, servidor backend em **Kotlin/Spring Boot** e base de dados persistente, com comunicação por JSON.

```mermaid
flowchart LR
    subgraph CLIENTE["Cliente — Aplicação Android (Kotlin)"]
        UI["UI: Jetpack Compose<br/>MVVM: ViewModel + UiState"]
        LOCAL["Estado local / cache<br/>QR, câmara, GPS/Wi-Fi, WiFi Direct"]
    end

    subgraph SERVIDOR["Servidor — Kotlin/Spring Boot"]
        API["API REST<br/>JSON via HTTPS"]
        REGRAS["Regras de negócio<br/>F1–F8, sessão, validações"]
    end

    subgraph BD["Base de dados persistente — Supabase/PostgreSQL"]
        DADOS[("Utilizadores UUID, sessões, pedidos,<br/>equipamentos, locais,<br/>repasses, ajudas, notificações")]
        AUTH["Autenticação<br/>Google / Credential Manager"]
    end

    UI -->|"pedido JSON + X-Session-Id"| API
    API --> REGRAS
    REGRAS -->|"SQL/SDK"| DADOS
    REGRAS -->|"verificação de identidade"| AUTH
    DADOS -->|"dados persistidos"| REGRAS
    REGRAS -->|"resultado"| API
    API -->|"resposta JSON"| UI
    LOCAL --- UI
```

## Elementos identificados

- **Cliente:** aplicação Android desenvolvida em **Kotlin**, com interface em **Jetpack Compose** e estado organizado em **MVVM** (`ViewModel` + `UiState`). Apresenta ecrãs, recolhe ações do utilizador, gere estado local/cache e envia pedidos ao servidor. Não acede diretamente à base de dados de negócio.
- **Servidor:** aplicação backend desenvolvida em **Kotlin com Spring Boot**. Expõe uma **API REST**, valida o `X-Session-Id`, atribui perfis e centraliza as regras de negócio: registo/login, pedidos, levantamento, devolução, repasse, ajuda, locais e notificações.
- **Base de dados:** sistema de armazenamento persistente **Supabase/PostgreSQL**. Guarda utilizadores com ID UUID, sessões, pedidos, equipamentos, locais, repasses, ajudas, eventos e notificações. As credenciais ficam no **Supabase Auth**, que também apoia o login com Google.
- **Comunicação:** **REST/JSON sobre HTTPS**. O cliente envia pedidos JSON com o ID de sessão; o servidor devolve respostas JSON com dados ou erros. O comprovativo do técnico é obtido por **polling** (`GET /api/pedidos/{id}/comprovativo`), não por push REST.

## Fluxo resumido

1. O utilizador interage com a UI Compose; o `ViewModel` atualiza o `UiState` e prepara a ação.
2. O cliente envia um pedido JSON ao servidor, autenticado com `X-Session-Id`.
3. O servidor valida a sessão e as permissões, aplica as regras de negócio e consulta/grava no Supabase.
4. O servidor devolve JSON ao cliente; a UI atualiza-se com o novo estado.

> **Nota:** o Supabase fornece persistência e autenticação; as decisões funcionais do sistema permanecem no servidor Kotlin/Spring Boot.
