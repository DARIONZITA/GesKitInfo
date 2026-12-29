-- GesKitInfo (B1-09): catálogo de equipamentos e locais para a demo,
-- conforme docs/modelo-banco-de-dados.md (secções 3, 10 e 11).
-- Os utilizadores de demo (técnico e solicitante) e o local DTI são criados
-- por supabase/seed-demo.ps1, porque as contas vivem no Supabase Auth.

create table if not exists public.equipamentos (
    codigo        text primary key,
    nome          text not null,
    categoria     text not null,
    numero_serie  text not null,
    icone         text,
    observacoes   text,
    ativo         boolean not null default true
);

create table if not exists public.locais (
    id            text primary key,
    nome          text not null,
    tipo          text not null check (tipo in ('GPS', 'WIFI')),
    latitude      double precision,
    longitude     double precision,
    raio_m        double precision,
    criado_por_id uuid references public.usuarios(id) on delete set null,
    criado_em     timestamptz not null default now(),
    is_dti        boolean not null default false
);

create table if not exists public.local_ssids (
    id       bigint generated always as identity primary key,
    local_id text not null references public.locais(id) on delete cascade,
    ssid     text not null,
    unique (local_id, ssid)
);

alter table public.equipamentos enable row level security;
alter table public.locais enable row level security;
alter table public.local_ssids enable row level security;

-- Catálogo de demonstração (idempotente; não apaga nem altera registos existentes).
insert into public.equipamentos (codigo, nome, categoria, numero_serie, icone, observacoes) values
    ('EQ-1001', 'Portátil Dell Latitude 5420',         'Computador portátil', 'DL5420-001',   'laptop',    'Inclui carregador e mala de transporte'),
    ('EQ-1002', 'Portátil Lenovo ThinkPad E14',        'Computador portátil', 'LNE14-002',    'laptop',    'Inclui carregador'),
    ('EQ-1003', 'Projector Epson EB-X49',              'Projector',           'EPX49-003',    'projector', 'Inclui cabo HDMI e telecomando'),
    ('EQ-1004', 'Monitor Dell 24" P2419H',             'Periférico',          'DLP24-004',    'monitor',   'Inclui cabo HDMI'),
    ('EQ-1005', 'Teclado e rato sem fios Logitech',    'Periférico',          'LGTMK-005',    'keyboard',  null),
    ('EQ-1006', 'Cabo HDMI 2 m',                       'Cabo',                'HDMI2M-006',   'cable',     null),
    ('EQ-1007', 'Adaptador USB-C para HDMI',           'Acessório',           'USBC-HDMI-007','adapter',   null),
    ('EQ-1008', 'Tablet gráfica Wacom Intuos S',       'Periférico',          'WCM-S-008',    'tablet',    'Inclui caneta')
on conflict (codigo) do nothing;
