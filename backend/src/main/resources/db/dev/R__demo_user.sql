insert into users (email, password_hash)
values ('demo@devtrack.local', 'not-a-real-hash')
    on conflict (email) do nothing;