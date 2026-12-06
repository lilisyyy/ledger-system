-- ============================================================
-- 个人复式记账与消费分析系统 —— 全量数据库脚本（三合一，唯一 SQL 文件）
-- 本文件已整合原 schema.sql + admin-migration.sql + test02-seed.sql 的全部内容：
--   【一】建库 8 张表（含管理员端 role/enabled 字段与 sys_admin_log 日志表）
--   【二】三个账号：test01（大学生）、admin（管理员）、test02（在职研究生）
--   【三】test01 与 test02 两套完整演示账务数据
-- 执行方式：IDEA / Navicat / MySQL 命令行，对 ledger_db 执行本文件即可
-- 可重复执行：开头会清空演示数据后重建，结果始终一致
-- ============================================================
-- 【一】建库建表
CREATE DATABASE IF NOT EXISTS ledger_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ledger_db;

CREATE TABLE IF NOT EXISTS sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  nickname VARCHAR(50),
  avatar VARCHAR(255),
  email VARCHAR(100),
  role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT 'USER普通用户 / ADMIN管理员',
  enabled TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 / 0停用',
  created_at DATETIME,
  updated_at DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 管理员端：操作日志表（原 admin-migration.sql 的内容已并入此处）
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

CREATE TABLE IF NOT EXISTS acc_account (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  name VARCHAR(50) NOT NULL,
  type VARCHAR(20) NOT NULL COMMENT 'ASSET/LIABILITY/EQUITY/INCOME/EXPENSE',
  balance DECIMAL(14,2) DEFAULT 0,
  enabled TINYINT DEFAULT 1,
  remark VARCHAR(200),
  created_at DATETIME,
  updated_at DATETIME,
  KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS acc_voucher (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  voucher_date DATE NOT NULL,
  remark VARCHAR(200),
  attachment VARCHAR(255),
  created_at DATETIME,
  updated_at DATETIME,
  KEY idx_user_date (user_id, voucher_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS acc_voucher_entry (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  voucher_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  account_id BIGINT NOT NULL,
  account_name VARCHAR(50),
  direction VARCHAR(10) NOT NULL COMMENT 'DEBIT/CREDIT',
  amount DECIMAL(14,2) NOT NULL,
  summary VARCHAR(200),
  KEY idx_voucher (voucher_id), KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS acc_category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  name VARCHAR(50) NOT NULL,
  type VARCHAR(20) NOT NULL COMMENT 'INCOME/EXPENSE',
  enabled TINYINT DEFAULT 1,
  created_at DATETIME,
  KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS acc_tag (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  name VARCHAR(50) NOT NULL,
  KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS acc_voucher_tag (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  voucher_id BIGINT NOT NULL,
  tag_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  KEY idx_voucher (voucher_id), KEY idx_tag (tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS acc_budget (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  category_id BIGINT NOT NULL,
  month VARCHAR(7) NOT NULL,
  amount DECIMAL(14,2) NOT NULL,
  KEY idx_user_month (user_id, month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- 【二】账号数据（原 admin-migration.sql 的 admin 账号已并入下面的 sys_user 插入）
-- 账号 test01 / <your-password>  nickname=test1   2026-09~12 大学生一学期账单（49 张凭证）
-- 账号 admin  / <your-password>  系统管理员       ADMIN 角色
-- 账号 test02 / <your-password>  nickname=test2 2026-09~12 在职研究生账单（20 张凭证）
-- 全部账号密码均为 <your-password>（BCrypt 明文），三个账号数据互相隔离
-- ============================================================
DELETE FROM acc_voucher_tag;
DELETE FROM acc_voucher_entry;
DELETE FROM acc_voucher;
DELETE FROM acc_budget;
DELETE FROM acc_tag;
DELETE FROM acc_category;
DELETE FROM acc_account;
DELETE FROM sys_user;

INSERT INTO sys_user (id, username, password, nickname, avatar, email, role, enabled, created_at, updated_at) VALUES
  (1, 'test01', '$2b$10$kwxPKDuvy1i6nqIFd9xL/eP2Yjd4q3f8nlxGaY0CQVDJn9MzurOWK', 'test1', NULL, 'student2026@example.com', 'USER', 1, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (2, 'admin',  '$2b$10$kwxPKDuvy1i6nqIFd9xL/eP2Yjd4q3f8nlxGaY0CQVDJn9MzurOWK', '系统管理员', NULL, 'admin@ledger.local', 'ADMIN', 1, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (3, 'test02', '$2b$10$kwxPKDuvy1i6nqIFd9xL/eP2Yjd4q3f8nlxGaY0CQVDJn9MzurOWK', 'test2', NULL, 'test02@example.com', 'USER', 1, '2026-12-01 10:00:00', '2026-12-01 10:00:00');

-- ===== 演示数据（普通大学生一学期） =====
DELETE FROM acc_voucher_tag; DELETE FROM acc_voucher_entry; DELETE FROM acc_voucher;
DELETE FROM acc_budget; DELETE FROM acc_category; DELETE FROM acc_tag; DELETE FROM acc_account;

INSERT INTO acc_account (id,user_id,name,type,balance,enabled,remark,created_at,updated_at) VALUES
  (1, 1, '现金', 'ASSET', 0.0, 1, '大学生日常记账演示', '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (2, 1, '银行卡', 'ASSET', 3450.0, 1, '大学生日常记账演示', '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (3, 1, '微信钱包', 'ASSET', 132.5, 1, '大学生日常记账演示', '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (4, 1, '支付宝', 'ASSET', 215.9, 1, '大学生日常记账演示', '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (5, 1, '花呗', 'LIABILITY', 0.0, 1, '大学生日常记账演示', '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (6, 1, '信用卡', 'LIABILITY', 0.0, 1, '大学生日常记账演示', '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (7, 1, '净资产', 'EQUITY', 0.0, 1, '大学生日常记账演示', '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (8, 1, '其他收入', 'INCOME', 0.0, 1, '大学生日常记账演示', '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (9, 1, '红包收入', 'INCOME', 0.0, 1, '大学生日常记账演示', '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (10, 1, '兼职收入', 'INCOME', 1450.0, 1, '大学生日常记账演示', '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (11, 1, '餐饮支出', 'EXPENSE', 2173.0, 1, '大学生日常记账演示', '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (12, 1, '交通支出', 'EXPENSE', 142.5, 1, '大学生日常记账演示', '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (13, 1, '购物支出', 'EXPENSE', 592.4, 1, '大学生日常记账演示', '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (14, 1, '生活费收入', 'INCOME', 6300.0, 1, '大学生日常记账演示', '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (15, 1, '奖学金收入', 'INCOME', 1000.0, 1, '大学生日常记账演示', '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (16, 1, '学习支出', 'EXPENSE', 491.7, 1, '大学生日常记账演示', '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (17, 1, '住宿支出', 'EXPENSE', 1200.0, 1, '大学生日常记账演示', '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (18, 1, '娱乐支出', 'EXPENSE', 202.0, 1, '大学生日常记账演示', '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (19, 1, '通讯支出', 'EXPENSE', 150.0, 1, '大学生日常记账演示', '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_category (id,user_id,name,type,enabled,created_at) VALUES
  (1, 1, '餐饮支出', 'EXPENSE', 1, '2026-12-01 10:00:00'),
  (2, 1, '交通支出', 'EXPENSE', 1, '2026-12-01 10:00:00'),
  (3, 1, '购物支出', 'EXPENSE', 1, '2026-12-01 10:00:00'),
  (4, 1, '学习支出', 'EXPENSE', 1, '2026-12-01 10:00:00'),
  (5, 1, '住宿支出', 'EXPENSE', 1, '2026-12-01 10:00:00'),
  (6, 1, '娱乐支出', 'EXPENSE', 1, '2026-12-01 10:00:00'),
  (7, 1, '通讯支出', 'EXPENSE', 1, '2026-12-01 10:00:00'),
  (8, 1, '生活费收入', 'INCOME', 1, '2026-12-01 10:00:00'),
  (9, 1, '兼职收入', 'INCOME', 1, '2026-12-01 10:00:00'),
  (10, 1, '奖学金收入', 'INCOME', 1, '2026-12-01 10:00:00');
INSERT INTO acc_tag (id,user_id,name) VALUES
  (1, 1, '日常'),
  (2, 1, '固定支出'),
  (3, 1, '学习'),
  (4, 1, '兼职');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES
  (1, 1, '2026-09-01', '转入微信零钱', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (2, 1, '2026-09-01', '转入支付宝', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (3, 1, '2026-10-01', '转入微信零钱', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (4, 1, '2026-10-01', '转入支付宝', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (5, 1, '2026-11-01', '转入微信零钱', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (6, 1, '2026-11-01', '转入支付宝', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (7, 1, '2026-12-01', '转入微信零钱', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (8, 1, '2026-12-01', '转入支付宝', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (9, 1, '2026-09-01', '秋季生活费', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (10, 1, '2026-09-28', '校内兼职', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (11, 1, '2026-10-01', '10月生活费', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (12, 1, '2026-10-30', '家教兼职', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (13, 1, '2026-11-01', '11月生活费', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (14, 1, '2026-11-28', '家教兼职', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (15, 1, '2026-12-01', '12月生活费', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (16, 1, '2026-12-01', '优秀学生奖学金', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (17, 1, '2026-12-02', '校内兼职', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (18, 1, '2026-09-02', '住宿费', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (19, 1, '2026-09-07', '第一周食堂餐饮', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (20, 1, '2026-09-14', '第二周食堂餐饮', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (21, 1, '2026-09-21', '第三周食堂餐饮', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (22, 1, '2026-09-30', '第四周食堂餐饮', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (23, 1, '2026-10-05', '第一周食堂餐饮', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (24, 1, '2026-10-12', '第二周食堂餐饮', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (25, 1, '2026-10-19', '第三周食堂餐饮', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (26, 1, '2026-10-26', '第四周食堂餐饮', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (27, 1, '2026-11-03', '第一周食堂餐饮', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (28, 1, '2026-11-12', '第二周食堂餐饮', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (29, 1, '2026-11-19', '第三周食堂餐饮', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (30, 1, '2026-11-26', '第四周食堂餐饮', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (31, 1, '2026-12-01', '食堂餐饮', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (32, 1, '2026-09-04', '教材资料', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (33, 1, '2026-10-08', '打印资料', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (34, 1, '2026-11-10', '学习资料', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (35, 1, '2026-12-02', '复习资料', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (36, 1, '2026-09-10', '公交卡充值', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (37, 1, '2026-10-15', '地铁出行', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (38, 1, '2026-11-15', '打车出行', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (39, 1, '2026-12-02', '公交出行', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (40, 1, '2026-09-18', '日用购物', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (41, 1, '2026-10-20', '换季购物', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (42, 1, '2026-11-21', '日用购物', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (43, 1, '2026-12-02', '日常购物', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (44, 1, '2026-09-25', '周末电影', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (45, 1, '2026-10-28', '周末娱乐', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (46, 1, '2026-11-27', '周末娱乐', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (47, 1, '2026-09-22', '话费充值', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (48, 1, '2026-10-22', '话费充值', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00'),
  (49, 1, '2026-11-22', '话费充值', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES
  (1, 1, 1, 3, '微信钱包', 'DEBIT', 800, '银行卡转微信'),
  (2, 1, 1, 2, '银行卡', 'CREDIT', 800, '银行卡转微信'),
  (3, 2, 1, 4, '支付宝', 'DEBIT', 500, '银行卡转支付宝'),
  (4, 2, 1, 2, '银行卡', 'CREDIT', 500, '银行卡转支付宝'),
  (5, 3, 1, 3, '微信钱包', 'DEBIT', 800, '银行卡转微信'),
  (6, 3, 1, 2, '银行卡', 'CREDIT', 800, '银行卡转微信'),
  (7, 4, 1, 4, '支付宝', 'DEBIT', 400, '银行卡转支付宝'),
  (8, 4, 1, 2, '银行卡', 'CREDIT', 400, '银行卡转支付宝'),
  (9, 5, 1, 3, '微信钱包', 'DEBIT', 800, '银行卡转微信'),
  (10, 5, 1, 2, '银行卡', 'CREDIT', 800, '银行卡转微信'),
  (11, 6, 1, 4, '支付宝', 'DEBIT', 400, '银行卡转支付宝'),
  (12, 6, 1, 2, '银行卡', 'CREDIT', 400, '银行卡转支付宝'),
  (13, 7, 1, 3, '微信钱包', 'DEBIT', 300, '银行卡转微信'),
  (14, 7, 1, 2, '银行卡', 'CREDIT', 300, '银行卡转微信'),
  (15, 8, 1, 4, '支付宝', 'DEBIT', 100, '银行卡转支付宝'),
  (16, 8, 1, 2, '银行卡', 'CREDIT', 100, '银行卡转支付宝'),
  (17, 9, 1, 2, '银行卡', 'DEBIT', 1800, '父母转账'),
  (18, 9, 1, 14, '生活费收入', 'CREDIT', 1800, '父母转账'),
  (19, 10, 1, 2, '银行卡', 'DEBIT', 350, '图书馆勤工俭学'),
  (20, 10, 1, 10, '兼职收入', 'CREDIT', 350, '图书馆勤工俭学'),
  (21, 11, 1, 2, '银行卡', 'DEBIT', 1500, '父母转账'),
  (22, 11, 1, 14, '生活费收入', 'CREDIT', 1500, '父母转账'),
  (23, 12, 1, 2, '银行卡', 'DEBIT', 420, '周末家教'),
  (24, 12, 1, 10, '兼职收入', 'CREDIT', 420, '周末家教'),
  (25, 13, 1, 2, '银行卡', 'DEBIT', 1500, '父母转账'),
  (26, 13, 1, 14, '生活费收入', 'CREDIT', 1500, '父母转账'),
  (27, 14, 1, 2, '银行卡', 'DEBIT', 480, '周末家教'),
  (28, 14, 1, 10, '兼职收入', 'CREDIT', 480, '周末家教'),
  (29, 15, 1, 2, '银行卡', 'DEBIT', 1500, '父母转账'),
  (30, 15, 1, 14, '生活费收入', 'CREDIT', 1500, '父母转账'),
  (31, 16, 1, 2, '银行卡', 'DEBIT', 1000, '校级三等奖学金'),
  (32, 16, 1, 15, '奖学金收入', 'CREDIT', 1000, '校级三等奖学金'),
  (33, 17, 1, 2, '银行卡', 'DEBIT', 200, '图书馆勤工俭学'),
  (34, 17, 1, 10, '兼职收入', 'CREDIT', 200, '图书馆勤工俭学'),
  (35, 18, 1, 17, '住宿支出', 'DEBIT', 1200, '本学期住宿费'),
  (36, 18, 1, 2, '银行卡', 'CREDIT', 1200, '本学期住宿费'),
  (37, 19, 1, 11, '餐饮支出', 'DEBIT', 152.5, '第一周食堂餐饮'),
  (38, 19, 1, 3, '微信钱包', 'CREDIT', 152.5, '第一周食堂餐饮'),
  (39, 20, 1, 11, '餐饮支出', 'DEBIT', 168, '第二周食堂餐饮'),
  (40, 20, 1, 3, '微信钱包', 'CREDIT', 168, '第二周食堂餐饮'),
  (41, 21, 1, 11, '餐饮支出', 'DEBIT', 176.5, '第三周食堂餐饮'),
  (42, 21, 1, 3, '微信钱包', 'CREDIT', 176.5, '第三周食堂餐饮'),
  (43, 22, 1, 11, '餐饮支出', 'DEBIT', 188, '第四周食堂餐饮'),
  (44, 22, 1, 3, '微信钱包', 'CREDIT', 188, '第四周食堂餐饮'),
  (45, 23, 1, 11, '餐饮支出', 'DEBIT', 182, '第一周食堂餐饮'),
  (46, 23, 1, 3, '微信钱包', 'CREDIT', 182, '第一周食堂餐饮'),
  (47, 24, 1, 11, '餐饮支出', 'DEBIT', 175.5, '第二周食堂餐饮'),
  (48, 24, 1, 3, '微信钱包', 'CREDIT', 175.5, '第二周食堂餐饮'),
  (49, 25, 1, 11, '餐饮支出', 'DEBIT', 193, '第三周食堂餐饮'),
  (50, 25, 1, 3, '微信钱包', 'CREDIT', 193, '第三周食堂餐饮'),
  (51, 26, 1, 11, '餐饮支出', 'DEBIT', 191.5, '第四周食堂餐饮'),
  (52, 26, 1, 3, '微信钱包', 'CREDIT', 191.5, '第四周食堂餐饮'),
  (53, 27, 1, 11, '餐饮支出', 'DEBIT', 178.5, '第一周食堂餐饮'),
  (54, 27, 1, 3, '微信钱包', 'CREDIT', 178.5, '第一周食堂餐饮'),
  (55, 28, 1, 11, '餐饮支出', 'DEBIT', 186, '第二周食堂餐饮'),
  (56, 28, 1, 3, '微信钱包', 'CREDIT', 186, '第二周食堂餐饮'),
  (57, 29, 1, 11, '餐饮支出', 'DEBIT', 181.5, '第三周食堂餐饮'),
  (58, 29, 1, 3, '微信钱包', 'CREDIT', 181.5, '第三周食堂餐饮'),
  (59, 30, 1, 11, '餐饮支出', 'DEBIT', 171.5, '第四周食堂餐饮'),
  (60, 30, 1, 3, '微信钱包', 'CREDIT', 171.5, '第四周食堂餐饮'),
  (61, 31, 1, 11, '餐饮支出', 'DEBIT', 28.5, '食堂餐饮'),
  (62, 31, 1, 3, '微信钱包', 'CREDIT', 28.5, '食堂餐饮'),
  (63, 32, 1, 16, '学习支出', 'DEBIT', 328.6, '教材资料'),
  (64, 32, 1, 4, '支付宝', 'CREDIT', 328.6, '教材资料'),
  (65, 33, 1, 16, '学习支出', 'DEBIT', 32.5, '打印资料'),
  (66, 33, 1, 4, '支付宝', 'CREDIT', 32.5, '打印资料'),
  (67, 34, 1, 16, '学习支出', 'DEBIT', 85.6, '学习资料'),
  (68, 34, 1, 4, '支付宝', 'CREDIT', 85.6, '学习资料'),
  (69, 35, 1, 16, '学习支出', 'DEBIT', 45, '复习资料'),
  (70, 35, 1, 4, '支付宝', 'CREDIT', 45, '复习资料'),
  (71, 36, 1, 12, '交通支出', 'DEBIT', 100, '公交卡充值'),
  (72, 36, 1, 4, '支付宝', 'CREDIT', 100, '公交卡充值'),
  (73, 37, 1, 12, '交通支出', 'DEBIT', 12, '地铁出行'),
  (74, 37, 1, 3, '微信钱包', 'CREDIT', 12, '地铁出行'),
  (75, 38, 1, 12, '交通支出', 'DEBIT', 24.5, '打车出行'),
  (76, 38, 1, 3, '微信钱包', 'CREDIT', 24.5, '打车出行'),
  (77, 39, 1, 12, '交通支出', 'DEBIT', 6, '公交出行'),
  (78, 39, 1, 3, '微信钱包', 'CREDIT', 6, '公交出行'),
  (79, 40, 1, 13, '购物支出', 'DEBIT', 89.9, '日用购物'),
  (80, 40, 1, 4, '支付宝', 'CREDIT', 89.9, '日用购物'),
  (81, 41, 1, 13, '购物支出', 'DEBIT', 268, '换季购物'),
  (82, 41, 1, 4, '支付宝', 'CREDIT', 268, '换季购物'),
  (83, 42, 1, 13, '购物支出', 'DEBIT', 156.5, '日用购物'),
  (84, 42, 1, 4, '支付宝', 'CREDIT', 156.5, '日用购物'),
  (85, 43, 1, 13, '购物支出', 'DEBIT', 78, '日常购物'),
  (86, 43, 1, 4, '支付宝', 'CREDIT', 78, '日常购物'),
  (87, 44, 1, 18, '娱乐支出', 'DEBIT', 38, '周末电影'),
  (88, 44, 1, 3, '微信钱包', 'CREDIT', 38, '周末电影'),
  (89, 45, 1, 18, '娱乐支出', 'DEBIT', 68, '周末娱乐'),
  (90, 45, 1, 3, '微信钱包', 'CREDIT', 68, '周末娱乐'),
  (91, 46, 1, 18, '娱乐支出', 'DEBIT', 96, '周末娱乐'),
  (92, 46, 1, 3, '微信钱包', 'CREDIT', 96, '周末娱乐'),
  (93, 47, 1, 19, '通讯支出', 'DEBIT', 50, '话费充值'),
  (94, 47, 1, 3, '微信钱包', 'CREDIT', 50, '话费充值'),
  (95, 48, 1, 19, '通讯支出', 'DEBIT', 50, '话费充值'),
  (96, 48, 1, 3, '微信钱包', 'CREDIT', 50, '话费充值'),
  (97, 49, 1, 19, '通讯支出', 'DEBIT', 50, '话费充值'),
  (98, 49, 1, 3, '微信钱包', 'CREDIT', 50, '话费充值');
INSERT INTO acc_voucher_tag (id,voucher_id,tag_id,user_id) VALUES
  (1, 9, 2, 1),
  (2, 10, 4, 1),
  (3, 11, 2, 1),
  (4, 12, 4, 1),
  (5, 13, 2, 1),
  (6, 14, 4, 1),
  (7, 15, 2, 1),
  (8, 16, 3, 1),
  (9, 17, 4, 1),
  (10, 18, 2, 1),
  (11, 19, 1, 1),
  (12, 20, 1, 1),
  (13, 21, 1, 1),
  (14, 22, 1, 1),
  (15, 23, 1, 1),
  (16, 24, 1, 1),
  (17, 25, 1, 1),
  (18, 26, 1, 1),
  (19, 27, 1, 1),
  (20, 28, 1, 1),
  (21, 29, 1, 1),
  (22, 30, 1, 1),
  (23, 31, 1, 1),
  (24, 32, 3, 1),
  (25, 33, 3, 1),
  (26, 34, 3, 1),
  (27, 35, 3, 1),
  (28, 36, 1, 1),
  (29, 37, 1, 1),
  (30, 38, 1, 1),
  (31, 39, 1, 1),
  (32, 40, 1, 1),
  (33, 41, 1, 1),
  (34, 42, 1, 1),
  (35, 43, 1, 1),
  (36, 44, 1, 1),
  (37, 45, 1, 1),
  (38, 46, 1, 1),
  (39, 47, 2, 1),
  (40, 48, 2, 1),
  (41, 49, 2, 1);
-- 预算按月设置：test01 每个月（2026-09 ~ 2026-12）都有餐饮/购物/学习三项预算。
-- 每月额度统一为 餐饮1000 / 购物400 / 学习500；仅 11 月餐饮设为 600，
-- 因 11 月餐饮实际支出 717.50 > 600，触发全局唯一的超支预警，其余月份均为正常。
INSERT INTO acc_budget (id,user_id,category_id,month,amount) VALUES
  (1, 1, 1, '2026-09', 1000),
  (2, 1, 3, '2026-09', 400),
  (3, 1, 4, '2026-09', 500),
  (4, 1, 1, '2026-10', 1000),
  (5, 1, 3, '2026-10', 400),
  (6, 1, 4, '2026-10', 500),
  (7, 1, 1, '2026-11', 600),
  (8, 1, 3, '2026-11', 400),
  (9, 1, 4, '2026-11', 500),
  (10, 1, 1, '2026-12', 1000),
  (11, 1, 3, '2026-12', 400),
  (12, 1, 4, '2026-12', 500);


-- ============================================================
-- 【三】test02 演示数据（原 test02-seed.sql 的内容已并入此处，user_id=3，与 test01 完全隔离）
-- 2026-09 ~ 2026-12 共 20 张凭证、40 条分录，借贷平衡
-- 资产：银行卡 6030 + 微信 1145 + 支付宝 80 = 7255
-- 收入 8650 / 支出 1395 / 结余 7255（与资产一致）
-- 所有 id 使用 1001+ 段，避免与 test01 的 1-xx 冲突
-- ============================================================
INSERT INTO acc_account (id,user_id,name,type,balance,enabled,remark,created_at,updated_at) VALUES (1001, 3, '现金', 'ASSET', 0, 1, 'test02 演示数据', '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_account (id,user_id,name,type,balance,enabled,remark,created_at,updated_at) VALUES (1002, 3, '银行卡', 'ASSET', 6030, 1, 'test02 演示数据', '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_account (id,user_id,name,type,balance,enabled,remark,created_at,updated_at) VALUES (1003, 3, '微信钱包', 'ASSET', 1145, 1, 'test02 演示数据', '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_account (id,user_id,name,type,balance,enabled,remark,created_at,updated_at) VALUES (1004, 3, '支付宝', 'ASSET', 80, 1, 'test02 演示数据', '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_account (id,user_id,name,type,balance,enabled,remark,created_at,updated_at) VALUES (1005, 3, '花呗', 'LIABILITY', 0, 1, 'test02 演示数据', '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_account (id,user_id,name,type,balance,enabled,remark,created_at,updated_at) VALUES (1006, 3, '净资产', 'EQUITY', 0, 1, 'test02 演示数据', '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_account (id,user_id,name,type,balance,enabled,remark,created_at,updated_at) VALUES (1007, 3, '生活费收入', 'INCOME', 7200, 1, 'test02 演示数据', '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_account (id,user_id,name,type,balance,enabled,remark,created_at,updated_at) VALUES (1008, 3, '兼职收入', 'INCOME', 450, 1, 'test02 演示数据', '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_account (id,user_id,name,type,balance,enabled,remark,created_at,updated_at) VALUES (1009, 3, '餐饮支出', 'EXPENSE', 610, 1, 'test02 演示数据', '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_account (id,user_id,name,type,balance,enabled,remark,created_at,updated_at) VALUES (1010, 3, '交通支出', 'EXPENSE', 100, 1, 'test02 演示数据', '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_account (id,user_id,name,type,balance,enabled,remark,created_at,updated_at) VALUES (1011, 3, '学习支出', 'EXPENSE', 320, 1, 'test02 演示数据', '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_account (id,user_id,name,type,balance,enabled,remark,created_at,updated_at) VALUES (1012, 3, '购物支出', 'EXPENSE', 320, 1, 'test02 演示数据', '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_account (id,user_id,name,type,balance,enabled,remark,created_at,updated_at) VALUES (1013, 3, '奖学金收入', 'INCOME', 1000, 1, 'test02 演示数据', '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_account (id,user_id,name,type,balance,enabled,remark,created_at,updated_at) VALUES (1014, 3, '娱乐支出', 'EXPENSE', 45, 1, 'test02 演示数据', '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_category (id,user_id,name,type,enabled,created_at) VALUES (1001, 3, '餐饮支出', 'EXPENSE', 1, '2026-12-01 10:00:00');
INSERT INTO acc_category (id,user_id,name,type,enabled,created_at) VALUES (1002, 3, '交通支出', 'EXPENSE', 1, '2026-12-01 10:00:00');
INSERT INTO acc_category (id,user_id,name,type,enabled,created_at) VALUES (1003, 3, '购物支出', 'EXPENSE', 1, '2026-12-01 10:00:00');
INSERT INTO acc_category (id,user_id,name,type,enabled,created_at) VALUES (1004, 3, '学习支出', 'EXPENSE', 1, '2026-12-01 10:00:00');
INSERT INTO acc_category (id,user_id,name,type,enabled,created_at) VALUES (1005, 3, '娱乐支出', 'EXPENSE', 1, '2026-12-01 10:00:00');
INSERT INTO acc_category (id,user_id,name,type,enabled,created_at) VALUES (1006, 3, '生活费收入', 'INCOME', 1, '2026-12-01 10:00:00');
INSERT INTO acc_category (id,user_id,name,type,enabled,created_at) VALUES (1007, 3, '兼职收入', 'INCOME', 1, '2026-12-01 10:00:00');
INSERT INTO acc_category (id,user_id,name,type,enabled,created_at) VALUES (1008, 3, '奖学金收入', 'INCOME', 1, '2026-12-01 10:00:00');
INSERT INTO acc_tag (id,user_id,name) VALUES (1001, 3, '日常');
INSERT INTO acc_tag (id,user_id,name) VALUES (1002, 3, '固定支出');
INSERT INTO acc_tag (id,user_id,name) VALUES (1003, 3, '学习');
INSERT INTO acc_tag (id,user_id,name) VALUES (1004, 3, '兼职');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES (1001, 3, '2026-09-01', '9月生活费', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES (1002, 3, '2026-09-01', '转入微信', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES (1003, 3, '2026-09-01', '转入支付宝', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES (1004, 3, '2026-09-05', '食堂餐饮', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES (1005, 3, '2026-09-12', '教材资料', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES (1006, 3, '2026-09-20', '校内兼职', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES (1007, 3, '2026-09-25', '公交卡充值', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES (1008, 3, '2026-10-01', '10月生活费', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES (1009, 3, '2026-10-03', '转入微信', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES (1010, 3, '2026-10-06', '食堂餐饮', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES (1011, 3, '2026-10-15', '换季购物', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES (1012, 3, '2026-10-28', '周末电影', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES (1013, 3, '2026-11-01', '11月生活费', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES (1014, 3, '2026-11-02', '转入微信', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES (1015, 3, '2026-11-10', '食堂餐饮', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES (1016, 3, '2026-11-18', '打印资料', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES (1017, 3, '2026-12-01', '12月生活费', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES (1018, 3, '2026-12-02', '转入微信', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES (1019, 3, '2026-12-05', '食堂餐饮', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher (id,user_id,voucher_date,remark,attachment,created_at,updated_at) VALUES (1020, 3, '2026-12-08', '优秀学生奖学金', NULL, '2026-12-01 10:00:00', '2026-12-01 10:00:00');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1001, 1001, 3, 1002, '银行卡', 'DEBIT', 1800, '父母转账');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1002, 1001, 3, 1007, '生活费收入', 'CREDIT', 1800, '父母转账');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1003, 1002, 3, 1003, '微信钱包', 'DEBIT', 500, '银行卡转微信');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1004, 1002, 3, 1002, '银行卡', 'CREDIT', 500, '银行卡转微信');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1005, 1003, 3, 1004, '支付宝', 'DEBIT', 500, '银行卡转支付宝');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1006, 1003, 3, 1002, '银行卡', 'CREDIT', 500, '银行卡转支付宝');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1007, 1004, 3, 1009, '餐饮支出', 'DEBIT', 150, '食堂餐饮');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1008, 1004, 3, 1003, '微信钱包', 'CREDIT', 150, '食堂餐饮');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1009, 1005, 3, 1011, '学习支出', 'DEBIT', 260, '教材资料');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1010, 1005, 3, 1004, '支付宝', 'CREDIT', 260, '教材资料');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1011, 1006, 3, 1002, '银行卡', 'DEBIT', 450, '校内兼职');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1012, 1006, 3, 1008, '兼职收入', 'CREDIT', 450, '校内兼职');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1013, 1007, 3, 1010, '交通支出', 'DEBIT', 100, '公交卡充值');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1014, 1007, 3, 1004, '支付宝', 'CREDIT', 100, '公交卡充值');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1015, 1008, 3, 1002, '银行卡', 'DEBIT', 1800, '父母转账');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1016, 1008, 3, 1007, '生活费收入', 'CREDIT', 1800, '父母转账');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1017, 1009, 3, 1003, '微信钱包', 'DEBIT', 500, '银行卡转微信');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1018, 1009, 3, 1002, '银行卡', 'CREDIT', 500, '银行卡转微信');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1019, 1010, 3, 1009, '餐饮支出', 'DEBIT', 160, '食堂餐饮');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1020, 1010, 3, 1003, '微信钱包', 'CREDIT', 160, '食堂餐饮');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1021, 1011, 3, 1012, '购物支出', 'DEBIT', 320, '换季购物');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1022, 1011, 3, 1002, '银行卡', 'CREDIT', 320, '换季购物');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1023, 1012, 3, 1014, '娱乐支出', 'DEBIT', 45, '周末电影');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1024, 1012, 3, 1003, '微信钱包', 'CREDIT', 45, '周末电影');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1025, 1013, 3, 1002, '银行卡', 'DEBIT', 1800, '父母转账');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1026, 1013, 3, 1007, '生活费收入', 'CREDIT', 1800, '父母转账');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1027, 1014, 3, 1003, '微信钱包', 'DEBIT', 400, '银行卡转微信');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1028, 1014, 3, 1002, '银行卡', 'CREDIT', 400, '银行卡转微信');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1029, 1015, 3, 1009, '餐饮支出', 'DEBIT', 155, '食堂餐饮');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1030, 1015, 3, 1003, '微信钱包', 'CREDIT', 155, '食堂餐饮');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1031, 1016, 3, 1011, '学习支出', 'DEBIT', 60, '打印资料');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1032, 1016, 3, 1004, '支付宝', 'CREDIT', 60, '打印资料');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1033, 1017, 3, 1002, '银行卡', 'DEBIT', 1800, '父母转账');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1034, 1017, 3, 1007, '生活费收入', 'CREDIT', 1800, '父母转账');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1035, 1018, 3, 1003, '微信钱包', 'DEBIT', 400, '银行卡转微信');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1036, 1018, 3, 1002, '银行卡', 'CREDIT', 400, '银行卡转微信');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1037, 1019, 3, 1009, '餐饮支出', 'DEBIT', 145, '食堂餐饮');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1038, 1019, 3, 1003, '微信钱包', 'CREDIT', 145, '食堂餐饮');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1039, 1020, 3, 1002, '银行卡', 'DEBIT', 1000, '校级奖学金');
INSERT INTO acc_voucher_entry (id,voucher_id,user_id,account_id,account_name,direction,amount,summary) VALUES (1040, 1020, 3, 1013, '奖学金收入', 'CREDIT', 1000, '校级奖学金');
INSERT INTO acc_voucher_tag (id,voucher_id,tag_id,user_id) VALUES (1001, 1001, 1002, 3);
INSERT INTO acc_voucher_tag (id,voucher_id,tag_id,user_id) VALUES (1002, 1004, 1001, 3);
INSERT INTO acc_voucher_tag (id,voucher_id,tag_id,user_id) VALUES (1003, 1005, 1003, 3);
INSERT INTO acc_voucher_tag (id,voucher_id,tag_id,user_id) VALUES (1004, 1006, 1004, 3);
INSERT INTO acc_voucher_tag (id,voucher_id,tag_id,user_id) VALUES (1005, 1008, 1002, 3);
INSERT INTO acc_voucher_tag (id,voucher_id,tag_id,user_id) VALUES (1006, 1010, 1001, 3);
INSERT INTO acc_voucher_tag (id,voucher_id,tag_id,user_id) VALUES (1007, 1011, 1001, 3);
INSERT INTO acc_voucher_tag (id,voucher_id,tag_id,user_id) VALUES (1008, 1012, 1001, 3);
INSERT INTO acc_voucher_tag (id,voucher_id,tag_id,user_id) VALUES (1009, 1013, 1002, 3);
INSERT INTO acc_voucher_tag (id,voucher_id,tag_id,user_id) VALUES (1010, 1015, 1001, 3);
INSERT INTO acc_voucher_tag (id,voucher_id,tag_id,user_id) VALUES (1011, 1016, 1003, 3);
INSERT INTO acc_voucher_tag (id,voucher_id,tag_id,user_id) VALUES (1012, 1017, 1002, 3);
INSERT INTO acc_voucher_tag (id,voucher_id,tag_id,user_id) VALUES (1013, 1019, 1001, 3);
INSERT INTO acc_voucher_tag (id,voucher_id,tag_id,user_id) VALUES (1014, 1020, 1003, 3);
INSERT INTO acc_budget (id,user_id,category_id,month,amount) VALUES (1001, 3, 1001, '2026-12', 600);
INSERT INTO acc_budget (id,user_id,category_id,month,amount) VALUES (1002, 3, 1003, '2026-12', 300);
INSERT INTO acc_budget (id,user_id,category_id,month,amount) VALUES (1003, 3, 1004, '2026-12', 200);
