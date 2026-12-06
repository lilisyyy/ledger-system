-- ============================================================
-- 管理员端增量脚本（用于已经导入过 schema.sql 的旧数据库）
-- 执行方式：IDEA / Navicat / MySQL 命令行中对 ledger_db 执行本文件
-- 执行后新增管理员账号：admin / <your-password>
-- 本脚本可重复执行，不会删除任何现有用户与账务数据
-- ============================================================
USE ledger_db;

-- MySQL 不支持 ADD COLUMN IF NOT EXISTS，用 information_schema 判断后动态执行
SET @db := DATABASE();

SET @sql := (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS
         WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'role'),
  'SELECT 1',
  "ALTER TABLE sys_user ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT 'USER普通用户 / ADMIN管理员'"
));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql := (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS
         WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'enabled'),
  'SELECT 1',
  "ALTER TABLE sys_user ADD COLUMN enabled TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 / 0停用'"
));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS sys_admin_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  admin_id BIGINT NOT NULL,
  admin_name VARCHAR(50),
  operation VARCHAR(50),
  target VARCHAR(100),
  detail VARCHAR(255),
  ip VARCHAR(64),
  created_at DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 历史用户补齐默认值
UPDATE sys_user SET role = 'USER' WHERE role IS NULL OR role = '';
UPDATE sys_user SET enabled = 1 WHERE enabled IS NULL;

-- 新增/修复管理员账号（BCrypt 对应明文 <your-password>）
INSERT INTO sys_user (username, password, nickname, email, role, enabled, created_at, updated_at)
SELECT 'admin', '$2b$10$kwxPKDuvy1i6nqIFd9xL/eP2Yjd4q3f8nlxGaY0CQVDJn9MzurOWK',
       '系统管理员', 'admin@ledger.local', 'ADMIN', 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username = 'admin');
