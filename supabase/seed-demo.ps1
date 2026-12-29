<#
.SYNOPSIS
    Dados de demo do B1-09: tecnico, solicitante e local DTI.
    Requer que a migracao 20261229000000_demo_b1_09.sql ja esteja aplicada
    (os equipamentos sao criados nessa migracao).

.DESCRIPTION
    Idempotente: nao duplica utilizadores nem o local DTI.
    Le SUPABASE_URL e SUPABASE_SERVICE_ROLE_KEY de server/.env sem imprimir segredos.
    Ficheiro propositadamente ASCII para compatibilidade com Windows PowerShell 5.1.

.EXAMPLE
    .\supabase\seed-demo.ps1 -DryRun   # mostra o plano sem tocar no projeto online
    .\supabase\seed-demo.ps1           # aplica os dados de demo
#>
param([switch]$DryRun)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$envFile = Join-Path $root "server\.env"

$usuariosDemo = @(
    @{
        email        = "tecnico.dti@isptec.co.ao"
        nome         = "Tecnico DTI (Demo)"
        password     = "DemoDTI2026!"
        departamento = "DTI"
        perfil       = "TECNICO"
    },
    @{
        email        = "solicitante.demo@isptec.co.ao"
        nome         = "Solicitante (Demo)"
        password     = "DemoSolicitante2026!"
        departamento = "EINF"
        perfil       = "SOLICITANTE"
    }
)

$localDti = @{
    id               = "LOCAL-DTI"
    nome             = "Balcao DTI - ISPTEC"
    tipo             = "GPS"
    latitude         = -8.8385
    longitude        = 13.2344
    raio_m           = 50
    is_dti           = $true
    criado_por_email = "tecnico.dti@isptec.co.ao"
}

if ($DryRun) {
    Write-Output "=== DRY-RUN (nenhuma alteracao ao projeto online) ==="
    Write-Output "Ficheiro de configuracao esperado: $envFile (nao lido em dry-run)"
    Write-Output "Utilizadores a criar no Supabase Auth + public.usuarios (se nao existirem):"
    foreach ($u in $usuariosDemo) {
        Write-Output ("  - {0} | {1} | {2} | perfil={3} | palavra-passe definida no script" -f $u.email, $u.nome, $u.departamento, $u.perfil)
    }
    Write-Output "Local a criar em public.locais (se nao existir, associado ao tecnico de demo):"
    Write-Output ("  - {0} | {1} | {2} | is_dti={3}" -f $localDti.id, $localDti.nome, $localDti.tipo, $localDti.is_dti)
    Write-Output "Equipamentos: 8 registos (EQ-1001..EQ-1008) criados pela migracao SQL, nao por este script."
    Write-Output "=== FIM DO DRY-RUN ==="
    exit 0
}

if (-not (Test-Path $envFile)) {
    throw "Nao encontrado $envFile. Copie server/.env.example para server/.env e preencha as chaves."
}

$linhas = Get-Content $envFile
function Ler-Variavel($nome) {
    $l = $linhas | Where-Object { $_ -match "^$nome=" } | Select-Object -First 1
    if (-not $l) { throw "Variavel $nome em falta em server/.env" }
    return $l.Substring($nome.Length + 1).Trim()
}
$url = Ler-Variavel "SUPABASE_URL"
$sec = Ler-Variavel "SUPABASE_SERVICE_ROLE_KEY"
if (-not $url -or -not $sec) { throw "SUPABASE_URL ou SUPABASE_SERVICE_ROLE_KEY vazias em server/.env" }

$tmp = Join-Path ([IO.Path]::GetTempPath()) "geskitinfo-seed-corpo.json"

function Invoke-Api($method, $caminho, $body = $null, $extraHeaders = @()) {
    [System.IO.File]::WriteAllText($tmp, ($body | ConvertTo-Json -Compress -Depth 6), [System.Text.UTF8Encoding]::new($false))
    $args = @("-s", "-w", "`n%{http_code}", "-X", $method, "$url$caminho",
        "-H", "apikey: $sec", "-H", "Authorization: Bearer $sec")
    foreach ($h in $extraHeaders) { $args += @("-H", $h) }
    if ($null -ne $body) { $args += @("-H", "Content-Type: application/json", "-d", "@$tmp") }
    $resp = & curl.exe @args | Out-String
    if ($LASTEXITCODE -ne 0) { throw "Falha de rede ao chamar $caminho" }
    $partes = $resp.Trim() -split "`n"
    $codigo = $partes[-1].Trim()
    $texto = ($partes[0..($partes.Length - 2)] -join "`n").Trim()
    return [pscustomobject]@{ Codigo = $codigo; Texto = $texto }
}

try {
    foreach ($u in $usuariosDemo) {
        $emailEnc = [uri]::EscapeDataString($u.email)
        $existe = Invoke-Api "GET" "/rest/v1/usuarios?email=eq.$emailEnc"
        if ($existe.Codigo -ne "200") { throw "Erro ao consultar usuarios ($($existe.Codigo)): $($existe.Texto)" }
        if ($existe.Texto -ne "[]") {
            Write-Output "Ja existe: $($u.email) (mantido)"
            continue
        }

        $criarAuth = Invoke-Api "POST" "/auth/v1/admin/users" @{
            email         = $u.email
            password      = $u.password
            email_confirm = $true
            user_metadata = @{ nome = $u.nome }
        }
        if ($criarAuth.Codigo -notin @("200", "201")) {
            throw "Erro ao criar conta no Supabase Auth para $($u.email) ($($criarAuth.Codigo)): $($criarAuth.Texto)"
        }
        $authId = ($criarAuth.Texto | ConvertFrom-Json).id

        $criarPerfil = Invoke-Api "POST" "/rest/v1/usuarios" @{
            id                  = $authId
            nome                = $u.nome
            email               = $u.email
            departamento_codigo = $u.departamento
            perfil              = $u.perfil
            google              = $false
        } @("Prefer: return=representation")
        if ($criarPerfil.Codigo -notin @("200", "201")) {
            throw "Erro ao criar perfil em public.usuarios para $($u.email) ($($criarPerfil.Codigo)): $($criarPerfil.Texto)"
        }
        Write-Output "Criado: $($u.email) | perfil=$($u.perfil) | departamento=$($u.departamento)"
    }

    $localExiste = Invoke-Api "GET" "/rest/v1/locais?id=eq.$($localDti.id)"
    if ($localExiste.Codigo -ne "200") { throw "Erro ao consultar locais ($($localExiste.Codigo)): $($localExiste.Texto)" }
    if ($localExiste.Texto -ne "[]") {
        Write-Output "Ja existe o local: $($localDti.id) (mantido)"
    } else {
        $tecEmailEnc = [uri]::EscapeDataString($localDti.criado_por_email)
        $tec = Invoke-Api "GET" "/rest/v1/usuarios?email=eq.$tecEmailEnc"
        if ($tec.Codigo -ne "200" -or $tec.Texto -eq "[]") {
            throw "Nao encontrado o tecnico de demo $($localDti.criado_por_email) para associar ao local."
        }
        $tecId = ($tec.Texto | ConvertFrom-Json)[0].id

        $criarLocal = Invoke-Api "POST" "/rest/v1/locais" @{
            id            = $localDti.id
            nome          = $localDti.nome
            tipo          = $localDti.tipo
            latitude      = $localDti.latitude
            longitude     = $localDti.longitude
            raio_m        = $localDti.raio_m
            criado_por_id = $tecId
            is_dti        = $localDti.is_dti
        } @("Prefer: return=representation")
        if ($criarLocal.Codigo -notin @("200", "201")) {
            throw "Erro ao criar local DTI ($($criarLocal.Codigo)): $($criarLocal.Texto)"
        }
        Write-Output "Criado local: $($localDti.id) | $($localDti.nome)"
    }

    $equip = Invoke-Api "GET" "/rest/v1/equipamentos?select=codigo"
    Write-Output "Equipamentos no catalogo: $((($equip.Texto | ConvertFrom-Json) | Measure-Object).Count)"
} finally {
    Remove-Item $tmp -ErrorAction SilentlyContinue
}
