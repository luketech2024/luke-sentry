-- luke-sentry MySQL 表结构（MySQL 5.7+ / 8.0）
-- 时序数据（接口调用、前端上报、JVM 指标）存储在 InfluxDB 1.x，按应用自动建库，无需建表。

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS luke_sentry DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE luke_sentry;

-- 项目：用户与应用按项目隔离
CREATE TABLE IF NOT EXISTS project (
    project_key  VARCHAR(64)  NOT NULL COMMENT '项目标识',
    project_name VARCHAR(128) NOT NULL COMMENT '项目名称',
    PRIMARY KEY (project_key)
) ENGINE = InnoDB COMMENT = '项目';

-- 用户（每个用户属于一个项目）
CREATE TABLE IF NOT EXISTS sys_user (
    id           INT          NOT NULL AUTO_INCREMENT,
    user_account VARCHAR(64)  NOT NULL COMMENT '登录账号',
    real_name    VARCHAR(64)  DEFAULT NULL COMMENT '姓名（企业微信通知按姓名匹配）',
    phone_number VARCHAR(32)  DEFAULT NULL COMMENT '手机号（短信/语音/钉钉@）',
    password     VARCHAR(128) NOT NULL COMMENT '密码（前端 MD5 后提交）',
    project_key  VARCHAR(64)  NOT NULL COMMENT '所属项目',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_account (user_account),
    KEY idx_project_key (project_key)
) ENGINE = InnoDB COMMENT = '用户';

-- 应用（前端 H5 / 后端服务）；未登记的应用上报数据时可自动登记到默认项目
CREATE TABLE IF NOT EXISTS app_list (
    app_name       VARCHAR(128) NOT NULL COMMENT '应用名称（后端为 appName，前端为 webMonitorId）',
    end_point      VARCHAR(16)  NOT NULL COMMENT 'front / back',
    app_note       VARCHAR(255) DEFAULT NULL COMMENT '应用说明',
    project_key    VARCHAR(64)  NOT NULL COMMENT '所属项目',
    tags           VARCHAR(255) DEFAULT NULL COMMENT '标签',
    retention_days INT          NOT NULL DEFAULT 7 COMMENT '时序数据保留天数',
    create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (app_name),
    KEY idx_project_end_point (project_key, end_point)
) ENGINE = InnoDB COMMENT = '应用';

-- 异常规则：按 JSONPath 表达式把接口返回识别为业务异常
CREATE TABLE IF NOT EXISTS excep_rule (
    id            INT          NOT NULL AUTO_INCREMENT,
    rule_name     VARCHAR(128) NOT NULL COMMENT '规则名称',
    app_name      VARCHAR(128) NOT NULL COMMENT '应用名称',
    target_key    VARCHAR(255) DEFAULT NULL COMMENT '接口',
    rule_item     TEXT         COMMENT '条件项',
    remark        VARCHAR(255) DEFAULT NULL COMMENT '备注',
    priority      INT          NOT NULL DEFAULT 0 COMMENT '优先级',
    expression    TEXT         COMMENT '表达式',
    enable_status INT          NOT NULL DEFAULT 1 COMMENT '1 启用 0 禁用',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_app_target (app_name, target_key)
) ENGINE = InnoDB COMMENT = '异常规则';

-- 异常规则告警
CREATE TABLE IF NOT EXISTS alerter_rule (
    id            INT          NOT NULL AUTO_INCREMENT,
    alerter_name  VARCHAR(128) NOT NULL COMMENT '告警名称',
    excep_rule_id INT          DEFAULT NULL COMMENT '异常规则ID',
    app_name      VARCHAR(128) NOT NULL COMMENT '应用名称',
    target_key    VARCHAR(255) DEFAULT NULL COMMENT '接口',
    check_number  INT          NOT NULL DEFAULT 1 COMMENT '检查周期数值',
    check_cycle   VARCHAR(8)   NOT NULL DEFAULT 'm' COMMENT '检查周期：m 分 h 小时 d 天',
    hit_count     INT          NOT NULL DEFAULT 1 COMMENT '命中次数阈值',
    notice_method VARCHAR(32)  NOT NULL COMMENT 'WEB_SITE / DING_TALK / SMS / VOICE / EMAIL / WECHAT / WEBHOOK',
    notice_config VARCHAR(1024) DEFAULT NULL COMMENT '渠道配置：钉钉/Webhook 地址、邮件收件人等',
    notice_users  VARCHAR(512) DEFAULT NULL COMMENT '通知用户ID，逗号分隔',
    enable_status INT          NOT NULL DEFAULT 1 COMMENT '1 启用 0 禁用',
    msg_template  VARCHAR(1024) DEFAULT NULL COMMENT '自定义消息模板',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_app_name (app_name)
) ENGINE = InnoDB COMMENT = '异常规则告警';

-- 阈值告警（接口耗时/错误率、CPU、JVM、GC、应用启停等）
CREATE TABLE IF NOT EXISTS alerter_threshold (
    id              INT            NOT NULL AUTO_INCREMENT,
    alerter_name    VARCHAR(128)   NOT NULL COMMENT '告警名称',
    app_name        VARCHAR(128)   NOT NULL COMMENT '应用名称',
    target_key      VARCHAR(255)   DEFAULT NULL COMMENT '接口',
    threshold_type  VARCHAR(32)    NOT NULL COMMENT '阈值类型',
    threshold_value DECIMAL(18, 4) DEFAULT NULL COMMENT '阈值',
    check_number    INT            NOT NULL DEFAULT 1 COMMENT '检查周期数值',
    check_cycle     VARCHAR(8)     NOT NULL DEFAULT 'm' COMMENT '检查周期：m 分 h 小时 d 天',
    notice_method   VARCHAR(32)    NOT NULL COMMENT '通知方式',
    notice_config   VARCHAR(1024)  DEFAULT NULL COMMENT '渠道配置',
    notice_users    VARCHAR(512)   DEFAULT NULL COMMENT '通知用户ID，逗号分隔',
    msg_template    VARCHAR(1024)  DEFAULT NULL COMMENT '自定义消息模板',
    enable_status   INT            NOT NULL DEFAULT 1 COMMENT '1 启用 0 禁用',
    create_time     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_app_name (app_name)
) ENGINE = InnoDB COMMENT = '阈值告警';

-- 告警通知记录（站内信）
CREATE TABLE IF NOT EXISTS alerter_notice (
    id            VARCHAR(64)  NOT NULL,
    off_set       BIGINT       NOT NULL AUTO_INCREMENT COMMENT '递增序号，站内信实时拉取的游标',
    alerter_rule  INT          DEFAULT NULL COMMENT '告警规则ID',
    title         VARCHAR(255) DEFAULT NULL COMMENT '标题',
    msg_info      TEXT         COMMENT '消息内容',
    check_time    DATETIME     DEFAULT NULL COMMENT '统计时间',
    notice_method VARCHAR(32)  DEFAULT NULL COMMENT '通知方式',
    notice_users  VARCHAR(512) NOT NULL DEFAULT '' COMMENT '通知用户ID，逗号分隔',
    read_users    VARCHAR(2048) NOT NULL DEFAULT '' COMMENT '已读用户ID，逗号分隔（不能为 NULL，否则 concat/find_in_set 失效）',
    notice_status INT          NOT NULL DEFAULT 0 COMMENT '0 待发送 1 成功 2 失败',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_off_set (off_set),
    KEY idx_rule_time (alerter_rule, create_time),
    KEY idx_create_time (create_time)
) ENGINE = InnoDB COMMENT = '告警通知';

-- 自定义埋点事件
CREATE TABLE IF NOT EXISTS custom_event (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    user_id     INT          NOT NULL COMMENT '创建用户',
    app_name    VARCHAR(128) NOT NULL COMMENT '应用名称',
    event_type  VARCHAR(128) NOT NULL COMMENT '事件类型',
    event_desc  VARCHAR(255) DEFAULT NULL COMMENT '事件说明',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_app (user_id, app_name)
) ENGINE = InnoDB COMMENT = '自定义埋点事件';

-- 初始数据：默认项目（luke-sentry.auto-register-project 指向它）
INSERT IGNORE INTO project (project_key, project_name) VALUES ('default', '默认项目');
