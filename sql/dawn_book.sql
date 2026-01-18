-- 创建数据库
CREATE
DATABASE IF NOT EXISTS `dawn_book` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE
`dawn_book`;

-- 删除旧表
DROP TABLE IF EXISTS `article`;
DROP TABLE IF EXISTS `article_collection`;
DROP TABLE IF EXISTS `article_like`;
DROP TABLE IF EXISTS `article_report`;
DROP TABLE IF EXISTS `article_tag`;
DROP TABLE IF EXISTS `category`;
DROP TABLE IF EXISTS `comment`;
DROP TABLE IF EXISTS `notification`;
DROP TABLE IF EXISTS `tag`;
DROP TABLE IF EXISTS `user`;
DROP TABLE IF EXISTS `user_auth`;
DROP TABLE IF EXISTS `user_follow`;

-- 用户表
CREATE TABLE `user`
(
    `id`              BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `username`        VARCHAR(50) NOT NULL COMMENT '用户名',
    `password`        VARCHAR(255)         DEFAULT NULL COMMENT '密码',
    `nickname`        VARCHAR(50)          DEFAULT NULL COMMENT '昵称',
    `email`           VARCHAR(100)         DEFAULT NULL COMMENT '邮箱',
    `gender`          TINYINT(1) DEFAULT 0 COMMENT '性别(0:未知, 1:男, 2:女)',
    `profile`         VARCHAR(500)         DEFAULT NULL COMMENT '个人简介',
    `phone`           VARCHAR(20)          DEFAULT NULL COMMENT '电话',
    `avatar`          VARCHAR(255)         DEFAULT NULL COMMENT '头像URL',
    `role`            TINYINT(1) NOT NULL DEFAULT 1 COMMENT '用户角色(0:管理员, 1:普通用户)',
    `status`          TINYINT(1) NOT NULL DEFAULT 1 COMMENT '用户状态(0:禁用, 1:启用)',
    `fans_count`      BIGINT(20) DEFAULT 0 COMMENT '粉丝数',
    `follow_count`    BIGINT(20) DEFAULT 0 COMMENT '关注数',
    `collect_count`   BIGINT(20) DEFAULT 0 COMMENT '收藏数',
    `draft_count`     BIGINT(20) DEFAULT 0 COMMENT '文章草稿数',
    `article_count`   BIGINT(20) DEFAULT 0 COMMENT '文章数',
    `last_login_time` DATETIME             DEFAULT NULL COMMENT '最后登录时间',
    `last_login_ip`   VARCHAR(50)          DEFAULT NULL COMMENT '最后登录IP',
    `birth_date`      DATE                 DEFAULT NULL COMMENT '生日',
    `website`         VARCHAR(100)         DEFAULT NULL COMMENT '个人网站',
    `signature`       VARCHAR(100)         DEFAULT NULL COMMENT '个性签名',
    `location`        VARCHAR(50)          DEFAULT NULL COMMENT '所在地',
    `register_ip`     VARCHAR(50)          DEFAULT NULL COMMENT '注册IP',
    `register_time`   DATETIME             DEFAULT NULL COMMENT '注册时间',
    `deleted`         TINYINT(1) DEFAULT 1 COMMENT '删除状态(0:已删除, 1:未删除)',
    `privacy`         TINYINT(1) DEFAULT 1 COMMENT '隐私设置(0:私有, 1:公开)',
    `create_time`     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username_deleted` (`username`, `deleted`),
    UNIQUE KEY `uk_email_deleted` (`email`, `deleted`),
    UNIQUE KEY `uk_phone_deleted` (`phone`, `deleted`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 用户认证表
CREATE TABLE `user_auth`
(
    `id`              BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id`         BIGINT(20) NOT NULL COMMENT '用户ID',
    `auth_type`       VARCHAR(100) NOT NULL COMMENT '认证类型(username, email, phone)',
    `auth_key`        VARCHAR(100) NOT NULL COMMENT '认证标识(用户名、邮箱、手机号等)',
    `auth_credential` VARCHAR(200) NOT NULL COMMENT '认证凭证(密码等)',
    `deleted`         TINYINT(1) DEFAULT 1 COMMENT '删除状态(0:已删除, 1:未删除)',
    `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_auth_type_key_deleted` (`auth_type`, `auth_key`, `deleted`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='用户认证表';

-- 分类表
CREATE TABLE `category`
(
    `id`            BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name`          VARCHAR(50) NOT NULL COMMENT '分类名称',
    `description`   VARCHAR(200)         DEFAULT NULL COMMENT '分类描述',
    `status`        TINYINT(1) NOT NULL DEFAULT 1 COMMENT '分类状态(0:禁用, 1:启用)',
    `parent_id`     BIGINT(20) DEFAULT NULL COMMENT '父分类ID',
    `article_count` BIGINT(20) DEFAULT 0 COMMENT '文章数量',
    `sort`          INT(11) DEFAULT 0 COMMENT '排序值',
    `deleted`       TINYINT(1) DEFAULT 1 COMMENT '删除状态(0:已删除, 1:未删除)',
    `create_time`   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name_deleted` (`name`, `deleted`),
    KEY             `idx_category_parent_id` (`parent_id`),
    KEY             `idx_category_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='文章分类表';

-- 标签表
CREATE TABLE `tag`
(
    `id`             BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '标签ID',
    `name`           VARCHAR(30) NOT NULL COMMENT '标签名称',
    `color`          VARCHAR(10)          DEFAULT NULL COMMENT '标签颜色',
    `sort`           INT(11) NOT NULL DEFAULT 0 COMMENT '排序值',
    `use_count`      BIGINT(20) DEFAULT 0 COMMENT '使用次数',
    `description`    VARCHAR(100)         DEFAULT NULL COMMENT '标签描述',
    `create_user_id` BIGINT(20) DEFAULT NULL COMMENT '创建者ID',
    `status`         TINYINT(1) NOT NULL DEFAULT 1 COMMENT '标签状态(0:禁用, 1:启用)',
    `deleted`        TINYINT(1) DEFAULT 1 COMMENT '删除状态(0:已删除, 1:未删除)',
    `create_time`    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name_deleted` (`name`, `deleted`),
    KEY              `idx_tag_status` (`status`),
    KEY              `idx_tag_name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='文章标签表';

-- 文章表
CREATE TABLE `article`
(
    `id`             BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '文章ID',
    `title`          VARCHAR(255) NOT NULL COMMENT '文章标题',
    `content`        LONGTEXT     NOT NULL COMMENT '文章内容',
    `summary`        VARCHAR(500)          DEFAULT NULL COMMENT '文章摘要',
    `cover_image`    VARCHAR(255)          DEFAULT NULL COMMENT '文章封面图',
    `user_id`        BIGINT(20) NOT NULL COMMENT '作者ID',
    `category_id`    BIGINT(20) DEFAULT NULL COMMENT '分类ID',
    `view_count`     BIGINT(20) DEFAULT 0 COMMENT '浏览量',
    `like_count`     BIGINT(20) DEFAULT 0 COMMENT '点赞数',
    `comment_count`  BIGINT(20) DEFAULT 0 COMMENT '评论数',
    `collect_count`  BIGINT(20) DEFAULT 0 COMMENT '收藏数',
    `share_count`    BIGINT(20) DEFAULT 0 COMMENT '转发数',
    `status`         TINYINT(1) NOT NULL DEFAULT 1 COMMENT '文章状态(0:草稿, 1:已发布, 2:已下架)',
    `top`            TINYINT(1) DEFAULT 0 COMMENT '置顶状态(0:未置顶, 1:已置顶)',
    `visible`        TINYINT(1) DEFAULT 1 COMMENT '可见性(0:私有, 1:公开)',
    `allow_forward`  TINYINT(1) DEFAULT 1 COMMENT '允许转发(0:不允许, 1:允许)',
    `original`       TINYINT(1) DEFAULT 1 COMMENT '是否原创(0:转载, 1:原创)',
    `original_url`   VARCHAR(255)          DEFAULT NULL COMMENT '原文链接',
    `keywords`       VARCHAR(100)          DEFAULT NULL COMMENT '文章关键词',
    `deleted`        TINYINT(1) DEFAULT 1 COMMENT '删除状态(0:已删除, 1:未删除)',
    `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    `publish_time`   DATETIME              DEFAULT NULL COMMENT '发布时间',
    `last_edit_time` DATETIME              DEFAULT NULL COMMENT '最后编辑时间',
    PRIMARY KEY (`id`),
    KEY              `idx_article_user_id` (`user_id`),
    KEY              `idx_article_category_id` (`category_id`),
    KEY              `idx_article_status` (`status`),
    KEY              `idx_article_publish_time` (`publish_time`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='文章表';

-- 评论表
CREATE TABLE `comment`
(
    `id`          BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `article_id`  BIGINT(20) NOT NULL COMMENT '文章ID',
    `user_id`     BIGINT(20) NOT NULL COMMENT '用户ID',
    `parent_id`   BIGINT(20) NOT NULL DEFAULT 0 COMMENT '父评论ID(用于回复功能, 顶级评论为0)',
    `content`     VARCHAR(1000) NOT NULL COMMENT '评论内容',
    `like_count`  BIGINT(20) DEFAULT 0 COMMENT '点赞数',
    `floor`       INT(11) DEFAULT NULL COMMENT '评论楼层',
    `status`      TINYINT(1) NOT NULL DEFAULT 1 COMMENT '评论状态(0:待审核, 1:已发布, 2:已删除)',
    `deleted`     TINYINT(1) DEFAULT 1 COMMENT '删除状态(0:已删除, 1:未删除)',
    `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY           `idx_comment_article_id` (`article_id`),
    KEY           `idx_comment_user_id` (`user_id`),
    KEY           `idx_comment_parent_id` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- 文章标签关联表
CREATE TABLE `article_tag`
(
    `id`          BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '关联ID',
    `article_id`  BIGINT(20) NOT NULL COMMENT '文章ID',
    `tag_id`      BIGINT(20) NOT NULL COMMENT '标签ID',
    `deleted`     TINYINT(1) DEFAULT 1 COMMENT '删除状态(0:已删除, 1:未删除)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_article_tag_deleted` (`article_id`,`tag_id`, `deleted`),
    KEY           `idx_article_tag_article_id` (`article_id`),
    KEY           `idx_article_tag_tag_id` (`tag_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='文章标签关联表';

-- 文章收藏表
CREATE TABLE `article_collection`
(
    `id`           BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id`      BIGINT(20) NOT NULL COMMENT '用户ID',
    `article_id`   BIGINT(20) NOT NULL COMMENT '文章ID',
    `deleted`      TINYINT(1) DEFAULT 1 COMMENT '删除状态(0:已删除, 1:未删除)',
    `collect_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    `create_time`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_article_deleted` (`user_id`,`article_id`, `deleted`),
    KEY            `idx_collection_user_id` (`user_id`),
    KEY            `idx_collection_article_id` (`article_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='文章收藏表';

-- 用户关注表
CREATE TABLE `user_follow`
(
    `id`           BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `follower_id`  BIGINT(20) NOT NULL COMMENT '关注者ID',
    `following_id` BIGINT(20) NOT NULL COMMENT '被关注者ID',
    `deleted`      TINYINT(1) DEFAULT 1 COMMENT '删除状态(0:已删除, 1:未删除)',
    `create_time`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_follower_following_deleted` (`follower_id`,`following_id`, `deleted`),
    KEY            `idx_user_follow_follower_id` (`follower_id`),
    KEY            `idx_user_follow_following_id` (`following_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='用户关注表';

-- 文章点赞表
CREATE TABLE `article_like`
(
    `id`          BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id`     BIGINT(20) NOT NULL COMMENT '用户ID',
    `article_id`  BIGINT(20) NOT NULL COMMENT '文章ID',
    `deleted`     TINYINT(1) DEFAULT 1 COMMENT '删除状态(0:已删除, 1:未删除)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_article_deleted` (`user_id`,`article_id`, `deleted`),
    KEY           `idx_article_like_user_id` (`user_id`),
    KEY           `idx_article_like_article_id` (`article_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='文章点赞表';

-- 文章举报表
CREATE TABLE `article_report`
(
    `id`                 BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '举报ID',
    `article_id`         BIGINT(20) NOT NULL COMMENT '被举报的文章ID',
    `reporter_id`        BIGINT(20) NOT NULL COMMENT '举报人ID',
    `report_reason`      TINYINT(1) NOT NULL COMMENT '举报原因(0:违规内容, 1:广告垃圾, 2:政治敏感, 3:其他)',
    `report_description` VARCHAR(500)      DEFAULT NULL COMMENT '举报描述',
    `report_time`        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '举报时间',
    `status`             TINYINT(1) NOT NULL DEFAULT 0 COMMENT '处理状态(0:待处理, 1:已处理, 2:已忽略)',
    `handler_id`         BIGINT(20) DEFAULT NULL COMMENT '处理人ID',
    `handle_result`      VARCHAR(500)      DEFAULT NULL COMMENT '处理结果',
    `handle_time`        DATETIME NULL DEFAULT CURRENT_TIMESTAMP COMMENT '处理时间',
    `deleted`            TINYINT(1) DEFAULT 1 COMMENT '删除状态(0:已删除, 1:未删除)',
    `create_time`        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`        DATETIME NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY                  `idx_article_report_article_id` (`article_id`),
    KEY                  `idx_article_report_reporter_id` (`reporter_id`),
    KEY                  `idx_article_report_status` (`status`),
    KEY                  `idx_article_report_report_time` (`report_time`),
    KEY                  `idx_article_report_report_reason` (`report_reason`),
    UNIQUE KEY           `uk_article_reporter_deleted` (`article_id`, `reporter_id`, `deleted`),
    KEY                  `idx_article_report_status_time` (`status`, `report_time`),
    KEY                  `idx_article_report_deleted_status` (`deleted`, `status`),
    KEY                  `idx_article_report_deleted_reason` (`deleted`, `report_reason`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='文章举报表';

-- 文章转发表
CREATE TABLE `article_share`
(
    `id`            BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id`       BIGINT   NOT NULL COMMENT '用户ID',
    `article_id`    BIGINT   NOT NULL COMMENT '文章ID',
    `share_time`    DATETIME NOT NULL COMMENT '转发时间',
    `share_channel` VARCHAR(50)       DEFAULT NULL COMMENT '转发渠道（如wechat、weibo等）',
    `create_time`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`       TINYINT  NOT NULL DEFAULT 1 COMMENT '删除标记（1-未删除，0-已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_article` (`user_id`, `article_id`, `deleted`) COMMENT '防止用户对同一篇文章重复转发',
    KEY             `idx_article_id` (`article_id`) COMMENT '根据文章ID查询转发记录',
    KEY             `idx_user_id` (`user_id`) COMMENT '根据用户ID查询转发记录'
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='文章转发表';

-- 消息通知表
CREATE TABLE `notification`
(
    `id`           BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `receiver_id`  BIGINT(20) NOT NULL COMMENT '接收者ID',
    `sender_id`    BIGINT(20) DEFAULT NULL COMMENT '发送者ID',
    `message_type` TINYINT(1) NOT NULL COMMENT '通知消息类型(0:系统, 1:点赞, 2:评论, 3:关注, 4:收藏)',
    `title`        VARCHAR(100)  NOT NULL COMMENT '通知标题',
    `content`      VARCHAR(1000) NOT NULL COMMENT '通知内容',
    `related_id`   BIGINT(20) DEFAULT NULL COMMENT '关联ID(如文章ID、评论ID等)',
    `status`       TINYINT(1) DEFAULT 0 COMMENT '消息状态(0:未读, 1:已读)',
    `deleted`      TINYINT(1) DEFAULT 1 COMMENT '删除状态(0:已删除, 1:未删除)',
    `create_time`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY            `idx_message_type` (`message_type`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

-- 初始化数据

-- 1. 插入5个用户数据(密码：123456, 已使用bcrypt加密)
INSERT INTO `user` (`username`, `password`, `nickname`, `email`, `gender`, `profile`, `phone`, `avatar`, `role`,
                    `status`, `fans_count`, `follow_count`, `draft_count`, `article_count`, `deleted`,
                    `last_login_time`, `register_time`, `privacy`, `create_time`, `update_time`)
VALUES ('admin', '$2a$10$zP4kR1nJ7R3O8Yw4v0ZtQeJZ9yL8jX7bK5g6hM4nF3lT2oU1pA9c', '管理员', 'admin@example.com', 1,
        '这是管理员的个人简介', '13800138001', 'https://example.com/avatar/admin.jpg', 1, 1, 100, 50, 3, 12, 1, NOW(),
        NOW(), 0, NOW(), NOW()),
       ('user1', '$2a$10$zP4kR1nJ7R3O8Yw4v0ZtQeJZ9yL8jX7bK5g6hM4nF3lT2oU1pA9c', '用户1', 'user1@example.com', 1,
        '这是用户1的个人简介', '13800138002', 'https://example.com/avatar/user1.jpg', 0, 1, 20, 30, 1, 5, 1, NOW(),
        NOW(), 0, NOW(), NOW()),
       ('user2', '$2a$10$zP4kR1nJ7R3O8Yw4v0ZtQeJZ9yL8jX7bK5g6hM4nF3lT2oU1pA9c', '用户2', 'user2@example.com', 2,
        '这是用户2的个人简介', '13800138003', 'https://example.com/avatar/user2.jpg', 0, 1, 30, 40, 2, 8, 1, NOW(),
        NOW(), 0, NOW(), NOW()),
       ('user3', '$2a$10$zP4kR1nJ7R3O8Yw4v0ZtQeJZ9yL8jX7bK5g6hM4nF3lT2oU1pA9c', '用户3', 'user3@example.com', 1,
        '这是用户3的个人简介', '13800138004', 'https://example.com/avatar/user3.jpg', 0, 1, 15, 25, 0, 3, 1, NOW(),
        NOW(), 0, NOW(), NOW()),
       ('user4', '$2a$10$zP4kR1nJ7R3O8Yw4v0ZtQeJZ9yL8jX7bK5g6hM4nF3lT2oU1pA9c', '用户4', 'user4@example.com', 2,
        '这是用户4的个人简介', '13800138005', 'https://example.com/avatar/user4.jpg', 0, 1, 25, 35, 1, 6, 1, NOW(),
        NOW(), 0, NOW(), NOW());

-- 1.1 插入用户认证信息
INSERT INTO `user_auth` (`user_id`, `auth_type`, `auth_key`, `auth_credential`, `deleted`, `create_time`, `update_time`)
VALUES (1, "username", 'admin', '$2a$10$zP4kR1nJ7R3O8Yw4v0ZtQeJZ9yL8jX7bK5g6hM4nF3lT2oU1pA9c', 1, NOW(), NOW()),
       (1, "email", 'admin@example.com', '$2a$10$zP4kR1nJ7R3O8Yw4v0ZtQeJZ9yL8jX7bK5g6hM4nF3lT2oU1pA9c', 1, NOW(),
        NOW()),
       (2, "username", 'user1', '$2a$10$zP4kR1nJ7R3O8Yw4v0ZtQeJZ9yL8jX7bK5g6hM4nF3lT2oU1pA9c', 1, NOW(), NOW()),
       (2, "email", 'user1@example.com', '$2a$10$zP4kR1nJ7R3O8Yw4v0ZtQeJZ9yL8jX7bK5g6hM4nF3lT2oU1pA9c', 1, NOW(),
        NOW()),
       (3, "username", 'user2', '$2a$10$zP4kR1nJ7R3O8Yw4v0ZtQeJZ9yL8jX7bK5g6hM4nF3lT2oU1pA9c', 1, NOW(), NOW()),
       (3, "email", 'user2@example.com', '$2a$10$zP4kR1nJ7R3O8Yw4v0ZtQeJZ9yL8jX7bK5g6hM4nF3lT2oU1pA9c', 1, NOW(),
        NOW()),
       (4, "username", 'user3', '$2a$10$zP4kR1nJ7R3O8Yw4v0ZtQeJZ9yL8jX7bK5g6hM4nF3lT2oU1pA9c', 1, NOW(), NOW()),
       (4, "email", 'user3@example.com', '$2a$10$zP4kR1nJ7R3O8Yw4v0ZtQeJZ9yL8jX7bK5g6hM4nF3lT2oU1pA9c', 1, NOW(),
        NOW()),
       (5, "username", 'user4', '$2a$10$zP4kR1nJ7R3O8Yw4v0ZtQeJZ9yL8jX7bK5g6hM4nF3lT2oU1pA9c', 1, NOW(), NOW()),
       (5, "email", 'user4@example.com', '$2a$10$zP4kR1nJ7R3O8Yw4v0ZtQeJZ9yL8jX7bK5g6hM4nF3lT2oU1pA9c', 1, NOW(),
        NOW());

-- 2. 插入12个分类
INSERT INTO `category` (`name`, `description`, `status`, `parent_id`, `article_count`, `sort`, `deleted`, `create_time`,
                        `update_time`)
VALUES ('技术', '技术相关文章分类', 1, NULL, 0, 1, 1, NOW(), NOW()),
       ('生活', '生活相关文章分类', 1, NULL, 0, 2, 1, NOW(), NOW()),
       ('旅行', '旅行相关文章分类', 1, NULL, 0, 3, 1, NOW(), NOW()),
       ('美食', '美食相关文章分类', 1, NULL, 0, 4, 1, NOW(), NOW()),
       ('娱乐', '娱乐相关文章分类', 1, NULL, 0, 5, 1, NOW(), NOW()),
       ('体育', '体育相关文章分类', 1, NULL, 0, 6, 1, NOW(), NOW()),
       ('教育', '教育相关文章分类', 1, NULL, 0, 7, 1, NOW(), NOW()),
       ('健康', '健康相关文章分类', 1, NULL, 0, 8, 1, NOW(), NOW()),
       ('财经', '财经相关文章分类', 1, NULL, 0, 9, 1, NOW(), NOW()),
       ('科技', '科技相关文章分类', 1, NULL, 0, 10, 1, NOW(), NOW()),
       ('艺术', '艺术相关文章分类', 1, NULL, 0, 11, 1, NOW(), NOW()),
       ('其他', '其他相关文章分类', 1, NULL, 0, 12, 1, NOW(), NOW());

-- 3. 插入10个标签
INSERT INTO `tag` (`name`, `color`, `use_count`, `description`, `create_user_id`, `status`, `sort`, `deleted`,
                   `create_time`, `update_time`)
VALUES ('Java', '#FF6B6B', 0, 'Java编程语言', 1, 1, 1, 1, NOW(), NOW()),
       ('Spring Boot', '#F5F5F5', 0, 'Spring Boot框架', 1, 1, 2, 1, NOW(), NOW()),
       ('MySQL', '#45B7D1', 0, 'MySQL数据库', 1, 1, 3, 1, NOW(), NOW()),
       ('编程', '#96CEB4', 0, '编程相关', 1, 1, 4, 1, NOW(), NOW()),
       ('生活随笔', '#FFEAA7', 0, '生活随笔', 1, 1, 5, 1, NOW(), NOW()),
       ('旅行见闻', '#DDA0DD', 0, '旅行见闻', 1, 1, 6, 1, NOW(), NOW()),
       ('美食分享', '#FF7F50', 0, '美食分享', 1, 1, 7, 1, NOW(), NOW()),
       ('前端开发', '#9370DB', 0, '前端开发', 1, 1, 8, 1, NOW(), NOW()),
       ('后端开发', '#3CB371', 0, '后端开发', 1, 1, 9, 1, NOW(), NOW()),
       ('人工智能', '#FF8C00', 0, '人工智能', 1, 1, 10, 1, NOW(), NOW());

-- 4. 插入20篇文章
INSERT INTO `article` (`title`, `content`, `summary`, `cover_image`, `user_id`, `category_id`, `view_count`,
                       `like_count`, `comment_count`, `collect_count`, `share_count`, `status`, `top`, `visible`,
                       `allow_forward`, `original`, `original_url`, `keywords`, `deleted`, `create_time`, `update_time`,
                       `publish_time`, `last_edit_time`)
VALUES
-- 文章1
('Spring Boot入门教程',
 '<h1>Spring Boot入门教程</h1><p>Spring Boot是由Pivotal团队提供的全新框架, 其设计目的是用来简化新Spring应用的初始搭建以及开发过程。</p><h2>什么是Spring Boot？</h2><p>Spring Boot是一个基于Spring的框架, 它提供了自动配置、起步依赖和命令行界面等特性, 让我们可以快速创建独立的、生产级别的Spring应用。</p><h2>为什么使用Spring Boot？</h2><ul><li>快速开发：提供了起步依赖, 简化了项目配置</li><li>自动配置：根据项目依赖自动配置Spring应用</li><li>独立运行：内嵌Tomcat、Jetty等容器, 可以直接运行</li><li>生产就绪：提供了监控、健康检查等功能</li></ul>',
 'Spring Boot入门教程, 介绍了Spring Boot的基本概念、特点和使用方法。',
 'https://example.com/cover/spring-boot.jpg',
 1, 1, 100, 10, 5, 0, 0, 1, 1, 1, 1, 1, NULL, 'Spring Boot,Java', 1, NOW(), NOW(), NOW(), NOW()),

-- 文章2
('Java集合框架详解',
 '<h1>Java集合框架详解</h1><p>Java集合框架是Java语言提供的一套完善的集合类库, 它包含了各种类型的容器, 可以用来存储不同类型的对象。</p><h2>集合框架的层次结构</h2><p>Java集合框架主要分为Collection和Map两大体系。</p><h3>Collection接口</h3><ul><li>List：有序、可重复的集合</li><li>Set：无序、不可重复的集合</li><li>Queue：队列接口</li></ul><h3>Map接口</h3><p>Map是键值对的集合, 常用的实现类有HashMap、TreeMap、LinkedHashMap等。</p>',
 '详细介绍Java集合框架的层次结构、常用实现类及其特性。',
 'https://example.com/cover/java-collection.jpg',
 1, 1, 80, 8, 3, 0, 0, 1, 0, 1, 1, 1, NULL, 'Java,集合框架', 1, NOW(), NOW(), NOW(), NOW()),

-- 文章3
('我的旅行见闻',
 '<h1>我的旅行见闻</h1><p>最近去了一趟云南, 风景如画, 让人流连忘返。</p><h2>大理古城</h2><p>大理古城有着悠久的历史, 漫步在古城的街道上, 仿佛穿越回了古代。</p><h2>洱海</h2><p>洱海的水清澈见底, 蓝天白云倒映在水中, 美不胜收。</p>',
 '分享我的云南旅行经历, 包括大理古城和洱海的美景。',
 'https://example.com/cover/travel.jpg',
 2, 3, 120, 15, 8, 0, 0, 1, 1, 1, 1, 1, NULL, '旅行,云南', 1, NOW(), NOW(), NOW(), NOW()),

-- 文章4
('Spring Boot配置详解',
 '<h1>Spring Boot配置详解</h1><p>Spring Boot提供了多种配置方式, 包括application.properties、application.yml、环境变量等。</p><h2>配置文件格式</h2><p>Spring Boot支持两种主要的配置文件格式：properties和yml。</p><h3>properties格式</h3><pre>spring.datasource.url=jdbc:mysql://localhost:3306/test</pre><h3>yml格式</h3><pre>spring:  datasource:    url: jdbc:mysql://localhost:3306/test</pre>',
 '详细介绍Spring Boot的各种配置方式和最佳实践。',
 'https://example.com/cover/spring-boot-config.jpg',
 1, 1, 90, 12, 6, 0, 0, 1, 1, 1, 1, 1, NULL, 'Spring Boot,配置', 1, NOW(), NOW(), NOW(), NOW()),

-- 文章5
('Java8新特性介绍',
 '<h1>Java8新特性介绍</h1><p>Java8是Java语言的一个重大版本, 引入了许多新特性, 如Lambda表达式、Stream API、Optional等。</p><h2>Lambda表达式</h2><p>Lambda表达式允许我们将函数作为参数传递给方法, 使代码更加简洁。</p><h2>Stream API</h2><p>Stream API提供了一种新的处理集合的方式, 可以进行过滤、映射、排序等操作。</p>',
 '介绍Java8的主要新特性, 包括Lambda表达式、Stream API等。',
 'https://example.com/cover/java8.jpg',
 1, 1, 150, 20, 10, 0, 0, 1, 1, 1, 1, 1, NULL, 'Java8,新特性', 1, NOW(), NOW(), NOW(), NOW()),

-- 文章6
('MySQL性能优化',
 '<h1>MySQL性能优化</h1><p>MySQL性能优化是数据库开发中的重要内容, 包括索引优化、查询优化、配置优化等。</p><h2>索引优化</h2><p>合理的索引可以提高查询效率, 但过多的索引会影响插入和更新性能。</p><h2>查询优化</h2><p>优化SQL查询语句, 避免全表扫描, 使用EXPLAIN分析查询计划。</p>',
 '详细介绍MySQL性能优化的各种方法和最佳实践。',
 'https://example.com/cover/mysql-optimization.jpg',
 1, 1, 110, 15, 7, 0, 0, 1, 1, 1, 1, 1, NULL, 'MySQL,性能优化', 1, NOW(), NOW(), NOW(), NOW()),

-- 文章7
('Vue.js入门教程',
 '<h1>Vue.js入门教程</h1><p>Vue.js是一个渐进式JavaScript框架, 用于构建用户界面。</p><h2>Vue.js的核心特性</h2><ul><li>响应式数据绑定</li><li>组件化开发</li><li>虚拟DOM</li><li>指令系统</li></ul>',
 'Vue.js入门教程, 介绍了Vue.js的基本概念和使用方法。',
 'https://example.com/cover/vue.jpg',
 2, 1, 95, 11, 4, 0, 0, 1, 1, 1, 1, 1, NULL, 'Vue.js,前端开发', 1, NOW(), NOW(), NOW(), NOW()),

-- 文章8
('React入门教程',
 '<h1>React入门教程</h1><p>React是一个用于构建用户界面的JavaScript库, 由Facebook开发。</p><h2>React的核心概念</h2><ul><li>组件</li><li>Props</li><li>State</li><li>JSX</li></ul>',
 'React入门教程, 介绍了React的基本概念和使用方法。',
 'https://example.com/cover/react.jpg',
 2, 1, 85, 9, 3, 0, 0, 1, 1, 1, 1, 1, NULL, 'React,前端开发', 1, NOW(), NOW(), NOW(), NOW()),

-- 文章9
('Spring Cloud微服务架构',
 '<h1>Spring Cloud微服务架构</h1><p>Spring Cloud是一个基于Spring Boot的微服务框架, 提供了服务注册与发现、配置中心、负载均衡等功能。</p><h2>Spring Cloud核心组件</h2><ul><li>Eureka：服务注册与发现</li><li>Config：配置中心</li><li>Ribbon：负载均衡</li><li>Feign：声明式REST客户端</li></ul>',
 '详细介绍Spring Cloud微服务架构的核心组件和使用方法。',
 'https://example.com/cover/spring-cloud.jpg',
 1, 1, 130, 18, 9, 0, 0, 1, 1, 1, 1, 1, NULL, 'Spring Cloud,微服务', 1, NOW(), NOW(), NOW(), NOW()),

-- 文章10
('Docker容器化部署',
 '<h1>Docker容器化部署</h1><p>Docker是一个开源的容器化平台, 可以将应用程序及其依赖打包成一个容器, 实现快速部署和运行。</p><h2>Docker核心概念</h2><ul><li>镜像</li><li>容器</li><li>仓库</li></ul><h2>Dockerfile编写</h2><p>Dockerfile是用来构建Docker镜像的文本文件, 包含了构建镜像所需的指令。</p>',
 '介绍Docker容器化部署的基本概念和使用方法。',
 'https://example.com/cover/docker.jpg',
 1, 1, 100, 14, 7, 0, 0, 1, 1, 1, 1, 1, NULL, 'Docker,容器化', 1, NOW(), NOW(), NOW(), NOW()),

-- 文章11
('生活中的小确幸',
 '<h1>生活中的小确幸</h1><p>生活中总有一些小确幸, 比如一杯温暖的咖啡、一本好书、一次愉快的散步。</p><h2>发现小确幸</h2><p>学会发现生活中的小确幸, 可以让我们更加热爱生活。</p>',
 '分享生活中的小确幸, 让我们更加热爱生活。',
 'https://example.com/cover/life.jpg',
 3, 2, 75, 8, 5, 0, 0, 1, 1, 1, 1, 1, NULL, '生活,随笔', 1, NOW(), NOW(), NOW(), NOW()),

-- 文章12
('健康饮食指南',
 '<h1>健康饮食指南</h1><p>健康的饮食对我们的身体健康至关重要, 应该多吃蔬菜、水果、全谷物等。</p><h2>饮食原则</h2><ul><li>多样化</li><li>适量</li><li>均衡</li></ul>',
 '介绍健康饮食的原则和建议。',
 'https://example.com/cover/healthy-diet.jpg',
 4, 8, 80, 10, 4, 0, 0, 1, 1, 1, 1, 1, NULL, '健康,饮食', 1, NOW(), NOW(), NOW(), NOW()),

-- 文章13
('如何高效学习',
 '<h1>如何高效学习</h1><p>高效学习是我们每个人都想掌握的技能, 可以帮助我们更快地获取知识。</p><h2>学习方法</h2><ul><li>番茄工作法</li><li>费曼学习法</li><li>间隔重复</li></ul>',
 '介绍高效学习的方法和技巧。',
 'https://example.com/cover/learning.jpg',
 5, 7, 110, 15, 6, 0, 0, 1, 1, 1, 1, 1, NULL, '教育,学习', 1, NOW(), NOW(), NOW(), NOW()),

-- 文章14
('投资理财入门',
 '<h1>投资理财入门</h1><p>投资理财是实现财务自由的重要途径, 但也需要掌握一定的知识和技巧。</p><h2>投资原则</h2><ul><li>分散投资</li><li>长期投资</li><li>价值投资</li></ul>',
 '介绍投资理财的基本概念和原则。',
 'https://example.com/cover/investment.jpg',
 5, 9, 95, 12, 5, 0, 0, 1, 1, 1, 1, 1, NULL, '财经,投资', 1, NOW(), NOW(), NOW(), NOW()),

-- 文章15
('人工智能的发展趋势',
 '<h1>人工智能的发展趋势</h1><p>人工智能是当前科技领域的热点, 正在改变我们的生活和工作方式。</p><h2>AI的应用领域</h2><ul><li>自动驾驶</li><li>医疗健康</li><li>金融服务</li></ul>',
 '介绍人工智能的发展趋势和应用领域。',
 'https://example.com/cover/ai.jpg',
 1, 10, 140, 22, 11, 0, 0, 1, 1, 1, 1, 1, NULL, '人工智能,科技', 1, NOW(), NOW(), NOW(), NOW()),

-- 文章16
('前端性能优化',
 '<h1>前端性能优化</h1><p>前端性能优化是提升用户体验的重要手段, 包括减少HTTP请求、压缩资源、使用CDN等。</p><h2>优化策略</h2><ul><li>减少HTTP请求</li><li>压缩CSS和JavaScript</li><li>使用CDN</li><li>懒加载</li></ul>',
 '介绍前端性能优化的各种策略和最佳实践。',
 'https://example.com/cover/frontend-optimization.jpg',
 2, 8, 90, 13, 6, 0, 0, 1, 1, 1, 1, 1, NULL, '前端开发,性能优化', 1, NOW(), NOW(), NOW(), NOW()),

-- 文章17
('后端架构设计',
 '<h1>后端架构设计</h1><p>后端架构设计是构建高性能、可扩展、可靠的后端系统的关键。</p><h2>架构原则</h2><ul><li>高内聚低耦合</li><li>可扩展性</li><li>可靠性</li><li>安全性</li></ul>',
 '介绍后端架构设计的原则和最佳实践。',
 'https://example.com/cover/backend-architecture.jpg',
 1, 9, 120, 16, 8, 0, 0, 1, 1, 1, 1, 1, NULL, '后端开发,架构设计', 1, NOW(), NOW(), NOW(), NOW()),

-- 文章18
('摄影技巧分享',
 '<h1>摄影技巧分享</h1><p>摄影是一门艺术, 掌握一些基本的摄影技巧可以帮助我们拍出更好的照片。</p><h2>构图技巧</h2><ul><li>三分法</li><li>引导线</li><li>对称构图</li></ul>',
 '分享一些实用的摄影技巧和构图方法。',
 'https://example.com/cover/photography.jpg',
 3, 11, 85, 9, 4, 0, 0, 1, 1, 1, 1, 1, NULL, '摄影,艺术', 1, NOW(), NOW(), NOW(), NOW()),

-- 文章19
('读书的好处',
 '<h1>读书的好处</h1><p>读书可以增长知识、开阔视野、提高修养、丰富情感。</p><h2>如何养成读书习惯</h2><ul><li>设定目标</li><li>选择感兴趣的书籍</li><li>制定阅读计划</li></ul>',
 '介绍读书的好处和养成读书习惯的方法。',
 'https://example.com/cover/reading.jpg',
 5, 7, 100, 15, 7, 0, 0, 1, 1, 1, 1, 1, NULL, '教育,读书', 1, NOW(), NOW(), NOW(), NOW()),

-- 文章20
('时间管理技巧',
 '<h1>时间管理技巧</h1><p>时间管理是提高工作效率和生活质量的重要方法, 可以帮助我们更好地安排时间。</p><h2>时间管理方法</h2><ul><li>四象限法则</li><li>番茄工作法</li><li>GTD</li></ul>',
 '介绍时间管理的技巧和方法。',
 'https://example.com/cover/time-management.jpg',
 4, 2, 95, 12, 6, 0, 0, 1, 1, 1, 1, 1, NULL, '生活,时间管理', 1, NOW(), NOW(), NOW(), NOW());

-- 5. 插入文章标签关联
INSERT INTO `article_tag` (`article_id`, `tag_id`, `deleted`, `create_time`, `update_time`)
VALUES (1, 1, 1, NOW(), NOW()),
       (1, 2, 1, NOW(), NOW()),
       (1, 9, 1, NOW(), NOW()),
       (2, 1, 1, NOW(), NOW()),
       (2, 4, 1, NOW(), NOW()),
       (2, 9, 1, NOW(), NOW()),
       (3, 6, 1, NOW(), NOW()),
       (4, 2, 1, NOW(), NOW()),
       (4, 9, 1, NOW(), NOW()),
       (5, 1, 1, NOW(), NOW()),
       (5, 4, 1, NOW(), NOW()),
       (6, 3, 1, NOW(), NOW()),
       (6, 4, 1, NOW(), NOW()),
       (7, 8, 1, NOW(), NOW()),
       (8, 8, 1, NOW(), NOW()),
       (9, 2, 1, NOW(), NOW()),
       (9, 9, 1, NOW(), NOW()),
       (10, 4, 1, NOW(), NOW()),
       (11, 5, 1, NOW(), NOW()),
       (12, 4, 1, NOW(), NOW()),
       (13, 4, 1, NOW(), NOW()),
       (14, 4, 1, NOW(), NOW()),
       (15, 10, 1, NOW(), NOW()),
       (16, 8, 1, NOW(), NOW()),
       (17, 9, 1, NOW(), NOW()),
       (18, 4, 1, NOW(), NOW()),
       (19, 4, 1, NOW(), NOW()),
       (20, 4, 1, NOW(), NOW());

-- 6. 更新标签使用次数
UPDATE `tag`
SET `use_count` = (SELECT COUNT(*) FROM `article_tag` WHERE `tag_id` = `tag`.`id` AND `deleted` = 1)
WHERE 1 = 1;

-- 7. 更新文章评论数(初始为0,后续可通过业务逻辑更新)
UPDATE `article`
SET `comment_count` = 0
WHERE 1 = 1;

-- 8. 更新分类文章数
UPDATE `category`
SET `article_count` = (SELECT COUNT(*) FROM `article` WHERE `category_id` = `category`.`id` AND `deleted` = 1)
WHERE 1 = 1;

-- 9. 插入示例评论
INSERT INTO `comment` (`article_id`, `user_id`, `parent_id`, `content`, `like_count`, `floor`, `status`, `deleted`,
                       `create_time`, `update_time`)
VALUES (1, 2, 0, '很好的教程, 对我帮助很大！', 3, 1, 1, 1, NOW(), NOW()),
       (1, 1, 0, '感谢支持, 后续会继续更新更多内容。', 1, 2, 1, 1, NOW(), NOW()),
       (1, 2, 1, '期待更多优质内容！', 0, 3, 1, 1, NOW(), NOW()),
       (2, 2, 0, '这篇文章写得很详细, 学到了不少东西。', 2, 1, 1, 1, NOW(), NOW()),
       (3, 1, 0, '云南确实是个好地方, 我也去过几次。', 4, 1, 1, 1, NOW(), NOW()),
       (4, 3, 0, 'Spring Boot配置原来这么灵活, 学到了！', 2, 1, 1, 1, NOW(), NOW()),
       (5, 4, 0, 'Java8的Lambda表达式确实很方便。', 3, 1, 1, 1, NOW(), NOW()),
       (6, 5, 0, 'MySQL性能优化的内容很实用, 感谢分享！', 2, 1, 1, 1, NOW(), NOW()),
       (7, 2, 0, 'Vue.js入门教程写得很清晰, 适合初学者。', 1, 1, 1, 1, NOW(), NOW()),
       (8, 3, 0, 'React的组件化开发确实很强大。', 2, 1, 1, 1, NOW(), NOW());

-- 10. 更新文章评论数
UPDATE `article`
SET `comment_count` = (SELECT COUNT(*) FROM `comment` WHERE `article_id` = `article`.`id` AND `deleted` = 1)
WHERE 1 = 1;

-- 11. 插入用户关注关系
INSERT INTO `user_follow` (`follower_id`, `following_id`, `deleted`, `create_time`, `update_time`)
VALUES (2, 1, 1, NOW(), NOW()),
       (3, 1, 1, NOW(), NOW()),
       (4, 1, 1, NOW(), NOW()),
       (5, 1, 1, NOW(), NOW()),
       (2, 3, 1, NOW(), NOW()),
       (3, 2, 1, NOW(), NOW()),
       (4, 3, 1, NOW(), NOW()),
       (5, 2, 1, NOW(), NOW());

-- 12. 更新用户粉丝数和关注数
UPDATE `user`
SET `fans_count`   = (SELECT COUNT(*) FROM `user_follow` WHERE `following_id` = `user`.`id` AND `deleted` = 1),
    `follow_count` = (SELECT COUNT(*) FROM `user_follow` WHERE `follower_id` = `user`.`id` AND `deleted` = 1)
WHERE 1 = 1;

-- 数据初始化完成
SELECT '数据库初始化完成' AS result;