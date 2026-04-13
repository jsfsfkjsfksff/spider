CREATE DATABASE IF NOT EXISTS email_db DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE email_db;

-- ----------------------------
-- 1. 用户表
-- ----------------------------
CREATE TABLE `users` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `email` varchar(255) NOT NULL COMMENT '用户邮箱',
  `username` varchar(255) NOT NULL COMMENT '用户昵称',
  `is_active` bit(1) DEFAULT b'1' COMMENT '是否激活/订阅中',
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户基本信息表';

-- ----------------------------
-- 2. 兴趣标签表
-- ----------------------------
CREATE TABLE `tags` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL COMMENT '标签名称，如：AI, Java, 动漫',
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='内容分类标签库';

-- ----------------------------
-- 3. 文章/内容表
-- ----------------------------
CREATE TABLE `articles` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL COMMENT '文章标题',
  `url` varchar(255) NOT NULL COMMENT '原始链接',
  `summary` varchar(500) DEFAULT NULL COMMENT '展示在邮件中的摘要',
  `created_at` datetime(6) DEFAULT CURRENT_TIMESTAMP(6) COMMENT '入库时间',
  `tag_id` bigint(20) NOT NULL COMMENT '对应标签',
  PRIMARY KEY (`id`),
  KEY `FK_article_tag` (`tag_id`),
  CONSTRAINT `FK_article_tag` FOREIGN KEY (`tag_id`) REFERENCES `tags` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推送内容库';

-- ----------------------------
-- 4. 用户兴趣权重表 (系统核心：越点越懂你)
-- ----------------------------
CREATE TABLE `user_interest_weights` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `weight` int(11) NOT NULL DEFAULT '0' COMMENT '权重分数 (点击越多分数越高)',
  `tag_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK_weight_tag` (`tag_id`),
  KEY `FK_weight_user` (`user_id`),
  CONSTRAINT `FK_weight_tag` FOREIGN KEY (`tag_id`) REFERENCES `tags` (`id`) ON DELETE CASCADE,
  CONSTRAINT `FK_weight_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户兴趣偏好分值表';
