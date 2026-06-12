CREATE TABLE greenhouse (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(255),
    area decimal(10,2),
    status ENUM('OPEN', 'CLOSED') DEFAULT 'CLOSED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE environment (
    id INT PRIMARY KEY AUTO_INCREMENT,
    greenhouse_id INT NOT NULL,
    temp DECIMAL(5, 2),
    hum DECIMAL(5, 2),
    co2 DECIMAL(7, 2),
    light DECIMAL(7, 2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (greenhouse_id) REFERENCES greenhouse(id) ON DELETE CASCADE,
    INDEX idx_greenhouse_created (greenhouse_id, created_at DESC)
);

-- 存储过程 新增大棚及其环境信息
DELIMITER //

DROP PROCEDURE IF EXISTS AddGreenHouseWithEnvironment;
CREATE PROCEDURE AddGreenHouseWithEnvironment(
    IN gh_name VARCHAR(100),
    IN gh_address VARCHAR(255),
    IN gh_area DECIMAL(10,2),
    IN gh_status ENUM('OPEN', 'CLOSED'),
    IN en_temp DECIMAL(5,2),
    IN en_hum DECIMAL(5,2),
    IN en_co2 DECIMAL(7,2),
    IN en_light DECIMAL(7,2),
    OUT new_gh_id INT  -- 添加OUT参数返回ID
)
BEGIN
    DECLARE new_greenhouse_id INT;
    
    START TRANSACTION;
    
    -- 插入大棚信息
    INSERT INTO greenhouse (name, address, area, status)
    VALUES (gh_name, gh_address, gh_area, gh_status);
    
    -- 获取新插入的大棚ID
    SET new_greenhouse_id = LAST_INSERT_ID();
    SET new_gh_id = new_greenhouse_id;
    
    -- 插入环境信息
    INSERT INTO environment (greenhouse_id, temp, hum, co2, light)
    VALUES (new_greenhouse_id, en_temp, en_hum, en_co2, en_light);
    
    COMMIT;
END //

DELIMITER ;

-- 插入10条大棚数据
INSERT INTO greenhouse (name, address, area, status) VALUES
('阳光一号大棚', '北京市海淀区农业科技园A区1号', 250.50, 'OPEN'),
('丰收蔬菜大棚', '河北省张家口市张北县农业基地', 180.75, 'OPEN'),
('绿野生态大棚', '山东省寿光市蔬菜产业园区3号', 320.00, 'CLOSED'),
('智慧农业实验棚', '浙江省杭州市萧山区农业科技园', 150.25, 'OPEN'),
('北方果蔬基地一号', '黑龙江省哈尔滨市松北区农业园区', 420.80, 'OPEN'),
('春华秋实种植棚', '四川省成都市温江区现代农业园', 195.60, 'CLOSED'),
('四季鲜果大棚', '广东省广州市从化区生态园', 280.45, 'OPEN'),
('高原特色种植棚', '云南省昆明市呈贡区农业示范区', 175.30, 'CLOSED'),
('有机蔬菜培育棚', '江苏省南京市溧水区有机农场', 210.90, 'OPEN'),
('沙漠温室实验棚', '新疆维吾尔自治区吐鲁番市农业实验站', 380.20, 'OPEN');

-- 删除大棚及其所有环境信息
DELIMITER //

CREATE PROCEDURE DeleteGreenhouseAndEnvironments(
    IN p_greenhouse_id INT
)
BEGIN
	DELETE FROM greenhouse 
	WHERE id = p_greenhouse_id;
END //

DELIMITER ;

-- 插入数条环境信息
INSERT INTO environment (greenhouse_id, temp, hum, co2, light, created_at) VALUES
-- greenhouse_id: 2 (2条记录)
(2, 22.50, 65.20, 450.00, 850.50, '2024-01-15 08:30:00'),
(2, 24.80, 62.50, 420.50, 920.75, '2024-01-16 14:45:00'),

-- greenhouse_id: 3 (2条记录)
(3, 20.30, 70.80, 480.25, 780.30, '2024-01-17 09:15:00'),
(3, 26.10, 58.90, 395.75, 1050.25, '2024-01-18 16:20:00'),

-- greenhouse_id: 4 (2条记录)
(4, 18.75, 75.40, 510.60, 650.80, '2024-01-19 07:45:00'),
(4, 23.90, 60.25, 430.20, 980.45, '2024-01-20 13:30:00'),

-- greenhouse_id: 5 (2条记录)
(5, 21.60, 68.70, 465.80, 890.20, '2024-01-21 10:00:00'),
(5, 25.40, 55.90, 410.30, 1100.75, '2024-01-22 17:15:00'),

-- greenhouse_id: 6 (2条记录)
(6, 19.80, 72.60, 495.40, 720.90, '2024-01-23 08:45:00'),
(6, 24.20, 59.80, 425.60, 960.30, '2024-01-24 15:30:00'),

-- greenhouse_id: 7 (2条记录)
(7, 22.90, 64.30, 440.90, 875.60, '2024-01-25 11:20:00'),
(7, 27.30, 52.40, 385.20, 1150.40, '2024-01-26 18:45:00'),

-- greenhouse_id: 8 (2条记录)
(8, 17.95, 77.80, 525.75, 600.25, '2024-01-27 06:30:00'),
(8, 23.10, 61.70, 435.40, 940.80, '2024-01-28 14:10:00'),

-- greenhouse_id: 9 (1条记录)
(9, 20.45, 71.20, 490.10, 810.60, '2024-01-29 09:45:00'),

-- greenhouse_id: 10 (2条记录)
(10, 21.80, 67.50, 455.30, 905.20, '2024-01-30 12:00:00'),
(10, 26.70, 54.10, 400.80, 1075.90, '2024-01-31 19:30:00'),

-- greenhouse_id: 11 (2条记录)
(11, 19.20, 73.90, 505.20, 695.40, '2024-02-01 07:15:00'),
(11, 24.60, 58.30, 415.90, 995.70, '2024-02-02 15:50:00'),

-- greenhouse_id: 12 (1条记录)
(12, 22.10, 66.80, 445.70, 860.10, '2024-02-03 10:40:00');