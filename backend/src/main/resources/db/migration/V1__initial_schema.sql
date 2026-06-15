create table users (
    id uuid primary key,
    email varchar(255) not null unique,
    username varchar(255) not null unique,
    password_hash varchar(255) not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table conversations (
    id uuid primary key,
    user_id uuid not null references users(id),
    title varchar(255) not null,
    last_message text not null,
    is_pinned boolean not null default false,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    deleted_at timestamp with time zone
);

create index idx_conversations_user_updated
    on conversations(user_id, updated_at desc);

create table messages (
    id uuid primary key,
    conversation_id uuid not null references conversations(id),
    role varchar(32) not null,
    content text not null,
    status varchar(32) not null,
    created_at timestamp with time zone not null
);

create index idx_messages_conversation_created
    on messages(conversation_id, created_at asc);

create table llm_request_logs (
    id uuid primary key,
    user_id uuid references users(id),
    conversation_id uuid references conversations(id),
    provider varchar(64),
    model varchar(128),
    status varchar(32) not null,
    error_message text,
    created_at timestamp with time zone not null
);
