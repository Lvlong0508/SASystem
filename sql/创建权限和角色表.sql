-- 创建三个表
drop table if exists t_permission;
create table t_permission(
	id INT PRIMARY KEY AUTO_INCREMENT,
    permission VARCHAR(100) NOT NULL UNIQUE
);

drop table if exists t_role;
create table t_role(
	id INT PRIMARY KEY AUTO_INCREMENT,
    role VARCHAR(100) NOT NULL UNIQUE
);

DROP TABLE IF EXISTS t_role_permission;
CREATE TABLE t_role_permission (
    role_id INT NOT NULL,
    permission_id INT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_role
        FOREIGN KEY (role_id) REFERENCES t_role(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_permission
        FOREIGN KEY (permission_id) REFERENCES t_permission(id)
        ON DELETE CASCADE
);

-- 插入数据
INSERT INTO t_permission(permission)
VALUES ('read'), ('add'), ('delete'), ('update');

INSERT INTO t_role(role)
VALUES ('user'), ('admin');

INSERT INTO t_role_permission(role_id, permission_id)
VALUES (1,1), (2,1), (2,2), (2,3), (2,4);