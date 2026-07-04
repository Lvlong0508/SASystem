-- 创建用户表
drop table if exists t_user;
create table t_user (
    id          INT             PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(45)     NOT NULL,
    password    VARCHAR(80)     NOT NULL,
    role        VARCHAR(45)     NOT NULL,
    salt        VARCHAR(45)     NOT NULL,
    phone       VARCHAR(45)     NOT NULL DEFAULT '',
    address     VARCHAR(45)     NOT NULL DEFAULT '',
    created_at  TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
