create table identity_account (
    id            uuid primary key default uuidv7(),
    name          text        not null,
    password_hash text        not null,
    administrator boolean     not null,
    created_at    timestamptz not null default now()
);

create unique index identity_account_name on identity_account (lower(name));

-- The two tables below belong to Spring Session. Only their names are ours.
create table identity_session (
    primary_id            char(36) primary key,
    session_id            char(36) not null,
    creation_time         bigint   not null,
    last_access_time      bigint   not null,
    max_inactive_interval int      not null,
    expiry_time           bigint   not null,
    principal_name        varchar(100)
);

create unique index identity_session_id on identity_session (session_id);
create index identity_session_expiry on identity_session (expiry_time);
create index identity_session_principal on identity_session (principal_name);

create table identity_session_attributes (
    session_primary_id char(36)     not null references identity_session on delete cascade,
    attribute_name     varchar(200) not null,
    attribute_bytes    bytea        not null,
    primary key (session_primary_id, attribute_name)
);
