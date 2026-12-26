create table refresh_tokens (
                                id bigint generated always as identity primary key,
                                user_id bigint not null references users on delete cascade,
                                family_id uuid not null,
                                token_hash varchar(64) not null unique,
                                expires_at timestamptz not null,
                                revoked_at timestamptz,
                                created_at timestamptz not null default now()
);
create index on refresh_tokens (user_id);
create index on refresh_tokens (family_id);