-- 预警规则
CREATE TABLE `alert_rule` (
  `id` int NOT NULL AUTO_INCREMENT,
  `rule_name` varchar(50) NOT NULL COMMENT '规则名称',
  `greenhouse_id` int NOT NULL COMMENT '关联的大棚 ID',
  `metric` varchar(20) NOT NULL COMMENT '监测指标 (temp/hum/co2/light)',
  `min` decimal(10,2) NOT NULL COMMENT '最小值',
  `max` decimal(10,2) NOT NULL COMMENT '最大值',
  `level` varchar(10) NOT NULL COMMENT '预警级别 (YELLOW/ORANGE/RED)',
  `enabled` int not null DEFAULT 0 COMMENT '是否启用 (1=启用，0=禁用)',
  PRIMARY KEY (`id`),
  KEY `fk_alert_greenhouse` (`greenhouse_id`),
  CONSTRAINT `fk_alert_greenhouse` FOREIGN KEY (`greenhouse_id`) REFERENCES `greenhouse`(`id`) ON DELETE CASCADE
);

-- 预警记录
CREATE TABLE `alert_log` (
  `id` int NOT NULL AUTO_INCREMENT,
  `environment_id` int NOT NULL COMMENT '关联environment表ID',
  `rule_id` int NOT NULL COMMENT '关联alert_rule表ID',
  `alert_level` varchar(10) NOT NULL COMMENT '预警级别',
  `alert_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '预警时间',
  `is_resolved` int not null DEFAULT 0 COMMENT '是否已处理(0=未处理,1=已处理)',
  PRIMARY KEY (`id`),
  KEY `fk_environment_id` (`environment_id`),
  KEY `fk_rule_id` (`rule_id`),
  CONSTRAINT `fk_environment_id` FOREIGN KEY (`environment_id`) REFERENCES `environment`(`id`),
  CONSTRAINT `fk_rule_id` FOREIGN KEY (`rule_id`) REFERENCES `alert_rule`(`id`)
);

INSERT INTO `alert_rule` (`rule_name`,`greenhouse_id`, `metric`, `min`, `max`, `level`, `enabled`)
VALUES ('高温黄色预警', 2,'temp', 30.00, 35.00,'YELLOW', 1);