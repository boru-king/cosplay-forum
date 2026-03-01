-- MySQL dump 10.13  Distrib 8.0.41, for Win64 (x86_64)
--
-- Host: localhost    Database: cosplay_forum
-- ------------------------------------------------------
-- Server version	8.0.41

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `appeal`
--

DROP TABLE IF EXISTS `appeal`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `appeal` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint unsigned NOT NULL COMMENT '申诉用户ID',
  `punish_id` bigint unsigned DEFAULT NULL COMMENT '关联的处罚记录ID（可为null）',
  `target_id` bigint unsigned NOT NULL COMMENT '申诉目标ID',
  `type` varchar(32) NOT NULL COMMENT '申诉类型：punish/content/account',
  `content` text NOT NULL COMMENT '申诉内容详情',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '申诉状态：0待处理 1已通过 2已驳回',
  `handle_reason` varchar(255) DEFAULT NULL COMMENT '处理原因（管理员填写）',
  `handler_id` bigint unsigned DEFAULT NULL COMMENT '处理人ID（管理员）',
  `handled_at` datetime(3) DEFAULT NULL COMMENT '处理时间',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_user_status` (`user_id`,`status`),
  KEY `idx_status_created` (`status`,`created_at`),
  KEY `idx_handler` (`handler_id`)
) ENGINE=InnoDB AUTO_INCREMENT=34 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户申诉表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `appeal`
--

LOCK TABLES `appeal` WRITE;
/*!40000 ALTER TABLE `appeal` DISABLE KEYS */;
INSERT INTO `appeal` VALUES (1,2,NULL,2,'account','申请恢复账号',1,'申诉通过',3,'2026-03-01 19:26:45.540','2026-03-01 19:26:31.357','2026-03-01 19:26:31.357'),(2,2,3,3,'punish','禁言恢复',1,'申诉通过',3,'2026-03-01 19:39:57.773','2026-03-01 19:39:42.942','2026-03-01 19:39:42.942'),(3,2,NULL,6,'comment','评论恢复',1,'申诉通过',3,'2026-03-01 19:53:57.152','2026-03-01 19:53:44.740','2026-03-01 19:53:44.740'),(4,2,NULL,9,'post','作品恢复',1,'申诉通过',3,'2026-03-01 19:55:45.910','2026-03-01 19:55:38.673','2026-03-01 19:55:38.673'),(5,2,NULL,7,'comment','评论恢复',1,'申诉通过',3,'2026-03-01 20:03:15.179','2026-03-01 20:03:09.094','2026-03-01 20:03:09.094'),(6,2,NULL,10,'post','作品恢复',1,'申诉通过',3,'2026-03-01 20:03:37.520','2026-03-01 20:03:31.225','2026-03-01 20:03:31.225'),(7,2,NULL,7,'comment','123',1,'申诉通过',3,'2026-03-01 20:17:33.560','2026-03-01 20:17:21.375','2026-03-01 20:17:21.375'),(8,2,NULL,10,'post','123',1,'申诉通过',3,'2026-03-01 20:24:07.562','2026-03-01 20:19:05.852','2026-03-01 20:19:05.852'),(9,2,NULL,7,'comment','333',1,'举报已由管理员忽略，评论恢复正常',NULL,'2026-03-01 20:27:20.937','2026-03-01 20:27:05.466','2026-03-01 20:27:20.940'),(10,2,NULL,10,'post','132231',2,'不通过',3,'2026-03-01 20:28:47.565','2026-03-01 20:28:29.230','2026-03-01 20:28:29.230'),(11,2,NULL,10,'post','再次申诉',1,'申诉通过',3,'2026-03-01 20:29:33.204','2026-03-01 20:29:23.890','2026-03-01 20:29:23.890'),(12,2,NULL,10,'post','又被举报了',2,'举报已确认属实，申诉驳回。原因：内容违规',NULL,'2026-03-01 20:30:47.021','2026-03-01 20:30:23.034','2026-03-01 20:30:47.022'),(13,2,NULL,10,'post','1',1,'申诉通过',3,'2026-03-01 20:40:43.733','2026-03-01 20:40:31.059','2026-03-01 20:40:31.059'),(14,2,NULL,10,'post','322323',2,'11',3,'2026-03-01 20:43:10.384','2026-03-01 20:42:53.061','2026-03-01 20:42:53.061'),(15,2,NULL,10,'post','123',1,'申诉通过',3,'2026-03-01 20:43:29.857','2026-03-01 20:43:21.835','2026-03-01 20:43:21.835'),(16,2,NULL,11,'post','hvfu ',1,'申诉通过',3,'2026-03-01 21:42:12.629','2026-03-01 21:41:55.695','2026-03-01 21:41:55.695'),(17,1,NULL,1,'account','test',2,'1',3,'2026-03-01 22:05:55.560','2026-03-01 22:05:32.011','2026-03-01 22:05:32.011'),(18,1,NULL,1,'account','11',2,'1',3,'2026-03-01 22:06:41.961','2026-03-01 22:06:05.804','2026-03-01 22:06:05.804'),(19,1,NULL,1,'account','11',1,'已在用户管理中执行解封',3,'2026-03-01 22:14:51.367','2026-03-01 22:14:39.968','2026-03-01 22:14:39.968'),(20,1,NULL,1,'account','1',1,'申诉通过',3,'2026-03-01 22:18:57.000','2026-03-01 22:18:29.193','2026-03-01 22:18:29.193'),(21,1,8,8,'punish','sss',1,'申诉通过',3,'2026-03-01 22:20:30.894','2026-03-01 22:20:24.646','2026-03-01 22:20:24.646'),(22,1,10,10,'punish','1',1,'申诉通过',3,'2026-03-01 22:32:02.025','2026-03-01 22:31:44.226','2026-03-01 22:31:44.226'),(23,1,9,9,'punish','12',1,'申诉通过',3,'2026-03-01 22:31:58.391','2026-03-01 22:31:50.057','2026-03-01 22:31:50.057'),(24,1,NULL,1,'account','11',1,'申诉通过',3,'2026-03-01 22:49:51.982','2026-03-01 22:49:43.596','2026-03-01 22:49:43.596'),(25,1,13,13,'punish','1',1,'申诉通过',3,'2026-03-01 22:51:05.182','2026-03-01 22:50:58.862','2026-03-01 22:50:58.862'),(26,1,12,12,'punish','1',1,'申诉通过',3,'2026-03-01 22:51:21.843','2026-03-01 22:51:15.463','2026-03-01 22:51:15.463'),(27,1,11,11,'punish','1',1,'申诉通过',3,'2026-03-01 22:52:13.418','2026-03-01 22:52:08.010','2026-03-01 22:52:08.010'),(28,1,15,15,'punish','1',1,'申诉通过',3,'2026-03-01 22:57:25.325','2026-03-01 22:57:18.846','2026-03-01 22:57:18.846'),(29,1,18,18,'punish','1',1,'申诉通过',3,'2026-03-01 23:06:31.446','2026-03-01 23:06:10.709','2026-03-01 23:06:10.709'),(30,1,17,17,'punish','qqw',1,'申诉通过',3,'2026-03-01 23:06:28.467','2026-03-01 23:06:15.590','2026-03-01 23:06:15.590'),(31,1,16,16,'punish','q',1,'申诉通过',3,'2026-03-01 23:06:25.275','2026-03-01 23:06:18.907','2026-03-01 23:06:18.907'),(32,1,20,20,'punish','11',1,'申诉通过',3,'2026-03-01 23:12:20.838','2026-03-01 23:12:15.541','2026-03-01 23:12:15.541'),(33,1,21,21,'punish','232',1,'申诉通过',3,'2026-03-01 23:14:42.591','2026-03-01 23:14:36.569','2026-03-01 23:14:36.569');
/*!40000 ALTER TABLE `appeal` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `comment`
--

DROP TABLE IF EXISTS `comment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `comment` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `post_id` bigint unsigned NOT NULL,
  `user_id` bigint unsigned NOT NULL,
  `parent_id` bigint unsigned NOT NULL DEFAULT '0',
  `root_id` bigint unsigned NOT NULL DEFAULT '0',
  `content` text NOT NULL,
  `floor` int NOT NULL DEFAULT '0',
  `at_users` json DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT '0',
  `like_count` int NOT NULL DEFAULT '0',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_post_root_floor` (`post_id`,`root_id`,`floor`),
  KEY `idx_user` (`user_id`),
  KEY `idx_parent` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `comment`
--

LOCK TABLES `comment` WRITE;
/*!40000 ALTER TABLE `comment` DISABLE KEYS */;
INSERT INTO `comment` VALUES (5,5,2,0,5,'哈哈哈',1,NULL,0,1,'2026-03-01 18:19:05.078','2026-03-01 18:19:05.080'),(8,12,1,0,8,'123123',1,NULL,0,1,'2026-03-01 22:20:39.962','2026-03-01 22:20:39.964'),(9,8,1,0,9,'好的',1,NULL,0,0,'2026-03-01 22:21:11.524','2026-03-01 22:21:11.524'),(10,5,1,0,10,'11',2,NULL,0,0,'2026-03-01 22:32:20.764','2026-03-01 22:32:20.766'),(11,12,1,0,11,'11',2,NULL,0,0,'2026-03-01 22:51:40.423','2026-03-01 22:51:40.424'),(12,5,11,0,12,'啦啦啦',3,NULL,0,0,'2026-03-02 01:22:50.175','2026-03-02 01:22:50.177'),(13,5,11,12,12,'？？？？？',0,NULL,0,0,'2026-03-02 01:23:09.184','2026-03-02 01:23:09.184'),(14,5,11,13,12,'哈哈哈',0,NULL,0,0,'2026-03-02 01:23:15.594','2026-03-02 01:23:15.594'),(15,6,11,0,15,'123',1,NULL,0,0,'2026-03-02 01:24:56.859','2026-03-02 01:24:56.861');
/*!40000 ALTER TABLE `comment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `comment_like`
--

DROP TABLE IF EXISTS `comment_like`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `comment_like` (
  `comment_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`comment_id`,`user_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_comment_id` (`comment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `comment_like`
--

LOCK TABLES `comment_like` WRITE;
/*!40000 ALTER TABLE `comment_like` DISABLE KEYS */;
INSERT INTO `comment_like` VALUES (5,2,'2026-03-01 18:19:10'),(8,1,'2026-03-01 22:20:41');
/*!40000 ALTER TABLE `comment_like` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `favorite_folder`
--

DROP TABLE IF EXISTS `favorite_folder`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `favorite_folder` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint unsigned NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `is_default` tinyint NOT NULL DEFAULT '0',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `favorite_folder`
--

LOCK TABLES `favorite_folder` WRITE;
/*!40000 ALTER TABLE `favorite_folder` DISABLE KEYS */;
INSERT INTO `favorite_folder` VALUES (1,10,'默认收藏夹','系统默认收藏夹',1,'2026-03-01 20:46:40.804','2026-03-01 20:46:40.804'),(2,1,'cos','cosplay收藏',0,'2026-03-01 23:26:00.357','2026-03-01 23:26:00.357'),(3,15,'默认收藏夹','系统默认收藏夹',1,'2026-03-01 23:34:27.270','2026-03-01 23:34:27.270'),(4,10,'日常',NULL,0,'2026-03-01 23:38:44.925','2026-03-01 23:38:44.925'),(5,1,'默认收藏夹','系统默认收藏夹',1,'2026-03-01 23:44:01.000','2026-03-01 23:44:01.000'),(6,2,'默认收藏夹','系统默认收藏夹',1,'2026-03-01 23:44:01.000','2026-03-01 23:44:01.000'),(7,3,'默认收藏夹','系统默认收藏夹',1,'2026-03-01 23:44:01.000','2026-03-01 23:44:01.000'),(8,4,'默认收藏夹','系统默认收藏夹',1,'2026-03-01 23:44:01.000','2026-03-01 23:44:01.000'),(9,5,'默认收藏夹','系统默认收藏夹',1,'2026-03-01 23:44:01.000','2026-03-01 23:44:01.000'),(10,6,'默认收藏夹','系统默认收藏夹',1,'2026-03-01 23:44:01.000','2026-03-01 23:44:01.000'),(11,7,'默认收藏夹','系统默认收藏夹',1,'2026-03-01 23:44:01.000','2026-03-01 23:44:01.000'),(12,8,'默认收藏夹','系统默认收藏夹',1,'2026-03-01 23:44:01.000','2026-03-01 23:44:01.000'),(13,9,'默认收藏夹','系统默认收藏夹',1,'2026-03-01 23:44:01.000','2026-03-01 23:44:01.000'),(14,11,'默认收藏夹','系统默认收藏夹',1,'2026-03-01 23:44:01.000','2026-03-01 23:44:01.000'),(15,12,'默认收藏夹','系统默认收藏夹',1,'2026-03-01 23:44:01.000','2026-03-01 23:44:01.000'),(16,13,'默认收藏夹','系统默认收藏夹',1,'2026-03-01 23:44:01.000','2026-03-01 23:44:01.000'),(17,14,'默认收藏夹','系统默认收藏夹',1,'2026-03-01 23:44:01.000','2026-03-01 23:44:01.000'),(18,3,'日常穿搭',NULL,0,'2026-03-02 02:09:40.485','2026-03-02 02:09:40.485');
/*!40000 ALTER TABLE `favorite_folder` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `favorite_item`
--

DROP TABLE IF EXISTS `favorite_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `favorite_item` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `folder_id` bigint unsigned NOT NULL,
  `user_id` bigint unsigned NOT NULL,
  `post_id` bigint unsigned NOT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_folder_post` (`folder_id`,`post_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `favorite_item`
--

LOCK TABLES `favorite_item` WRITE;
/*!40000 ALTER TABLE `favorite_item` DISABLE KEYS */;
INSERT INTO `favorite_item` VALUES (2,2,1,12,'2026-03-01 23:26:10.350'),(7,1,10,12,'2026-03-01 23:44:32.737'),(8,7,3,12,'2026-03-01 23:45:32.824'),(10,14,11,12,'2026-03-02 01:08:55.420');
/*!40000 ALTER TABLE `favorite_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notify`
--

DROP TABLE IF EXISTS `notify`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notify` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint unsigned NOT NULL,
  `type` varchar(32) NOT NULL,
  `ref_id` bigint unsigned DEFAULT NULL,
  `content` varchar(255) DEFAULT NULL,
  `is_read` tinyint NOT NULL DEFAULT '0',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_user_read` (`user_id`,`is_read`),
  KEY `idx_created` (`created_at`)
) ENGINE=InnoDB AUTO_INCREMENT=95 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notify`
--

LOCK TABLES `notify` WRITE;
/*!40000 ALTER TABLE `notify` DISABLE KEYS */;
INSERT INTO `notify` VALUES (1,2,'user_ban',1,'您的账号已被封禁，原因：封禁test。如有异议，可提交申诉',1,'2026-03-01 18:18:53.497'),(2,2,'user_unban',NULL,'您的账号已解封，可以正常使用',1,'2026-03-01 19:24:57.355'),(3,2,'user_ban',2,'您的账号已被封禁，原因：账号封禁测试。如有异议，可提交申诉',1,'2026-03-01 19:25:47.001'),(4,2,'appeal_approve',1,'您的账号申诉已通过，账号已解封，可以正常使用',1,'2026-03-01 19:26:45.557'),(5,2,'user_mute',3,'您已被管理员禁言，原因：禁言测试，禁言至 2026-03-02 19:27',1,'2026-03-01 19:27:48.117'),(6,2,'follow',10,'用户 曾博儒 关注了你',1,'2026-03-01 19:50:23.345'),(7,2,'appeal_approve',5,'您的评论申诉已通过，内容已恢复显示',1,'2026-03-01 20:03:15.184'),(8,2,'appeal_approve',6,'您的作品申诉已通过，内容已恢复显示',1,'2026-03-01 20:03:37.527'),(9,10,'report_result',4,'您对作品《违规测试》的举报已处理。结果：举报无效，内容已恢复。',1,'2026-03-01 20:09:53.561'),(10,2,'content_restored',10,'您的作品《违规测试》经审核无违规，已恢复显示。',1,'2026-03-01 20:09:53.566'),(11,10,'report_result',3,'您对评论的举报已处理。结果：举报无效，内容已恢复。',1,'2026-03-01 20:09:55.129'),(12,2,'content_restored',7,'您的评论经审核无违规，已恢复显示。',1,'2026-03-01 20:09:55.131'),(13,2,'appeal_approve',7,'您的评论申诉已通过，内容已恢复显示',1,'2026-03-01 20:17:33.571'),(14,10,'report_result',6,'您对作品《违规测试》的举报已处理。结果：举报无效，内容已恢复。',1,'2026-03-01 20:19:16.629'),(15,2,'content_restored',10,'您的作品《违规测试》经审核无违规，已恢复显示。',1,'2026-03-01 20:19:16.630'),(16,2,'appeal_approve',8,'您的作品申诉已通过，内容已恢复显示',1,'2026-03-01 20:24:07.576'),(17,2,'content_reported',7,'您的评论因被举报已暂时隐藏，管理员将进行审核。如需说明情况，请前往申诉中心。',1,'2026-03-01 20:26:33.428'),(18,10,'report_result',7,'您对评论的举报已处理。结果：举报无效，内容已恢复。',1,'2026-03-01 20:27:20.936'),(19,2,'content_restored',7,'您的评论经审核无违规，已恢复显示。',1,'2026-03-01 20:27:20.937'),(20,2,'content_reported',10,'您的作品《违规测试》因被举报已暂时隐藏，管理员将进行审核。如需说明情况，请前往申诉中心。',1,'2026-03-01 20:28:08.927'),(21,2,'appeal_reject',10,'您的申诉已被驳回，原因：不通过',1,'2026-03-01 20:28:47.567'),(22,2,'appeal_approve',11,'您的作品申诉已通过，内容已恢复显示',1,'2026-03-01 20:29:33.208'),(23,2,'content_reported',10,'您的作品《违规测试》因被举报已暂时隐藏，管理员将进行审核。如需说明情况，请前往申诉中心。',1,'2026-03-01 20:29:57.861'),(24,10,'report_result',9,'您对作品《违规测试》的举报已处理。结果：举报属实，内容已下架。感谢您的反馈。',1,'2026-03-01 20:30:47.018'),(25,2,'content_removed',10,'您的作品《违规测试》因违规已被下架。原因：违反社区规定',1,'2026-03-01 20:30:47.020'),(26,2,'appeal_approve',13,'您的作品申诉已通过，内容已恢复显示',1,'2026-03-01 20:40:43.747'),(27,2,'content_reported',10,'您的作品《违规测试》因被举报已暂时隐藏，管理员将进行审核。如需说明情况，请前往申诉中心。',1,'2026-03-01 20:41:21.822'),(28,10,'report_result',10,'您对作品《违规测试》的举报已处理。结果：举报属实，内容已下架。感谢您的反馈。',1,'2026-03-01 20:41:56.124'),(29,2,'content_removed',10,'您的作品《违规测试》因违规已被下架。原因：1',1,'2026-03-01 20:41:56.125'),(30,2,'appeal_reject',14,'您的申诉已被驳回，原因：11',1,'2026-03-01 20:43:10.385'),(31,2,'appeal_approve',15,'您的作品申诉已通过，内容已恢复显示',1,'2026-03-01 20:43:29.860'),(32,2,'content_reported',10,'您的作品《违规测试》因被举报已暂时隐藏，管理员将进行审核。如需说明情况，请前往申诉中心。',1,'2026-03-01 20:45:52.841'),(33,2,'favorite',5,'曾博儒 收藏了您的作品《2026广州萤火虫漫展最新参展攻略》',1,'2026-03-01 20:46:41.918'),(34,2,'like',5,'曾博儒 点赞了您的作品《2026广州萤火虫漫展最新参展攻略》',1,'2026-03-01 20:46:53.087'),(35,2,'post_delete',10,'您的作品《违规测试》因违规内容已被删除',1,'2026-03-01 21:07:55.451'),(36,10,'report_result',11,'您对作品的举报已处理。结果：举报属实，违规内容已物理删除。感谢您的反馈。',1,'2026-03-01 21:07:55.452'),(37,2,'content_reported',11,'您的作品《测试》因被举报已暂时隐藏，管理员将进行审核。如需说明情况，请前往申诉中心。',1,'2026-03-01 21:08:45.779'),(38,10,'report_result',12,'您对作品《测试》的举报已处理。结果：举报无效，内容已恢复。',1,'2026-03-01 21:35:18.096'),(39,2,'content_restored',11,'您的作品《测试》经审核无违规，已恢复显示。',1,'2026-03-01 21:35:18.099'),(40,2,'content_reported',11,'您的作品《测试》因被举报已暂时隐藏，管理员将进行审核。如需说明情况，请前往申诉中心。',1,'2026-03-01 21:36:16.908'),(41,10,'report_result',13,'您对作品《测试》的举报已处理。结果：举报属实，内容已下架。感谢您的反馈。',1,'2026-03-01 21:36:32.641'),(42,2,'content_removed',11,'您的作品《测试》因违规已被下架。原因：',1,'2026-03-01 21:36:32.642'),(43,10,'follow',3,'用户 管理员 关注了你',1,'2026-03-01 21:37:21.790'),(44,2,'appeal_approve',16,'您的作品申诉已通过，内容已恢复显示',1,'2026-03-01 21:42:12.636'),(45,2,'post_delete',11,'您的作品《测试》因违规内容已被删除',1,'2026-03-01 21:42:36.345'),(46,2,'follow',1,'用户 haha 关注了你',1,'2026-03-01 21:43:28.433'),(47,1,'user_ban',4,'您的账号已被封禁，原因：test。如有异议，可提交申诉',1,'2026-03-01 22:04:52.944'),(48,1,'appeal_reject',17,'您的申诉已被驳回，原因：1',1,'2026-03-01 22:05:55.562'),(49,1,'user_unban',NULL,'您的账号已解封，可以正常使用',1,'2026-03-01 22:06:21.336'),(50,1,'appeal_reject',18,'您的申诉已被驳回，原因：1',1,'2026-03-01 22:06:41.962'),(51,1,'user_ban',5,'您的账号已被封禁，原因：test。如有异议，可提交申诉',1,'2026-03-01 22:14:10.559'),(52,1,'appeal_approve',19,'您的账号申诉已通过，账号已解封，可以正常使用',1,'2026-03-01 22:14:51.370'),(53,1,'user_unban',NULL,'您的账号已解封，可以正常使用',1,'2026-03-01 22:14:51.370'),(54,1,'user_ban',6,'您的账号已被封禁，原因：1。如有异议，可提交申诉',1,'2026-03-01 22:15:18.747'),(55,1,'appeal_approve',20,'您的账号申诉已通过，账号已解封，可以正常使用',1,'2026-03-01 22:18:57.006'),(56,1,'user_ban',7,'您的账号已被封禁，原因：12。如有异议，可提交申诉',1,'2026-03-01 22:19:18.160'),(57,1,'user_unban',NULL,'您的账号已解封，可以正常使用',1,'2026-03-01 22:19:27.498'),(58,1,'user_mute',8,'您已被管理员禁言，原因：1232，禁言至 2026-03-02 22:19',1,'2026-03-01 22:19:39.715'),(59,10,'comment',12,'haha 评论了您的作品《动漫图片分享》',1,'2026-03-01 22:20:39.967'),(60,1,'user_warn',9,'您收到了管理员警告，原因：11',1,'2026-03-01 22:20:52.714'),(61,2,'comment',8,'haha 评论了您的作品《动漫二次元谷子周边关于拼团的一些事儿》',1,'2026-03-01 22:21:11.527'),(62,1,'user_mute',10,'您已被管理员禁言，原因：1，禁言至 2026-03-02 22:28',1,'2026-03-01 22:28:59.614'),(63,2,'comment',5,'haha 评论了您的作品《2026广州萤火虫漫展最新参展攻略》',1,'2026-03-01 22:32:20.774'),(64,1,'user_warn',11,'您收到了管理员警告，原因：11',1,'2026-03-01 22:37:57.530'),(65,1,'user_warn',12,'您收到了管理员警告，原因：22',1,'2026-03-01 22:48:45.114'),(66,1,'user_mute',13,'您已被管理员禁言，原因：1，永久禁言',1,'2026-03-01 22:49:15.250'),(67,1,'user_ban',14,'您的账号已被封禁，原因：w。如有异议，可提交申诉',1,'2026-03-01 22:49:27.034'),(68,1,'appeal_approve',24,'您的账号申诉已通过，账号已解封，可以正常使用',1,'2026-03-01 22:49:51.986'),(69,10,'comment',12,'haha 评论了您的作品《动漫图片分享》',1,'2026-03-01 22:51:40.430'),(70,1,'user_mute',15,'您已被管理员禁言，原因：1，永久禁言',1,'2026-03-01 22:57:00.857'),(71,1,'user_warn',16,'您收到了管理员警告，原因：11',1,'2026-03-01 22:57:41.325'),(72,1,'user_warn',17,'您收到了管理员警告，原因：ss',1,'2026-03-01 22:57:54.604'),(73,1,'user_warn',18,'您收到了管理员警告，原因：ddff',1,'2026-03-01 22:58:01.558'),(74,1,'user_warn',19,'您收到了管理员警告，原因：1',1,'2026-03-01 23:07:59.711'),(75,1,'user_warn',20,'您收到了管理员警告，原因：sdsd',1,'2026-03-01 23:08:18.828'),(76,1,'user_warn',21,'您收到了管理员警告，原因：22',1,'2026-03-01 23:14:20.678'),(77,10,'favorite',12,'haha 收藏了您的作品《动漫图片分享》',1,'2026-03-01 23:26:10.358'),(78,10,'follow',1,'用户 haha 关注了你',1,'2026-03-01 23:26:14.396'),(79,2,'favorite',7,'haha 收藏了您的作品《cos play喜多川海梦》',1,'2026-03-01 23:26:38.511'),(80,2,'favorite',5,'haha 收藏了您的作品《2026广州萤火虫漫展最新参展攻略》',1,'2026-03-01 23:32:50.310'),(81,2,'favorite',8,'曾博儒 收藏了您的作品《动漫二次元谷子周边关于拼团的一些事儿》',1,'2026-03-01 23:37:30.231'),(82,10,'favorite',12,'管理员 收藏了您的作品《动漫图片分享》',1,'2026-03-01 23:45:32.826'),(83,2,'favorite',5,'曾博儒 收藏了您的作品《2026广州萤火虫漫展最新参展攻略》',1,'2026-03-02 00:33:31.440'),(84,2,'follow',11,'用户 jack 关注了你',1,'2026-03-02 01:07:36.680'),(85,10,'favorite',12,'jack 收藏了您的作品《动漫图片分享》',0,'2026-03-02 01:08:55.429'),(86,2,'follow',11,'用户 jack 关注了你',1,'2026-03-02 01:15:26.449'),(87,2,'comment',5,'jack 评论了您的作品《2026广州萤火虫漫展最新参展攻略》',1,'2026-03-02 01:22:50.182'),(88,2,'like',5,'jack 点赞了您的作品《2026广州萤火虫漫展最新参展攻略》',1,'2026-03-02 01:23:19.024'),(89,2,'comment',6,'jack 评论了您的作品《cos妆化妆用品》',1,'2026-03-02 01:24:56.868'),(90,11,'content_reported',18,'您的作品《水印测试》因被举报已暂时隐藏，管理员将进行审核。如需说明情况，请前往申诉中心。',0,'2026-03-02 01:38:55.633'),(91,2,'report_result',14,'您对作品《水印测试》的举报已处理。结果：举报无效，内容已恢复。',1,'2026-03-02 01:39:16.358'),(92,11,'content_restored',18,'您的作品《水印测试》经审核无违规，已恢复显示。',0,'2026-03-02 01:39:16.359'),(93,11,'favorite',18,'管理员 收藏了您的作品《水印测试》',0,'2026-03-02 02:06:39.913'),(94,11,'like',18,'管理员 点赞了您的作品《水印测试》',0,'2026-03-02 02:06:51.210');
/*!40000 ALTER TABLE `notify` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `op_log`
--

DROP TABLE IF EXISTS `op_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `op_log` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint unsigned DEFAULT NULL,
  `action` varchar(128) NOT NULL,
  `ip` varchar(64) DEFAULT NULL,
  `ua` varchar(255) DEFAULT NULL,
  `detail` json DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_user_action` (`user_id`,`created_at`),
  KEY `idx_action` (`action`)
) ENGINE=InnoDB AUTO_INCREMENT=62 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `op_log`
--

LOCK TABLES `op_log` WRITE;
/*!40000 ALTER TABLE `op_log` DISABLE KEYS */;
INSERT INTO `op_log` VALUES (1,3,'user:ban','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"封禁test\", \"userId\": 2}','2026-03-01 18:18:53.499'),(2,NULL,'user:unban','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"userId\": 2}','2026-03-01 19:24:57.377'),(3,3,'admin:unban_user','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"targetUserId\": 2}','2026-03-01 19:24:57.388'),(4,3,'user:ban','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"账号封禁测试\", \"userId\": 2}','2026-03-01 19:25:47.002'),(5,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 1, \"handleReason\": \"申诉通过\"}','2026-03-01 19:26:45.558'),(6,3,'user:mute','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"endAt\": \"2026-03-02T19:27:48.1098168\", \"reason\": \"禁言测试\", \"userId\": 2}','2026-03-01 19:27:48.118'),(7,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 2, \"handleReason\": \"申诉通过\"}','2026-03-01 19:39:57.790'),(8,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 3, \"handleReason\": \"申诉通过\"}','2026-03-01 19:53:57.158'),(9,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 4, \"handleReason\": \"申诉通过\"}','2026-03-01 19:55:45.923'),(10,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 5, \"handleReason\": \"申诉通过\"}','2026-03-01 20:03:15.185'),(11,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 6, \"handleReason\": \"申诉通过\"}','2026-03-01 20:03:37.529'),(12,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 7, \"handleReason\": \"申诉通过\"}','2026-03-01 20:17:33.575'),(13,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 8, \"handleReason\": \"申诉通过\"}','2026-03-01 20:24:07.583'),(14,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 2, \"appealId\": 10, \"handleReason\": \"不通过\"}','2026-03-01 20:28:47.571'),(15,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 11, \"handleReason\": \"申诉通过\"}','2026-03-01 20:29:33.208'),(16,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 13, \"handleReason\": \"申诉通过\"}','2026-03-01 20:40:43.751'),(17,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 2, \"appealId\": 14, \"handleReason\": \"11\"}','2026-03-01 20:43:10.386'),(18,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 15, \"handleReason\": \"申诉通过\"}','2026-03-01 20:43:29.861'),(19,NULL,'admin:delete_violation_post','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 10, \"reason\": \"违规内容，已物理删除\"}','2026-03-01 21:07:55.452'),(20,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 16, \"handleReason\": \"申诉通过\"}','2026-03-01 21:42:12.639'),(21,NULL,'admin:delete_violation_post','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 11, \"reason\": \"违规内容，已物理删除\"}','2026-03-01 21:42:36.347'),(22,3,'user:ban','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"test\", \"userId\": 1}','2026-03-01 22:04:52.947'),(23,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 2, \"appealId\": 17, \"handleReason\": \"1\"}','2026-03-01 22:05:55.563'),(24,NULL,'user:unban','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"userId\": 1}','2026-03-01 22:06:21.337'),(25,3,'admin:unban_user','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"targetUserId\": 1}','2026-03-01 22:06:21.341'),(26,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 2, \"appealId\": 18, \"handleReason\": \"1\"}','2026-03-01 22:06:41.963'),(27,3,'user:ban','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"test\", \"userId\": 1}','2026-03-01 22:14:10.562'),(28,3,'user:unban','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"userId\": 1}','2026-03-01 22:14:51.371'),(29,3,'admin:unban_user','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"targetUserId\": 1}','2026-03-01 22:14:51.375'),(30,3,'user:ban','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"1\", \"userId\": 1}','2026-03-01 22:15:18.748'),(31,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 20, \"handleReason\": \"申诉通过\"}','2026-03-01 22:18:57.006'),(32,3,'user:ban','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"12\", \"userId\": 1}','2026-03-01 22:19:18.162'),(33,3,'user:unban','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"userId\": 1}','2026-03-01 22:19:27.498'),(34,3,'admin:unban_user','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"targetUserId\": 1}','2026-03-01 22:19:27.502'),(35,3,'user:mute','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"endAt\": \"2026-03-02T22:19:39.7122046\", \"reason\": \"1232\", \"userId\": 1}','2026-03-01 22:19:39.716'),(36,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 21, \"handleReason\": \"申诉通过\"}','2026-03-01 22:20:30.896'),(37,3,'user:warn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"11\", \"userId\": 1}','2026-03-01 22:20:52.714'),(38,3,'user:mute','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"endAt\": \"2026-03-02T22:28:59.5957061\", \"reason\": \"1\", \"userId\": 1}','2026-03-01 22:28:59.619'),(39,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 23, \"handleReason\": \"申诉通过\"}','2026-03-01 22:31:58.397'),(40,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 22, \"handleReason\": \"申诉通过\"}','2026-03-01 22:32:02.027'),(41,3,'user:warn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"11\", \"userId\": 1}','2026-03-01 22:37:57.531'),(42,3,'user:warn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"22\", \"userId\": 1}','2026-03-01 22:48:45.115'),(43,3,'user:mute','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"endAt\": null, \"reason\": \"1\", \"userId\": 1}','2026-03-01 22:49:15.251'),(44,3,'user:ban','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"w\", \"userId\": 1}','2026-03-01 22:49:27.034'),(45,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 24, \"handleReason\": \"申诉通过\"}','2026-03-01 22:49:51.987'),(46,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 25, \"handleReason\": \"申诉通过\"}','2026-03-01 22:51:05.191'),(47,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 26, \"handleReason\": \"申诉通过\"}','2026-03-01 22:51:21.845'),(48,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 27, \"handleReason\": \"申诉通过\"}','2026-03-01 22:52:13.419'),(49,3,'user:mute','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"endAt\": null, \"reason\": \"1\", \"userId\": 1}','2026-03-01 22:57:00.858'),(50,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 28, \"handleReason\": \"申诉通过\"}','2026-03-01 22:57:25.326'),(51,3,'user:warn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"11\", \"userId\": 1}','2026-03-01 22:57:41.325'),(52,3,'user:warn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"ss\", \"userId\": 1}','2026-03-01 22:57:54.604'),(53,3,'user:warn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"ddff\", \"userId\": 1}','2026-03-01 22:58:01.558'),(54,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 31, \"handleReason\": \"申诉通过\"}','2026-03-01 23:06:25.285'),(55,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 30, \"handleReason\": \"申诉通过\"}','2026-03-01 23:06:28.471'),(56,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 29, \"handleReason\": \"申诉通过\"}','2026-03-01 23:06:31.449'),(57,3,'user:warn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"1\", \"userId\": 1}','2026-03-01 23:07:59.712'),(58,3,'user:warn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"sdsd\", \"userId\": 1}','2026-03-01 23:08:18.828'),(59,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 32, \"handleReason\": \"申诉通过\"}','2026-03-01 23:12:20.851'),(60,3,'user:warn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"22\", \"userId\": 1}','2026-03-01 23:14:20.678'),(61,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 33, \"handleReason\": \"申诉通过\"}','2026-03-01 23:14:42.593');
/*!40000 ALTER TABLE `op_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `permission`
--

DROP TABLE IF EXISTS `permission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `permission` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `code` varchar(128) NOT NULL,
  `name` varchar(128) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_perm_code` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `permission`
--

LOCK TABLES `permission` WRITE;
/*!40000 ALTER TABLE `permission` DISABLE KEYS */;
INSERT INTO `permission` VALUES (1,'admin:all','管理员全部权限','管理员所有操作权限','2026-01-17 17:20:39.789','2026-01-17 17:20:39.789'),(2,'post:create','发布作品','创建新作品','2026-01-17 17:20:39.789','2026-01-17 17:20:39.789'),(3,'post:edit','编辑作品','编辑自己的作品','2026-01-17 17:20:39.789','2026-01-17 17:20:39.789'),(4,'post:delete','删除作品','删除自己的作品','2026-01-17 17:20:39.789','2026-01-17 17:20:39.789'),(5,'post:audit','审核作品','审核用户提交的作品','2026-01-17 17:20:39.789','2026-01-17 17:20:39.789'),(6,'user:ban','封禁用户','封禁违规用户','2026-01-17 17:20:39.789','2026-01-17 17:20:39.789'),(7,'comment:create','发表评论','发表评论','2026-01-17 17:20:39.789','2026-01-17 17:20:39.789'),(8,'comment:delete','删除评论','删除评论','2026-01-17 17:20:39.789','2026-01-17 17:20:39.789');
/*!40000 ALTER TABLE `permission` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `post`
--

DROP TABLE IF EXISTS `post`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `post` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `author_id` bigint unsigned NOT NULL,
  `title` varchar(200) NOT NULL,
  `content` mediumtext,
  `images` json DEFAULT NULL,
  `series_tags` json DEFAULT NULL,
  `section` varchar(10) DEFAULT NULL COMMENT '展区：技巧/妆造/展会/其他',
  `watermark_flag` tinyint NOT NULL DEFAULT '0',
  `status` tinyint NOT NULL DEFAULT '0',
  `audit_status` tinyint NOT NULL DEFAULT '0',
  `audit_reason` varchar(255) DEFAULT NULL,
  `view_count` bigint NOT NULL DEFAULT '0',
  `like_count` bigint NOT NULL DEFAULT '0',
  `fav_count` bigint NOT NULL DEFAULT '0',
  `comment_count` bigint NOT NULL DEFAULT '0',
  `hot_score` bigint NOT NULL DEFAULT '0',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  `deleted` tinyint NOT NULL DEFAULT '0',
  `is_pinned` tinyint(1) DEFAULT '0' COMMENT '是否置顶：0否 1是',
  `is_featured` tinyint(1) DEFAULT '0' COMMENT '是否精华：0否 1是',
  `tags` json DEFAULT NULL COMMENT '统一标签',
  PRIMARY KEY (`id`),
  KEY `idx_author` (`author_id`,`created_at`),
  KEY `idx_audit` (`audit_status`,`status`),
  KEY `idx_hot` (`hot_score`),
  FULLTEXT KEY `ft_post` (`title`,`content`)
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `post`
--

LOCK TABLES `post` WRITE;
/*!40000 ALTER TABLE `post` DISABLE KEYS */;
INSERT INTO `post` VALUES (5,2,'2026广州萤火虫漫展最新参展攻略','2026广州萤火虫动漫游戏嘉年华（简称：广州萤火虫漫展），定于2026年1月1-3日，在广州保利世贸展览馆举行！\n\n[img:http://localhost:8080/uploads/post/31cf4a81-8c01-4d95-87d0-c47041942f70.png]\n广州萤火虫动漫文化发展有限公司（原名：广州市萤火虫动漫文化传播有限公司，简称“萤火虫动漫文化”）成立于2010年，主营业务为动漫、游戏、音乐为主的展览及演出活动，成功运营“萤火虫动漫游戏嘉年华”漫展品牌，并将其推广至北京、上海、广州、成都、武汉、杭州等地，全国地区累积会员突破20万，全网辐射影响力超过50亿，是目前全国规模最大的巡回动漫游戏展会运营机构。\n[b]一、2025广州萤火虫漫展时间+地点+门票\n[/b]\n展会时间：2026年1月1日-3日（共3天）\n\n*每日09:00-17:00（16:00停止检票入场）\n\n展会地点：广州琶洲·保利世贸博览馆1-6号馆\n\n交通路线：地铁琶洲站（8号线/11号线），公交琶洲站-公交车\n\n购票入口：关注【展会一网通】，在对话框发送【广州】，即可获取漫展购票入口。\n\n[img:http://localhost:8080/uploads/post/825493d5-8407-4c3a-8aa6-f7d111034953.png]\n【温馨提示】本届展会须凭购票身份证强实名入场。\n\n[b]二、2025广州萤火虫漫展展馆分布图[/b]\n\n[img:http://localhost:8080/uploads/post/f0a0e554-4b54-4ef2-ac6d-29abe70b829c.png]\n[b]三、2025广州萤火虫漫展参展商\n[/b]\n二游：棕色尘埃、二重螺旋（对应两款票面）\n\n棕色尘埃2\n\n[img:http://localhost:8080/uploads/post/2e4a718e-07cf-4b36-81d2-3856ef31429a.png]\n二重螺旋\n\n[img:http://localhost:8080/uploads/post/69e72bce-bbeb-4c7e-8ab0-352522ac63bf.png]\n[b]四、2025广州萤火虫漫展第一批嘉宾公布！\n[/b]\n活动舞台嘉宾\n\n六木乔、辣可鹿鹿、糖小V、ARARITA、一芢、芭菲水族馆、谢安然、真栗、白狼、菌烨、未名行星、马正阳、原恒星乐队、屑度子\n\n萤光大触阁\n\n黑格子L、西凌萝卜、鱼刺、去冰仙草冻、Julys橘奶司、42°铁、Viva喂娃酱、梁阿渣、烟头、白熊、炎久、苏他、颠茄&小F、super panda\n\n虚拟偶像\n\n萱萱卡娅kaya、病院坂Rei、李豆沙Channel、无前Namee、安晚aWa、汀汀汀TTT、礼墨Sumi、红晓音Akane、伊麦尔Sol、东爱璃Lovely、星汐Seki、帅比笙歌超可爱ovo、南町Nighting、Akie秋绘、黎鸽、穆小冷、灰音Haine、夜永awa、安晴Ankii、鲸鱼娘西丝特、希丝奈cise、咲间妮娜、莱妮娅Lynia、白紫茉莉、白切鸽\n\n[b]五、2025广州萤火虫漫展特邀嘉宾&虚拟偶像\n[/b]\n官方板娘\n\n是辞妹o、魔法少女蕉\n\n特邀COSER\n\nFihanna、墨见、鱼子言、渡江、不鱼Sena、图图堡、凫笙有鹤、呱呱小言、红烧离离不好吃、枫枫子不说话、酒井奈奈奈、凌野_Ayano、米苏、猫君君、巨无霸鸡腿堡、魅力魔芋爽、梦泽、浅浅ASAKI、川川不是串串、燃灼焰、想睡觉的念念、氧气黑猫、Viku猫梨梨、沫瑾瑾、一只大王哀、桔子鱼、宾哔哔、柃江、阿潼mu、殷洛洛、特效药、思凉poi、喵喵不吃鱼\n\nWH模玩区特邀玩家\n\n尾哥、大北森森、百里研茉、素子的拼胶日常、一只鹤辞\n\n萤火虫×画师pilyeon特展\n\nPilyeon\n\n主持人\n\n阿十、般若菠萝包、落落\n\n[b]六、2025广州萤火虫漫展展会内容\n[/b]\n\n[img:http://localhost:8080/uploads/post/cc5b7d2a-dd68-437d-951f-f62f95091c79.png]\n\n[img:http://localhost:8080/uploads/post/fcd012ad-8532-45b9-b87f-4cf968de2b0f.png]\n\n[b]九、2025广州萤火虫漫展交通指南\n[/b]\n地点：广州琶洲·保利世贸博览馆1-6号馆\n\n地址：广州市海珠区新港东路1000号\n\n地铁：8号线“琶洲”站C出口\n\n公交：琶洲站（B7路、B7快线、大学城3线、229路、262路、304路、461路、564路）\n\n火车：\n\n广州火车南站\n\n1、出租车：路程约22公里，时间约30分钟。\n\n2、地铁：约55分钟。搭乘2号线（嘉禾望岗方向）至昌岗站换乘8号线（万盛围方向）至琶洲站C出口。\n\n广州火车东站\n\n1、出租车：路程约11公里，时间约30分钟。\n\n2、地铁：约30分钟。搭乘3号线（体育西路方向）至体育西路站换乘3号线（番禺广场方向）至客村站，再换乘8号线（万盛围方向）至琶洲站C出口。\n\n3、公交：约70分钟。搭乘旅游3线（琶洲石基村总站方向）至琶洲站。\n\n飞机：\n\n机场快线：可选择机场快线10号线到达新珠江酒店后，再转乘229路公交车抵达博览馆。\n\n出租车：路程约43公里，时间约45分钟。\n\n地铁：搭乘3号线（体育西路方向）至体育西路站换乘3号线（番禺广场方向）至客村站，再换乘8号线（万盛围方向）至琶洲站C出口。','[\"http://localhost:8080/uploads/post/31cf4a81-8c01-4d95-87d0-c47041942f70.png\", \"http://localhost:8080/uploads/post/825493d5-8407-4c3a-8aa6-f7d111034953.png\", \"http://localhost:8080/uploads/post/f0a0e554-4b54-4ef2-ac6d-29abe70b829c.png\", \"http://localhost:8080/uploads/post/2e4a718e-07cf-4b36-81d2-3856ef31429a.png\", \"http://localhost:8080/uploads/post/69e72bce-bbeb-4c7e-8ab0-352522ac63bf.png\", \"http://localhost:8080/uploads/post/cc5b7d2a-dd68-437d-951f-f62f95091c79.png\", \"http://localhost:8080/uploads/post/fcd012ad-8532-45b9-b87f-4cf968de2b0f.png\"]',NULL,'展会',1,0,1,NULL,22,3,0,5,47,'2026-03-01 17:52:59.702','2026-03-01 17:52:59.702',0,1,0,'[\"广州萤火虫漫展\", \"广州漫展\", \"广州萤火虫\"]'),(6,2,'cos妆化妆用品','一、底妆：妆前保湿，隔离（防晒），遮暇，粉底液（粉底膏），散粉（粉饼）\n①妆前保湿我就不多说了，根据个人肤质选择自己经济能够承受范围内好一点的护肤品就行\n②隔离（防晒）：隔离我用的ZFC的，防晒我用的曼秀雷敦的小红瓶\n③粉底液（粉底膏）：这两个我都是用的ZFC家的，个人感觉，粉底膏的遮暇跟持妆比粉底液要好很多，但是，他干，当然，这个不影响出正片\n④散粉（粉饼）：散粉我用的ZFC的，粉饼，这个东西我真没有，你们多看看别人的测评啥的根据自己肤质选个吧 \n\n[img:http://localhost:8080/uploads/post/76ed2df8-3585-4454-9ac5-b7ab8fe02e2b.png]\n二、彩妆：眼影，腮红，修容，眉笔，口红，眼线\n①眼影我买的Gorgeous me，应该是这个名字，反正就是一个不会读的，基本cos妆就够用了，至于日常妆，这个可以去其他美妆博主那里看，有超级无敌多，\n②腮红：我用的TZ家的盘子，显色度异常高，cos妆基本就够用了\n③修容：问就是娘家的，便宜，当然，too cool for school的修容个人感觉也不错，就是感觉真假不好辨认\n④眉笔：亨丝1818眉笔，便宜，色多，就是容易结块，持妆度不好\n⑤口红：wet N wild（维特娃）这个便宜色多，显色度也不错，其他的都是我跟着其他博主买的，我就不多说了\n⑥眼线：这个有眼线液，眼线液笔，眼线膏，我都是淘宝搜的然后买个便宜的就行，眼线膏tonymoly、深蓝啊这些都可以，最便宜的那种九块九的画假双还行，画眼线不行，眼线液多年不用了，就不多说了，眼线液笔我就是淘宝九块九两支的，就是有点容易脱妆，推荐毛笔头的，海绵头的画的不够细 ，所以个人不是很喜欢 \n\n[img:http://localhost:8080/uploads/post/214bd4ea-6d51-4cfa-8b43-988e7eb5329d.png]\n\n[img:http://localhost:8080/uploads/post/1a201ed4-759a-4e5a-9a87-bf3440dc0339.png]\n三、其他杂物\n①修眉刀片：羽毛牌，便宜\n②彩色眼线笔：不知道啥牌子，淘宝随便买的\n③双眼皮贴：蕾丝双眼皮贴，不是遇水即粘的那种，是需要自己用胶水粘的\n④假睫毛：汇源的，常用的就这三种，还有眼尾加长款，不太常用 \n\n[img:http://localhost:8080/uploads/post/d58064a7-31df-432a-81dd-8aea3d6870d5.png]\n就这些了，其他的还有啥想知道的就去别人那里看吧，问就是我也不知道，你们看着买','[\"http://localhost:8080/uploads/post/76ed2df8-3585-4454-9ac5-b7ab8fe02e2b.png\", \"http://localhost:8080/uploads/post/214bd4ea-6d51-4cfa-8b43-988e7eb5329d.png\", \"http://localhost:8080/uploads/post/1a201ed4-759a-4e5a-9a87-bf3440dc0339.png\", \"http://localhost:8080/uploads/post/d58064a7-31df-432a-81dd-8aea3d6870d5.png\"]',NULL,'妆造',1,0,1,NULL,6,0,0,1,8,'2026-03-01 18:02:59.686','2026-03-01 18:02:59.686',0,0,0,'[\"化妆品\", \"美妆\", \"好物分享\", \"cos妆用品\"]'),(7,2,'cos play喜多川海梦','[img:http://localhost:8080/uploads/post/3e0bd2fa-1a48-4f2d-beca-56cf809eaad3.png]\n\n[img:http://localhost:8080/uploads/post/61b78cca-5582-44d0-a073-563fac9d288a.png]\n\n[img:http://localhost:8080/uploads/post/0a265029-7376-47cc-b8d0-b3f6ef0d451b.png]\n\n[img:http://localhost:8080/uploads/post/a8f7015e-3275-48d7-8e00-eb796bd31734.png]\n\n[img:http://localhost:8080/uploads/post/d6c19200-5d2b-46f7-9953-1cc8b102f0fc.png]\n\n[img:http://localhost:8080/uploads/post/ccb28c2f-582f-4d68-acd6-cc306965bb69.png]\n\n[img:http://localhost:8080/uploads/post/5e35d9a0-6cd9-44f4-a400-349f03edf7e6.png]','[\"http://localhost:8080/uploads/post/3e0bd2fa-1a48-4f2d-beca-56cf809eaad3.png\", \"http://localhost:8080/uploads/post/61b78cca-5582-44d0-a073-563fac9d288a.png\", \"http://localhost:8080/uploads/post/0a265029-7376-47cc-b8d0-b3f6ef0d451b.png\", \"http://localhost:8080/uploads/post/a8f7015e-3275-48d7-8e00-eb796bd31734.png\", \"http://localhost:8080/uploads/post/d6c19200-5d2b-46f7-9953-1cc8b102f0fc.png\", \"http://localhost:8080/uploads/post/ccb28c2f-582f-4d68-acd6-cc306965bb69.png\", \"http://localhost:8080/uploads/post/5e35d9a0-6cd9-44f4-a400-349f03edf7e6.png\"]',NULL,'技巧',1,0,1,NULL,11,0,0,0,11,'2026-03-01 18:08:11.182','2026-03-01 18:08:11.182',0,0,0,'[\"coplay\", \" 喜多川海梦\"]'),(8,2,'动漫二次元谷子周边关于拼团的一些事儿','[img:http://localhost:8080/uploads/post/3060b73f-bbb4-49ec-bb53-8c3342d043ce.png]\n大家好\\(//∇//)\\这里是yuki_风天涯～出于不可抗力，我的腰扭到了！！所以现在卧床拍视频有点困难:(\n所以我就打算用专栏的形式更新新的一期，毕竟不能拖延太久嘛....这也是我第一次尝试用专栏，有不足之处还请大家多多指教！\n—————————✨\\(//∇//)\\❤️—————————\n首先关于⚠️【拼团群的寻找渠道】我一般是用闲鱼和微博，搜索番名漫名关键字加拼团就能找到啦。\n               ⚠️【那拼团前我要干什么？】一般来说我会了解这部番/漫的热门情况。那什么叫热门情况？就是每个角色会根据喜爱他人的多少划分为三个大档位，1⃣️热门2⃣️温门3⃣️冷门，越前面也就是喜欢的人越多。更加直接一点呢就是更贵！！！其中热门里面还分为烫门和热门，温门里面分为温热门和温冷门，冷门....已经冷门了你就不要再欺负它了好吗！！\n               ⚠️【我为什么要拼团？】因为你非啊！（挨打）比如说一系列有20个不同的样子，可以抱盒的情况还可以，你就得买一整套而且还会买到你不喜欢的或者不需要的，当然一盒里面随便一抽就是喜欢的欧洲人当我没说?就比如一盒200元，抽一次10元，那你为什么不和一群想要买的人拼这么一盒呢？（这个道理大概大家都懂吧）然后根据你这个角色的热门冷门情况再平均价格，冷门的可能你10块钱都不用交到呢，多好！！！不过热门一个三四十块也挺大可能的嘛毕竟市场大。\n                ⚠️拼团的流程\n1⃣️有一个可可爱爱的团长开团\n嘛就是要有一个组织这场“交钱”活动的人∠( ᐛ 」∠)＿\n2⃣️你们要说你们这进群的小可爱们要什么角色的什么款式的还有你需要几个\n团长会根据这个情况去看要买几盒的！然后如果有多余的就会在闲鱼可能挂出来然后“预定 非现”这种出给其他人\n3⃣️接下来就轮到交钱时间?\n这步没什么好说的了吧！！买谷子量力而行，没有特殊情况请不要跑单哦！\n4⃣️神仙团长下单购买\n5⃣️一群人坐等谷子到团长手里\n6⃣️团长会进行打包然后问你们要地址给你们寄过去你们自己买的\n7⃣️你们开开心心的收到货～\n————————( ´▽` )撒花?—————————\n?这期专栏大概就到这里\n下次我们再叭叭群里具体的一些买的情况啦什么亲妈位啦捡漏位啦什么看上去很让人头疼的！\n还是一样哦有任何疑问都可以来私信戳我，有任何建议都欢迎告诉我。\n感谢你们！！我终于拥有150粉了！！！等疫情好一点了我们搞抽奖好不好(´･ω･`)\n好了这期就到这里，掰掰\n————————————————————————\n其实有人和我说我视频每一期都很短，但是我觉得视频长了就没有耐心去看了，至少我是这样的，你们觉得嘞∠( ᐛ 」∠)＿','[\"http://localhost:8080/uploads/post/3060b73f-bbb4-49ec-bb53-8c3342d043ce.png\"]',NULL,'其他',1,0,1,NULL,12,0,0,1,14,'2026-03-01 18:12:04.371','2026-03-01 18:12:04.371',0,0,0,'[\"动漫\", \"教程\", \"二次元\", \"科普\", \"周边\", \"干货\", \"谷子\", \"徽章\", \"拼团\"]'),(12,10,'动漫图片分享','up喜欢分享一些高质量的cos和动漫图片\n         关注就不会迷路了哟，高清原图在动态\n             点个赞吧，侵权删～ \n[img:http://localhost:8080/uploads/post/c47ef5f6-d03a-4b52-9b06-9e5a8c273f3e.png]\n\n[img:http://localhost:8080/uploads/post/f7e4cc56-cf1c-4951-b76d-faabe9dc5ed2.png]\n\n[img:http://localhost:8080/uploads/post/370771fa-be8c-4a18-a3cf-00633bed2537.png]\n\n[img:http://localhost:8080/uploads/post/716897fc-a352-49fb-9f9e-7a2c064351cb.png]\n点个赞吧','[\"http://localhost:8080/uploads/post/c47ef5f6-d03a-4b52-9b06-9e5a8c273f3e.png\", \"http://localhost:8080/uploads/post/f7e4cc56-cf1c-4951-b76d-faabe9dc5ed2.png\", \"http://localhost:8080/uploads/post/370771fa-be8c-4a18-a3cf-00633bed2537.png\", \"http://localhost:8080/uploads/post/716897fc-a352-49fb-9f9e-7a2c064351cb.png\"]',NULL,'其他',1,0,1,NULL,20,1,4,2,41,'2026-03-01 21:14:02.087','2026-03-01 21:14:02.087',0,0,0,'[\"二次元\", \"高质量\", \"分享\", \"动漫图片\"]'),(15,10,'集邮有没有什么注意事项?','今天我第一次参加漫展，找coser集邮，有点社恐，我先是询问是否能集邮，取得同意后，再进行拍照，但是没有问coser需不需要用美颜相机(后来我才知道好像是要问的)，我用的是原相机拍照，然后返图是一定要返吗？(当时我不知道有返图这回事，后面上网搜才知道，但是Coser也没有加我联系方式，是不是不用返图？)拍完后只说了一句谢谢老师。没有怎么夸他，感觉有点不好意思Σ(ﾟ∀ﾟﾉ)ﾉ。下面是我拍的其中一张(怎么好像拍成死亡视角了˃ʍ˂)\n\n[img:http://localhost:8080/uploads/post/e0e06c3a-1499-4180-b6fe-5e231af597df.png]','[\"http://localhost:8080/uploads/post/e0e06c3a-1499-4180-b6fe-5e231af597df.png\"]',NULL,'其他',1,0,1,NULL,1,0,0,0,1,'2026-03-02 00:39:43.702','2026-03-02 00:39:43.702',0,0,0,'[]'),(16,10,'漫展日期一定要定在5月1日，10月1日吗？真的很讨厌','漫展日期要定在五一，十一期间可以，但是为什么要定在1日这一天，2日，3日，4日不可以吗？1月1日，5月1日，10月1日，中秋节这些日子也是家庭聚餐的日子。为什么一定要1日这一天，等漫展结束，家庭聚餐也结束了。我不守旧，孩子参加漫展我从不阻拦，但我真的很讨厌它的日期定在1日。特别是10月1日国庆节，这么重要的日子家庭人员都在，唯独孩子不在，全家人都要等他。',NULL,NULL,'展会',1,0,1,NULL,0,0,0,0,0,'2026-03-02 00:50:15.322','2026-03-02 00:50:15.322',0,0,0,'[\"漫展\"]'),(17,11,'女装从入门到精通：零基础也能完成的软妹cos妆面','[b]本文新手手残向，不适合高阶选手，如果真的有高阶选手看见…那么欢迎提出意见顺便…扩个列？[/b]\n好啦，言归正传，这次是一个非常非常非常简单的万用软妹cos妆容教程。\n\n[b]因为这篇属于新手向，基本上有手就能完成，文中选用的工具也是以精简为主。所以会有一些“不专业但是好用”的各种奇奇怪怪的旁门左道。\n[/b]\n这些旁门左道[b]我都会标注出来[/b]，等大家学有所成，就可以早点忘掉了（等等？\n\n\n好哒，我们先来看效果图。\n\n这次的例子是和服穹妹。原谅我真的软萌不起来。\n\n[img:http://localhost:8080/uploads/post/f7195d58-b7c1-437c-8e49-29f0e3831a60.png]\n人设图：\n\n[img:http://localhost:8080/uploads/post/e1524186-8915-4935-b603-f5cfc4f9bfd0.png]\n而本文主要义“自娱自乐拍照”和“坐在屋里直播”为目的。真的是好期待收到作业嗷（等等。\n\n当然更期待大家早日毕业，早日摆脱这个简易教程。\n\n还有个重点我一定要放在最前面，就是我们不怕翻车。稍微有点不对称，涂错了等等都不重要。\n\n如果不能补救就拿棉签沾眼唇卸（没有的话沾点植物油）点在涂错的地方。卸掉局部然后重新画。如果是眼影画错将错就错就可以，找个干净的刷子扫一扫，两边看着大概差不多就好。\n\n千万不要多次描！那样很容易变成黑疙瘩（这也是新手最容易出的问题）\n\n我们就想，反正有磨皮美颜滤镜，画错了也没关系。\n\n就放心大胆的画吧。\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n[b]\n[/b]\n[b]\n[/b]','[\"http://localhost:8080/uploads/post/f7195d58-b7c1-437c-8e49-29f0e3831a60.png\", \"http://localhost:8080/uploads/post/e1524186-8915-4935-b603-f5cfc4f9bfd0.png\"]',NULL,'妆造',1,0,1,NULL,0,0,0,0,0,'2026-03-02 01:03:05.999','2026-03-02 01:03:05.999',0,0,0,'[\"苍穹妹\", \"cos妆面\"]'),(18,11,'水印测试','[img:http://localhost:8080/uploads/post/17608eaf-3791-4b6a-a303-1ab379f7eab0.jpg]','[\"http://localhost:8080/uploads/post/17608eaf-3791-4b6a-a303-1ab379f7eab0.jpg\"]',NULL,'技巧',1,0,1,NULL,9,0,0,0,9,'2026-03-02 01:08:28.647','2026-03-02 01:08:28.647',0,0,0,'[]'),(19,14,'漫展双灯拍摄教程+灯光知识科普','[img:http://localhost:8080/uploads/post/05eb04a0-6194-4b14-8a04-7d196f2e4cd4.png]\n首先感谢假期哥哥无私分享这种漫展场照的拍摄思路，视频教学稍后放出。\n\n\n首先我们看图，看下拍摄的最终效果 \n\n[img:http://localhost:8080/uploads/post/fde6ba83-7d5d-4e50-9787-b5bf49d1618e.png]\n\n[img:http://localhost:8080/uploads/post/96fdda3a-d110-42e1-9cec-75013943537f.png]\n\n[img:http://localhost:8080/uploads/post/1653c14c-3cb4-4ee0-9c50-14dffa3cf3c1.png]\n\n[img:http://localhost:8080/uploads/post/08966f2c-f2f3-4754-983a-83e29d6da1c9.png]\n这种漫展场照你喜欢吗？想拍出来这种照片吗？想的话就往下看。\n\n\n拍摄这类场照我们首先要准备什么？\n\n\n首先要有个妹子（这句是废话），还得是可爱的妹子（还是废话）。如果你说约不到这种好看的妹子......等等，漫展上的小姐姐那么多，好看的也很多很多，而且都很乐意被拍，我就不信你约不到！！！！！！\n\n\n现在有小姐姐了，那么进入第二部分，你得有两个灯。我们看这几张图，可以明显看到是两个灯拍摄的，以妹子的视角来看，她的左前方有一个灯，右后方有一个灯。至于我是怎么看出来的其实也很简单，注意看小姐姐鼻子，她鼻子的左半部分是阴影，右半部分是高光，从这里你就能看出来灯源的方向。至于后方的灯怎么看？注意看小姐姐的头发和衣服边缘，你有看到白花花的高光吗？这说明背后有个灯，把人的轮廓打亮了，这就是所谓的轮廓光。 \n\n[img:http://localhost:8080/uploads/post/b7b4db77-7f13-49cf-b529-318ef9449d2f.png]\n接下来我们考虑设备问题，这是两个灯拍的，所以你得买两个灯，到这里可能会有很多人怂了，一听到灯就不想看了。\n\n\n首先这东西不贵，其次这用起来不难！所以听下去！ \n\n[img:http://localhost:8080/uploads/post/f65dfce5-d3bd-4586-be9c-60e01bed19b0.png]\n这是灯阵的布置，你需要购买的设备有：\n\n\n灯架X2\n灯X2（图里的灯是YN560）\n引闪X1\n120cm八角栅格柔光箱X1\nCTO色片一套\n\n\n你最关心的问题来了，价格多少\n灯300、灯架100、引闪200、八角栅格200、CTO20\n加起来1100左右，这个价格我觉得大家应该可以接受吧？\n\n\n实在不行你把背后那个轮廓光不要了！减去400块钱就是700，也能拍的差不多，最多就是没头发和衣服边缘的高光了！','[\"http://localhost:8080/uploads/post/05eb04a0-6194-4b14-8a04-7d196f2e4cd4.png\", \"http://localhost:8080/uploads/post/fde6ba83-7d5d-4e50-9787-b5bf49d1618e.png\", \"http://localhost:8080/uploads/post/96fdda3a-d110-42e1-9cec-75013943537f.png\", \"http://localhost:8080/uploads/post/1653c14c-3cb4-4ee0-9c50-14dffa3cf3c1.png\", \"http://localhost:8080/uploads/post/08966f2c-f2f3-4754-983a-83e29d6da1c9.png\", \"http://localhost:8080/uploads/post/b7b4db77-7f13-49cf-b529-318ef9449d2f.png\", \"http://localhost:8080/uploads/post/f65dfce5-d3bd-4586-be9c-60e01bed19b0.png\"]',NULL,'技巧',1,0,1,NULL,1,0,0,0,1,'2026-03-02 02:18:42.300','2026-03-02 02:18:42.300',0,0,1,'[\"漫展\", \"摄影\", \"场照\", \"小姐姐\", \"人像摄影\", \"cosplay\"]');
/*!40000 ALTER TABLE `post` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `post_like`
--

DROP TABLE IF EXISTS `post_like`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `post_like` (
  `post_id` bigint unsigned NOT NULL,
  `user_id` bigint unsigned NOT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`post_id`,`user_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `post_like`
--

LOCK TABLES `post_like` WRITE;
/*!40000 ALTER TABLE `post_like` DISABLE KEYS */;
INSERT INTO `post_like` VALUES (5,10,'2026-03-01 20:46:53.086'),(5,11,'2026-03-02 01:23:19.023');
/*!40000 ALTER TABLE `post_like` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `post_tag`
--

DROP TABLE IF EXISTS `post_tag`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `post_tag` (
  `post_id` bigint unsigned NOT NULL,
  `tag_id` bigint unsigned NOT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`post_id`,`tag_id`),
  KEY `idx_tag` (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `post_tag`
--

LOCK TABLES `post_tag` WRITE;
/*!40000 ALTER TABLE `post_tag` DISABLE KEYS */;
INSERT INTO `post_tag` VALUES (5,1,'2026-03-01 17:52:59.705'),(5,2,'2026-03-01 17:52:59.709'),(5,3,'2026-03-01 17:52:59.713'),(6,4,'2026-03-01 18:02:59.697'),(6,5,'2026-03-01 18:03:00.040'),(6,6,'2026-03-01 18:03:00.050'),(6,7,'2026-03-01 18:03:00.059'),(7,8,'2026-03-01 18:08:11.185'),(7,9,'2026-03-01 18:08:11.191'),(8,10,'2026-03-01 18:12:04.374'),(8,11,'2026-03-01 18:12:04.380'),(8,12,'2026-03-01 18:12:04.383'),(8,13,'2026-03-01 18:12:04.386'),(8,14,'2026-03-01 18:12:04.389'),(8,15,'2026-03-01 18:12:04.393'),(8,16,'2026-03-01 18:12:04.397'),(8,17,'2026-03-01 18:12:04.399'),(8,18,'2026-03-01 18:12:04.403'),(12,12,'2026-03-01 21:14:02.091'),(12,19,'2026-03-01 21:14:02.101'),(12,20,'2026-03-01 21:14:02.105'),(12,21,'2026-03-01 21:14:02.107'),(16,22,'2026-03-02 00:50:15.332'),(17,23,'2026-03-02 01:03:06.002'),(17,24,'2026-03-02 01:03:06.008'),(19,22,'2026-03-02 02:18:42.303'),(19,25,'2026-03-02 02:18:42.313'),(19,26,'2026-03-02 02:18:42.316'),(19,27,'2026-03-02 02:18:42.318'),(19,28,'2026-03-02 02:18:42.321'),(19,29,'2026-03-02 02:18:42.326');
/*!40000 ALTER TABLE `post_tag` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `punish`
--

DROP TABLE IF EXISTS `punish`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `punish` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint unsigned NOT NULL,
  `type` varchar(32) NOT NULL,
  `reason` varchar(255) DEFAULT NULL,
  `operator_id` bigint unsigned DEFAULT NULL,
  `start_at` datetime(3) NOT NULL,
  `end_at` datetime(3) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_end` (`end_at`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `punish`
--

LOCK TABLES `punish` WRITE;
/*!40000 ALTER TABLE `punish` DISABLE KEYS */;
INSERT INTO `punish` VALUES (1,2,'ban','封禁test',3,'2026-03-01 18:18:53.495','2026-03-01 19:24:57.346','2026-03-01 18:18:53.496'),(2,2,'ban','账号封禁测试',3,'2026-03-01 19:25:46.997','2026-03-01 19:26:45.555','2026-03-01 19:25:46.998'),(3,2,'mute','禁言测试',3,'2026-03-01 19:27:48.111','2026-03-01 19:39:57.781','2026-03-01 19:27:48.111'),(4,1,'ban','test',3,'2026-03-01 22:04:52.933','2026-03-01 22:06:21.335','2026-03-01 22:04:52.935'),(5,1,'ban','test',3,'2026-03-01 22:14:10.551','2026-03-01 22:14:51.364','2026-03-01 22:14:10.553'),(6,1,'ban','1',3,'2026-03-01 22:15:18.745','2026-03-01 22:18:57.005','2026-03-01 22:15:18.746'),(7,1,'ban','12',3,'2026-03-01 22:19:18.157','2026-03-01 22:19:27.496','2026-03-01 22:19:18.158'),(8,1,'mute','1232',3,'2026-03-01 22:19:39.713','2026-03-01 22:20:30.895','2026-03-01 22:19:39.714'),(9,1,'warn','11',3,'2026-03-01 22:20:52.707','2026-03-01 22:31:58.394','2026-03-01 22:20:52.708'),(10,1,'mute','1',3,'2026-03-01 22:28:59.602','2026-03-01 22:32:02.026','2026-03-01 22:28:59.606'),(11,1,'warn','11',3,'2026-03-01 22:37:57.529','2026-03-01 22:52:13.418','2026-03-01 22:37:57.529'),(12,1,'warn','22',3,'2026-03-01 22:48:45.107','2026-03-01 22:51:21.844','2026-03-01 22:48:45.108'),(13,1,'mute','1',3,'2026-03-01 22:49:15.242','2026-03-01 22:51:05.184','2026-03-01 22:49:15.243'),(14,1,'ban','w',3,'2026-03-01 22:49:27.033','2026-03-01 22:49:51.985','2026-03-01 22:49:27.033'),(15,1,'mute','1',3,'2026-03-01 22:57:00.857','2026-03-01 22:57:25.326','2026-03-01 22:57:00.857'),(16,1,'warn','11',3,'2026-03-01 22:57:41.324','2026-03-01 23:06:25.279','2026-03-01 22:57:41.324'),(17,1,'warn','ss',3,'2026-03-01 22:57:54.602','2026-03-01 23:06:28.469','2026-03-01 22:57:54.603'),(18,1,'warn','ddff',3,'2026-03-01 22:58:01.557','2026-03-01 23:06:31.447','2026-03-01 22:58:01.557'),(19,1,'warn','1',3,'2026-03-01 23:07:59.704',NULL,'2026-03-01 23:07:59.704'),(20,1,'warn','sdsd',3,'2026-03-01 23:08:18.827','2026-03-01 23:12:20.842','2026-03-01 23:08:18.827'),(21,1,'warn','22',3,'2026-03-01 23:14:20.674','2026-03-01 23:14:42.592','2026-03-01 23:14:20.675');
/*!40000 ALTER TABLE `punish` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `report`
--

DROP TABLE IF EXISTS `report`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `report` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `reporter_id` bigint NOT NULL COMMENT '举报人ID',
  `target_type` varchar(20) NOT NULL COMMENT '目标类型: POST, COMMENT',
  `target_id` bigint NOT NULL COMMENT '目标ID',
  `reason` varchar(255) NOT NULL COMMENT '举报原因',
  `status` int NOT NULL DEFAULT '0' COMMENT '状态: 0待处理, 1已处理',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_target` (`target_type`,`target_id`),
  KEY `idx_reporter` (`reporter_id`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='举报表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `report`
--

LOCK TABLES `report` WRITE;
/*!40000 ALTER TABLE `report` DISABLE KEYS */;
INSERT INTO `report` VALUES (1,10,'POST',9,'违规内容',1,'2026-03-01 19:50:05.136','2026-03-01 19:50:05.136'),(2,10,'COMMENT',6,'垃圾广告',1,'2026-03-01 19:50:14.343','2026-03-01 19:50:14.343'),(3,10,'COMMENT',7,'垃圾广告',1,'2026-03-01 20:02:21.105','2026-03-01 20:02:21.105'),(4,10,'POST',10,'违规内容',1,'2026-03-01 20:02:24.398','2026-03-01 20:02:24.398'),(5,10,'COMMENT',7,'垃圾广告',1,'2026-03-01 20:11:59.474','2026-03-01 20:17:33.569'),(6,10,'POST',10,'违规内容',1,'2026-03-01 20:18:26.587','2026-03-01 20:18:26.587'),(7,10,'COMMENT',7,'垃圾广告',1,'2026-03-01 20:26:33.431','2026-03-01 20:26:33.431'),(8,10,'POST',10,'违规内容',1,'2026-03-01 20:28:08.927','2026-03-01 20:29:33.206'),(9,10,'POST',10,'违规内容',1,'2026-03-01 20:29:57.861','2026-03-01 20:29:57.861'),(10,10,'POST',10,'违规内容',1,'2026-03-01 20:41:21.822','2026-03-01 20:41:21.822'),(11,10,'POST',10,'恶意攻击',1,'2026-03-01 20:45:52.841','2026-03-01 20:45:52.841'),(12,10,'POST',11,'垃圾广告',1,'2026-03-01 21:08:45.780','2026-03-01 21:08:45.780'),(13,10,'POST',11,'垃圾广告',1,'2026-03-01 21:36:16.909','2026-03-01 21:36:16.909'),(14,2,'POST',18,'垃圾广告',1,'2026-03-02 01:38:55.633','2026-03-02 01:38:55.633');
/*!40000 ALTER TABLE `report` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `role`
--

DROP TABLE IF EXISTS `role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `role` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `code` varchar(64) NOT NULL,
  `name` varchar(64) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `role`
--

LOCK TABLES `role` WRITE;
/*!40000 ALTER TABLE `role` DISABLE KEYS */;
INSERT INTO `role` VALUES (5,'ADMIN','管理员','系统管理员，拥有所有权限','2026-01-17 17:20:20.352','2026-01-17 17:20:20.352'),(7,'USER','普通用户','普通注册用户','2026-01-17 17:20:20.352','2026-01-17 17:20:20.352');
/*!40000 ALTER TABLE `role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `role_permission`
--

DROP TABLE IF EXISTS `role_permission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `role_permission` (
  `role_id` bigint unsigned NOT NULL,
  `permission_id` bigint unsigned NOT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`role_id`,`permission_id`),
  KEY `idx_perm` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `role_permission`
--

LOCK TABLES `role_permission` WRITE;
/*!40000 ALTER TABLE `role_permission` DISABLE KEYS */;
INSERT INTO `role_permission` VALUES (1,1,'2026-01-17 17:20:45.108'),(1,2,'2026-01-17 17:20:45.108'),(1,3,'2026-01-17 17:20:45.108'),(1,4,'2026-01-17 17:20:45.108'),(1,5,'2026-01-17 17:20:45.108'),(1,6,'2026-01-17 17:20:45.108'),(1,7,'2026-01-17 17:20:45.108'),(1,8,'2026-01-17 17:20:45.108'),(2,2,'2026-01-17 17:20:48.402'),(2,3,'2026-01-17 17:20:48.402'),(2,5,'2026-01-17 17:20:48.402'),(2,7,'2026-01-17 17:20:48.402'),(3,2,'2026-01-17 17:20:54.483'),(3,3,'2026-01-17 17:20:54.483'),(3,7,'2026-01-17 17:20:54.483'),(3,8,'2026-01-17 17:20:54.483');
/*!40000 ALTER TABLE `role_permission` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `search_history`
--

DROP TABLE IF EXISTS `search_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `search_history` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint unsigned NOT NULL,
  `keyword` varchar(128) NOT NULL,
  `count` int NOT NULL DEFAULT '1',
  `last_search_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_user_last` (`user_id`,`last_search_at`),
  KEY `idx_keyword` (`keyword`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `search_history`
--

LOCK TABLES `search_history` WRITE;
/*!40000 ALTER TABLE `search_history` DISABLE KEYS */;
INSERT INTO `search_history` VALUES (1,2,'cos',1,'2026-03-01 18:13:03.333','2026-03-01 18:13:03.334'),(2,1,'广州',1,'2026-03-01 22:13:53.136','2026-03-01 22:13:53.142'),(3,3,'haha',10,'2026-03-01 22:29:38.716','2026-03-01 22:29:33.730');
/*!40000 ALTER TABLE `search_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sensitive_word`
--

DROP TABLE IF EXISTS `sensitive_word`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sensitive_word` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `word` varchar(64) NOT NULL COMMENT '敏感词',
  `hit_count` bigint NOT NULL DEFAULT '0' COMMENT '命中次数',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_word` (`word`),
  KEY `idx_hit` (`hit_count`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='敏感词库';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sensitive_word`
--

LOCK TABLES `sensitive_word` WRITE;
/*!40000 ALTER TABLE `sensitive_word` DISABLE KEYS */;
INSERT INTO `sensitive_word` VALUES (1,'法轮功',1,'2026-03-01 17:45:05.186'),(2,'s m',1,'2026-03-01 18:01:08.513'),(3,'习近平',1,'2026-03-01 18:14:42.376');
/*!40000 ALTER TABLE `sensitive_word` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tag`
--

DROP TABLE IF EXISTS `tag`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tag` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `type` varchar(32) NOT NULL,
  `hot_score` bigint NOT NULL DEFAULT '0',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tag_name` (`name`),
  KEY `idx_type_hot` (`type`,`hot_score`)
) ENGINE=InnoDB AUTO_INCREMENT=30 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tag`
--

LOCK TABLES `tag` WRITE;
/*!40000 ALTER TABLE `tag` DISABLE KEYS */;
INSERT INTO `tag` VALUES (1,'广州萤火虫漫展','general',4,'2026-03-01 15:30:36.513','2026-03-01 15:30:36.513'),(2,'广州漫展','general',4,'2026-03-01 15:30:36.524','2026-03-01 15:30:36.524'),(3,'广州萤火虫','general',4,'2026-03-01 15:30:36.530','2026-03-01 15:30:36.530'),(4,'化妆品','general',1,'2026-03-01 18:02:59.694','2026-03-01 18:02:59.694'),(5,'美妆','general',1,'2026-03-01 18:03:00.039','2026-03-01 18:03:00.039'),(6,'好物分享','general',1,'2026-03-01 18:03:00.049','2026-03-01 18:03:00.049'),(7,'cos妆用品','general',1,'2026-03-01 18:03:00.058','2026-03-01 18:03:00.058'),(8,'coplay','general',1,'2026-03-01 18:08:11.184','2026-03-01 18:08:11.184'),(9,'喜多川海梦','general',1,'2026-03-01 18:08:11.190','2026-03-01 18:08:11.190'),(10,'动漫','general',1,'2026-03-01 18:12:04.374','2026-03-01 18:12:04.374'),(11,'教程','general',1,'2026-03-01 18:12:04.379','2026-03-01 18:12:04.379'),(12,'二次元','general',3,'2026-03-01 18:12:04.382','2026-03-01 18:12:04.382'),(13,'科普','general',1,'2026-03-01 18:12:04.386','2026-03-01 18:12:04.386'),(14,'周边','general',1,'2026-03-01 18:12:04.389','2026-03-01 18:12:04.389'),(15,'干货','general',1,'2026-03-01 18:12:04.393','2026-03-01 18:12:04.393'),(16,'谷子','general',1,'2026-03-01 18:12:04.396','2026-03-01 18:12:04.396'),(17,'徽章','general',1,'2026-03-01 18:12:04.399','2026-03-01 18:12:04.399'),(18,'拼团','general',1,'2026-03-01 18:12:04.402','2026-03-01 18:12:04.402'),(19,'高质量','general',1,'2026-03-01 21:14:02.100','2026-03-01 21:14:02.100'),(20,'分享','general',1,'2026-03-01 21:14:02.104','2026-03-01 21:14:02.104'),(21,'动漫图片','general',1,'2026-03-01 21:14:02.107','2026-03-01 21:14:02.107'),(22,'漫展','general',2,'2026-03-02 00:50:15.329','2026-03-02 00:50:15.329'),(23,'苍穹妹','general',1,'2026-03-02 01:03:06.000','2026-03-02 01:03:06.000'),(24,'cos妆面','general',1,'2026-03-02 01:03:06.007','2026-03-02 01:03:06.007'),(25,'摄影','general',1,'2026-03-02 02:18:42.312','2026-03-02 02:18:42.312'),(26,'场照','general',1,'2026-03-02 02:18:42.315','2026-03-02 02:18:42.315'),(27,'小姐姐','general',1,'2026-03-02 02:18:42.318','2026-03-02 02:18:42.318'),(28,'人像摄影','general',1,'2026-03-02 02:18:42.321','2026-03-02 02:18:42.321'),(29,'cosplay','general',1,'2026-03-02 02:18:42.325','2026-03-02 02:18:42.325');
/*!40000 ALTER TABLE `tag` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `topic`
--

DROP TABLE IF EXISTS `topic`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `topic` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `section` varchar(64) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `is_pinned` tinyint NOT NULL DEFAULT '0',
  `is_featured` tinyint NOT NULL DEFAULT '0',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_topic_name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `topic`
--

LOCK TABLES `topic` WRITE;
/*!40000 ALTER TABLE `topic` DISABLE KEYS */;
/*!40000 ALTER TABLE `topic` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `topic_post`
--

DROP TABLE IF EXISTS `topic_post`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `topic_post` (
  `topic_id` bigint unsigned NOT NULL,
  `post_id` bigint unsigned NOT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`topic_id`,`post_id`),
  KEY `idx_post` (`post_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `topic_post`
--

LOCK TABLES `topic_post` WRITE;
/*!40000 ALTER TABLE `topic_post` DISABLE KEYS */;
INSERT INTO `topic_post` VALUES (1,24,'2026-01-23 16:58:07.624');
/*!40000 ALTER TABLE `topic_post` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `username` varchar(64) NOT NULL,
  `email` varchar(128) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `nickname` varchar(64) DEFAULT NULL,
  `avatar` varchar(255) DEFAULT NULL,
  `intro` varchar(255) DEFAULT NULL,
  `gender` tinyint DEFAULT '0',
  `birthday` date DEFAULT NULL,
  `tags` json DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT '0',
  `last_login_ip` varchar(64) DEFAULT NULL,
  `last_login_at` datetime(3) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  `deleted` tinyint NOT NULL DEFAULT '0',
  `homepage_config` text COMMENT '?????????',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_email` (`email`),
  KEY `idx_status` (`status`),
  KEY `idx_last_login` (`last_login_at`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,'adfd','123@qq.com','$2a$10$x3IN3fLWNgF/d3XG6.eDuekERx7cmraIjXke8YbKb9xFy7SX2/cf.','haha','http://localhost:8080/uploads/avatar/79cdc05f-a6f4-499a-8f69-9641ad084334.png','dsfdfsfdsfdf',0,'2019-01-14','[]',0,'0:0:0:0:0:0:0:1','2026-03-01 22:49:55.266','2026-01-16 18:26:57.088','2026-01-16 18:26:57.088',0,'{\"themeColor\":\"#409EFF\",\"layout\":\"default\",\"showStats\":true,\"showTags\":true,\"showRecentPosts\":true,\"showFavorites\":true,\"showEmail\":false}'),(2,'zeng','111@qq.com','$2a$10$aGnYfTaarnzMTuw5z9KpPe9V4n/RjCS/0a1TzLXM6QtyFHmmGzKyq','泡泡茶壶','http://localhost:8080/uploads/avatar/af3d4a37-753f-4b4c-9357-e84dea64f3ec.png','我是二次元分享者',1,'2026-01-26','[\"咒术回战\", \"甜美\", \"酷炫\"]',0,'0:0:0:0:0:0:0:1','2026-03-02 01:38:41.651','2026-01-17 16:17:22.420','2026-01-17 16:17:22.420',0,'{\"themeColor\":\"#cb118a\",\"layout\":\"default\",\"showStats\":true,\"showTags\":true,\"showRecentPosts\":true,\"showFavorites\":true,\"showEmail\":true}'),(3,'admin','admin@cosforum.com','$2a$10$5ZEjrOkeubbabuJuURbZ4.Y6rS2AipV5KS5jWGb0Ds6rl2s1u6xYO','管理员','http://localhost:8080/uploads/avatar/b99971b7-473b-4ed7-8c92-53018baed499.png','我是管理员\n',1,'1990-01-01','[\"管理员\", \"二次元\", \"原神\"]',0,'0:0:0:0:0:0:0:1','2026-03-02 01:54:53.445','2026-01-17 17:21:06.238','2026-01-17 17:40:04.885',0,'{\"themeColor\":\"#e49bd2\",\"layout\":\"default\",\"showStats\":true,\"showTags\":true,\"showRecentPosts\":true,\"showFavorites\":true,\"showEmail\":true}'),(4,'moderator','moderator@cosforum.com','$2a$10$5ZEjrOkeubbabuJuURbZ4.Y6rS2AipV5KS5jWGb0Ds6rl2s1u6xYO','版主小助手','http://localhost:8080/uploads/416afdf8-068a-4a08-b0f9-4713e2d35b40.jpg','内容审核版主',2,'1992-05-15','[\"版主\", \"审核\"]',0,NULL,NULL,'2026-01-17 17:21:06.238','2026-01-23 18:47:03.244',0,NULL),(5,'user1','user1@cosforum.com','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy','Cosplay爱好者1','https://via.placeholder.com/100','热爱Cosplay的二次元爱好者',1,'1995-03-20','[\"Cosplay\", \"二次元\", \"摄影\"]',0,NULL,NULL,'2026-01-17 17:21:06.238','2026-01-17 17:21:06.238',0,NULL),(6,'user2','user2@cosforum.com','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy','Cosplay爱好者2','https://via.placeholder.com/100','专业Cosplay摄影师',2,'1993-07-10','[\"Cosplay\", \"摄影\", \"后期\"]',0,NULL,NULL,'2026-01-17 17:21:06.238','2026-01-17 17:21:06.238',0,NULL),(7,'user3','user3@cosforum.com','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy','Cosplay爱好者3','https://via.placeholder.com/100','喜欢角色扮演',1,'1998-11-25','[\"Cosplay\", \"角色扮演\"]',0,NULL,NULL,'2026-01-17 17:21:06.238','2026-01-17 17:21:06.238',0,NULL),(8,'user4','user4@cosforum.com','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy','Cosplay爱好者4','https://via.placeholder.com/100','二次元文化传播者',2,'1996-09-05','[\"二次元\", \"Cosplay\", \"动漫\"]',0,NULL,NULL,'2026-01-17 17:21:06.238','2026-01-17 17:21:06.238',0,NULL),(9,'user5','user5@cosforum.com','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy','Cosplay爱好者5','https://via.placeholder.com/100','妆造师',1,'1994-12-30','[\"妆造\", \"Cosplay\", \"美妆\"]',0,NULL,NULL,'2026-01-17 17:21:06.238','2026-01-17 17:21:06.238',0,NULL),(10,'abcd','1234@qq.com','$2a$10$BERJy68XwzclKpKJB0bGG.jG7ByLO5UkOH8x9UGFxtY3wq.4Ena8.','曾博儒','http://localhost:8080/uploads/avatar/6339b56f-bf36-4708-91ef-8b18e1d0ea7c.png','',0,NULL,'[]',0,'0:0:0:0:0:0:0:1','2026-03-02 00:38:10.317','2026-01-28 13:12:18.727','2026-01-28 13:12:18.727',0,'{\"themeColor\":\"#409EFF\",\"layout\":\"default\",\"showStats\":true,\"showTags\":true,\"showRecentPosts\":true,\"showFavorites\":true,\"showEmail\":false}'),(11,'jack','123456@qq.com','$2a$10$CQkdpIgB1s2CEpeZxe1kGueqYFPRKeduFUK0Ap2s0O6nfFnxNoljm','jack','http://localhost:8080/uploads/avatar/b25b1041-fe9b-419c-9ba3-d551d14517b7.png','',0,NULL,'[]',0,'0:0:0:0:0:0:0:1','2026-03-02 00:53:07.120','2026-02-04 16:25:11.535','2026-02-04 16:25:11.535',0,'{\"themeColor\":\"#409EFF\",\"layout\":\"default\",\"showStats\":true,\"showTags\":true,\"showRecentPosts\":true,\"showFavorites\":true,\"showEmail\":true}'),(12,'abcde','123455@qq.com','$2a$10$gFG7nZfaBb6mJ16oApYjKOAO2Ojv0IzvfAHiUW0Y2Ev5miK3eDZ.e','哈哈哈',NULL,NULL,0,NULL,NULL,0,NULL,NULL,'2026-02-06 21:28:49.192','2026-02-06 21:28:49.192',0,NULL),(13,'test1','1234567@qq.com','$2a$10$LwbLtinpXGYBRlJMgoGjQu1PFAVAFQ3Iu/IOriSzHyhW.FUvxev4m','哈哈哈','http://localhost:8080/uploads/b167558e-0f86-440b-9002-04d466d24553.jpg','塞萨登塞<!--HOMEPAGE_CONFIG:{\"themeColor\":\"#409EFF\",\"layout\":\"compact\",\"showStats\":false,\"showTags\":true,\"showRecentPosts\":true,\"showFavorites\":true}-->',1,'2026-02-04','[\"五条悟\", \"等腮红\"]',0,'0:0:0:0:0:0:0:1','2026-02-06 21:30:25.331','2026-02-06 21:30:14.649','2026-02-06 21:30:14.649',0,NULL),(14,'1746432509','12345@qq.com','$2a$10$v8pOEKzpn5YN3Qt/3U0zh.x2cGtiaYpVMqoDICXWxz5DU0GCzDXCS','欧尼酱','http://localhost:8080/uploads/avatar/ed1fc1aa-bcb1-44e6-bac2-01aaa688b538.png','',0,NULL,'[]',0,'0:0:0:0:0:0:0:1','2026-03-02 02:11:25.477','2026-02-23 17:27:44.295','2026-02-23 17:27:44.295',0,'{\"themeColor\":\"#409EFF\",\"layout\":\"default\",\"showStats\":true,\"showTags\":true,\"showRecentPosts\":true,\"showFavorites\":true,\"showEmail\":false}'),(15,'labubu','labubu@qq.com','$2a$10$McUbXekqDGXxLrEKus/9KOyvYEG7G4SSZ5Iqkrx3Nt5nIYWFUebby','拉布布',NULL,NULL,0,NULL,NULL,0,'0:0:0:0:0:0:0:1','2026-03-01 23:34:40.440','2026-03-01 23:34:27.265','2026-03-01 23:34:27.265',0,NULL);
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_follow`
--

DROP TABLE IF EXISTS `user_follow`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_follow` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `follower_id` bigint NOT NULL COMMENT '关注者ID',
  `followed_id` bigint NOT NULL COMMENT '被关注者ID',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_follower_followed` (`follower_id`,`followed_id`),
  KEY `idx_follower_id` (`follower_id`),
  KEY `idx_followed_id` (`followed_id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户关注表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_follow`
--

LOCK TABLES `user_follow` WRITE;
/*!40000 ALTER TABLE `user_follow` DISABLE KEYS */;
INSERT INTO `user_follow` VALUES (5,2,3,'2026-02-12 18:53:19'),(6,3,2,'2026-02-17 12:05:12'),(7,10,2,'2026-03-01 19:50:23'),(8,3,10,'2026-03-01 21:37:22'),(9,1,2,'2026-03-01 21:43:28'),(10,1,10,'2026-03-01 23:26:14'),(12,11,2,'2026-03-02 01:15:26');
/*!40000 ALTER TABLE `user_follow` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_role`
--

DROP TABLE IF EXISTS `user_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_role` (
  `user_id` bigint unsigned NOT NULL,
  `role_id` bigint unsigned NOT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`user_id`,`role_id`),
  KEY `idx_role` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_role`
--

LOCK TABLES `user_role` WRITE;
/*!40000 ALTER TABLE `user_role` DISABLE KEYS */;
INSERT INTO `user_role` VALUES (1,1,'2026-01-17 17:21:11.315'),(2,2,'2026-01-17 17:21:11.315'),(3,3,'2026-01-17 17:21:11.315'),(3,5,'2026-01-17 17:43:42.430'),(4,3,'2026-01-17 17:21:11.315'),(5,3,'2026-01-17 17:21:11.315'),(6,3,'2026-01-17 17:21:11.315'),(7,3,'2026-01-17 17:21:11.315');
/*!40000 ALTER TABLE `user_role` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-03-02  2:21:20
