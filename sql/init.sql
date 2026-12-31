CREATE DATABASE IF NOT EXISTS note_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE note_system;

-- 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(32) NOT NULL,
    password    VARCHAR(64) NOT NULL COMMENT 'MD5(明文密码 + mzt-note)',
    nickname    VARCHAR(50) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 便签分类表（每个用户维护自己的分类）
DROP TABLE IF EXISTS category;
CREATE TABLE category (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    user_id     INT NOT NULL,
    name        VARCHAR(30) NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_name (user_id, name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 便签表
DROP TABLE IF EXISTS note;
CREATE TABLE note (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    user_id     INT NOT NULL,
    category_id INT DEFAULT NULL,
    title       VARCHAR(100) NOT NULL,
    content     TEXT NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_user_category (user_id, category_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 演示账号：mzt / 123456
INSERT INTO `user` (username, password, nickname)
VALUES ('mzt', MD5(CONCAT('123456', 'mzt-note')), '蒙祖团');

INSERT INTO category (user_id, name) VALUES (1, '学习'), (1, '生活');

INSERT INTO note (user_id, category_id, title, content, update_time) VALUES
(1, 1, 'Spring Boot 学习计划', '1. 复习 Spring MVC 常用注解\n2. 掌握 MyBatis-Plus 的增删改查\n3. 完成 JWT 登录鉴权练习', NOW()),
(1, 1, 'JWT 知识点整理', 'JWT 由 Header、Payload、Signature 三部分组成，服务端不需要保存会话状态。', NOW()),
(1, 2, '周末待办', '洗衣服、去超市买水果、给家里打电话。', NOW());
