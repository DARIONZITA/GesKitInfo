-- GesKitInfo (Etapa 3): base de utilizadores, sessões e departamentos
-- O servidor Spring Boot acede via service_role; o cliente Android não acede diretamente.

create table if not exists public.departamentos (
    codigo text primary key,
    nome   text not null
);

insert into public.departamentos (codigo, nome) values
    ('EINF', 'Engenharia Informática'),
    ('EELE', 'Engenharia Electrotécnica'),
    ('EMEC', 'Engenharia Mecânica'),
    ('EQUI', 'Engenharia Química'),
    ('ECIV', 'Engenharia Civil'),
    ('GEO',  'Geociências'),
    ('ARQ',  'Arquitectura'),
    ('CEG',  'Ciências Económicas e Gestão'),
    ('CSH',  'Ciências Sociais e Humanas'),
    ('BIB',  'Biblioteca'),
    ('SEC',  'Secretaria Académica'),
    ('DTI',  'DTI')
on conflict (codigo) do nothing;

-- O id é o mesmo UUID criado no Supabase Auth (auth.users).
-- Não existe senha_hash: as credenciais ficam apenas no Supabase Auth.
create table if not exists public.usuarios (
    id                  uuid primary key references auth.users(id) on delete cascade,
    nome                text not null,
    email               text not null unique,
    departamento_codigo text references public.departamentos(codigo),
    perfil              text not null default 'SOLICITANTE'
                        check (perfil in ('SOLICITANTE', 'TECNICO')),
    google              boolean not null default false,
    criado_em           timestamptz not null default now()
);

-- Sessões geridas pelo servidor; o cliente envia o id no header X-Session-Id.
create table if not exists public.sessoes (
    id               text primary key,
    usuario_id       uuid not null references public.usuarios(id) on delete cascade,
    criado_em        timestamptz not null default now(),
    encerrado_em     timestamptz,
    ultimo_acesso_em timestamptz not null default now()
);

create index if not exists idx_sessoes_usuario on public.sessoes (usuario_id);

-- Sem acesso direto anon/authenticated: só o servidor (service_role) lê e escreve.
alter table public.departamentos enable row level security;
alter table public.usuarios enable row level security;
alter table public.sessoes enable row level security;
