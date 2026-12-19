create table users (
                       id bigint generated always as identity primary key,
                       email text not null unique,
                       password_hash text not null,
                       created_at timestamptz not null default now()
);
create table projects (
                          id bigint generated always as identity primary key,
                          user_id bigint not null references users on delete cascade,
                          name varchar(100) not null,
                          status varchar(20) not null check (status in ('ACTIVE','PAUSED','DONE')),
                          version int not null default 0,
                          created_at timestamptz not null default now()
);
create index on projects (user_id, status);
create table tasks (
                       id bigint generated always as identity primary key,
                       project_id bigint not null references projects on delete cascade,
                       title varchar(200) not null,
                       completed_at timestamptz
);
create index on tasks (project_id);
create table learning_goals (
                                id bigint generated always as identity primary key,
                                user_id bigint not null references users on delete cascade,
                                name varchar(100) not null,
                                weekly_target_hours int not null check (weekly_target_hours > 0)
);
create index on learning_goals (user_id);
create table study_sessions (
                                id bigint generated always as identity primary key,
                                goal_id bigint not null references learning_goals on delete cascade,
                                studied_on date not null,
                                minutes int not null check (minutes > 0)
);
create index on study_sessions (goal_id, studied_on);