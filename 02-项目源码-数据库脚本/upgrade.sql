-- 升级脚本：移除角色权限表，新增医院信息表和操作日志表
-- 执行前请备份

-- 删除角色相关表
DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_role;

-- 新增医院信息表（不含已废弃的 specialties 字段）
CREATE TABLE IF NOT EXISTS hospital_info (
    id BIGINT NOT NULL AUTO_INCREMENT,
    hospital_name VARCHAR(100) NOT NULL,
    address VARCHAR(255),
    phone VARCHAR(20),
    description VARCHAR(1000),
    hospital_level VARCHAR(50),
    status INT DEFAULT 1,
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 新增操作日志表
CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT,
    username VARCHAR(50),
    operation VARCHAR(100),
    target_type VARCHAR(50),
    target_id BIGINT,
    detail VARCHAR(500),
    ip_address VARCHAR(50),
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入默认医院数据
INSERT INTO hospital_info (hospital_name, address, phone, description, hospital_level) VALUES
(N'人民医院', N'市中心人民路100号', '010-12345678', N'综合性三甲医院，拥有先进的医疗设备和专业的医疗团队', N'三级甲等'),
(N'中心医院', N'城北新区建设路200号', '010-87654321', N'以心血管和神经科为特色的综合性医院', N'三级甲等'),
(N'妇幼保健院', N'城西健康路50号', '010-56781234', N'专注妇幼健康的专科医院', N'三级乙等')
ON DUPLICATE KEY UPDATE hospital_name=VALUES(hospital_name);

-- 为 schedule_info 表新增 hospital_id 列，支持排班与医院的直接关联
-- MySQL 5.7 兼容写法：先检查列是否存在
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hospital_db' AND TABLE_NAME='schedule_info' AND COLUMN_NAME='hospital_id');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE schedule_info ADD COLUMN hospital_id BIGINT COMMENT ''医院ID'' AFTER department_id', 'SELECT ''hospital_id already exists''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
ALTER TABLE schedule_info ADD CONSTRAINT fk_schedule_hospital FOREIGN KEY (hospital_id) REFERENCES hospital_info(id);

-- 回填历史排班数据的 hospital_id（通过医生表推导）
UPDATE schedule_info s
JOIN hospital_doctor d ON s.doctor_id = d.id
SET s.hospital_id = d.hospital_id
WHERE s.hospital_id IS NULL;

-- 创建医院-科室关联表（多对多关系，替代已废弃的 specialties 字段）
CREATE TABLE IF NOT EXISTS hospital_dept_link (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '关联ID',
    hospital_id BIGINT NOT NULL COMMENT '医院ID',
    department_id BIGINT NOT NULL COMMENT '科室ID',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_hosp_dept (hospital_id, department_id),
    CONSTRAINT fk_link_hospital FOREIGN KEY (hospital_id) REFERENCES hospital_info(id),
    CONSTRAINT fk_link_department FOREIGN KEY (department_id) REFERENCES hospital_department(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='医院科室关联表';

-- 插入默认医院-科室关联数据
INSERT IGNORE INTO hospital_dept_link (hospital_id, department_id) VALUES
(1, 1), (1, 2), (1, 5),
(2, 1), (2, 4),
(3, 3), (3, 4);

-- 清理 hospital_info 表中已废弃的 specialties 字段（MySQL 5.7 兼容写法）
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='hospital_db' AND TABLE_NAME='hospital_info' AND COLUMN_NAME='specialties');
SET @sql = IF(@col_exists = 1, 'ALTER TABLE hospital_info DROP COLUMN specialties', 'SELECT ''specialties already removed''');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;