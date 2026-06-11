-- ==========================================
-- 个人生活综合管理系统 - 数据库建表语句
-- 数据库: MySQL 8.x
-- ==========================================

CREATE DATABASE IF NOT EXISTS personal_helper
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE personal_helper;

-- ==========================================
-- 1. 财务收支模块 (Finance)
-- ==========================================
CREATE TABLE IF NOT EXISTS finance_record (
    id          BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    amount      DECIMAL(10, 2)  NOT NULL                 COMMENT '金额',
    type        VARCHAR(10)     NOT NULL                 COMMENT '收支类型: INCOME(收入) / EXPENSE(支出)',
    category    VARCHAR(50)     NOT NULL                 COMMENT '分类: 餐饮/交通/购物/工资/理财/其他',
    record_date DATE            NOT NULL                 COMMENT '收支日期',
    note        VARCHAR(255)    DEFAULT ''               COMMENT '备注',
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_type (type),
    INDEX idx_record_date (record_date),
    INDEX idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='财务收支记录表';

-- ==========================================
-- 2. 待办日程模块 (Todo)
-- ==========================================
CREATE TABLE IF NOT EXISTS todo_item (
    id          BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    title       VARCHAR(200)    NOT NULL                 COMMENT '任务名称',
    priority    VARCHAR(10)     NOT NULL DEFAULT 'MEDIUM' COMMENT '优先级: HIGH(高) / MEDIUM(中) / LOW(低)',
    deadline    DATETIME        NOT NULL                 COMMENT '截止日期',
    completed   TINYINT(1)      NOT NULL DEFAULT 0       COMMENT '完成状态: 0-未完成 / 1-已完成',
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_priority (priority),
    INDEX idx_deadline (deadline),
    INDEX idx_completed (completed)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='待办日程表';

-- ==========================================
-- 3. 健康档案模块 (Health)
-- ==========================================
CREATE TABLE IF NOT EXISTS health_record (
    id              BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    record_date     DATE            NOT NULL                 COMMENT '记录日期',
    steps           INT             NOT NULL DEFAULT 0       COMMENT '步数',
    sleep_hours     DECIMAL(3, 1)   NOT NULL DEFAULT 0.0     COMMENT '睡眠时长(小时)',
    mood_note       VARCHAR(500)    DEFAULT ''               COMMENT '心情备注',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_record_date (record_date),
    INDEX idx_steps (steps)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健康档案表';

-- ==========================================
-- 4. 备忘日记模块 (Diary)
-- ==========================================
CREATE TABLE IF NOT EXISTS diary_entry (
    id          BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键ID',
    title       VARCHAR(200)    NOT NULL                 COMMENT '日记标题',
    content     TEXT            NOT NULL                 COMMENT '正文内容',
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='备忘日记表';
