create table graph_user
(
    id          bigint auto_increment comment '用户ID'
        primary key,
    username    varchar(30)                        not null comment '用户名',
    nickname    varchar(30)                        not null comment '昵称',
    email       varchar(50)                        null comment '邮箱',
    password    varchar(100)                       not null comment '密码（BCrypt加密）',
    avatar      varchar(255)                       null comment '头像URL',
    status      tinyint  default 0                 null comment '状态：0-正常，1-禁用',
    visitor     tinyint  default 0                 null comment '是否游客：0-普通用户，1-游客',
    tenant_id   bigint   default 1                 null comment '租户ID',
    deleted     tinyint  default 0                 null comment '逻辑删除：0-未删除，1-已删除',
    create_time datetime default CURRENT_TIMESTAMP null comment '创建时间',
    update_time datetime default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint idx_username
        unique (username)
)
    comment '图谱用户表';

create index idx_nickname
    on graph_user (nickname);

