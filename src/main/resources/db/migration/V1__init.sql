create extension if not exists "uuid-ossp";
create table if not exists users (
  id uuid primary key default uuid_generate_v4(),
  email varchar(255) not null unique,
  password_hash varchar(100) not null,
  full_name varchar(255),
  created_at timestamptz not null default now(),
  updated_at timestamptz
);
