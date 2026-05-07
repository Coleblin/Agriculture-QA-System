create table graph_user_role
(
    id        bigint auto_increment comment '主键ID'
        primary key,
    user_id   bigint           not null comment '用户ID',
    role_id   bigint           not null comment '角色ID',
    tenant_id bigint default 1 null comment '租户ID'
)
    comment '用户角色关联表';

create index idx_role_id
    on graph_user_role (role_id);

create index idx_user_id
    on graph_user_role (user_id);

