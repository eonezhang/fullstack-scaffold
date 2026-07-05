create table app_permission (
    id bigserial primary key,
    name varchar(100) not null,
    description varchar(255),
    constraint uk_app_permission_name unique (name)
);

create table app_role (
    id bigserial primary key,
    name varchar(100) not null,
    description varchar(255),
    constraint uk_app_role_name unique (name)
);

create table app_user (
    id bigserial primary key,
    username varchar(100) not null,
    email varchar(200) not null,
    constraint uk_app_user_username unique (username),
    constraint uk_app_user_email unique (email)
);

create table app_role_permission (
    role_id bigint not null,
    permission_id bigint not null,
    primary key (role_id, permission_id),
    constraint fk_app_role_permission_role
        foreign key (role_id) references app_role (id) on delete cascade,
    constraint fk_app_role_permission_permission
        foreign key (permission_id) references app_permission (id) on delete cascade
);

create table app_user_role (
    user_id bigint not null,
    role_id bigint not null,
    primary key (user_id, role_id),
    constraint fk_app_user_role_user
        foreign key (user_id) references app_user (id) on delete cascade,
    constraint fk_app_user_role_role
        foreign key (role_id) references app_role (id) on delete cascade
);
