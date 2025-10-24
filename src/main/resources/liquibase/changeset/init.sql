create table notification_task(
id uuid primary key,
chat_id bigint unique not null
)
