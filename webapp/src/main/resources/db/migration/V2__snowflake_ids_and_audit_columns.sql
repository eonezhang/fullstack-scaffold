alter table app_permission
    alter column id drop default;

alter table app_role
    alter column id drop default;

alter table app_user
    alter column id drop default;

drop sequence if exists app_permission_id_seq;
drop sequence if exists app_role_id_seq;
drop sequence if exists app_user_id_seq;

alter table app_permission
    add column created_at timestamp with time zone not null default current_timestamp,
    add column updated_at timestamp with time zone not null default current_timestamp;

alter table app_role
    add column created_at timestamp with time zone not null default current_timestamp,
    add column updated_at timestamp with time zone not null default current_timestamp;

alter table app_user
    add column created_at timestamp with time zone not null default current_timestamp,
    add column updated_at timestamp with time zone not null default current_timestamp;
