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
  `target_type` varchar(32) NOT NULL COMMENT '申诉目标类型：punish/post/comment',
  `target_id` bigint unsigned NOT NULL COMMENT '申诉目标ID',
  `type` varchar(32) NOT NULL COMMENT '申诉类型：punish/content/account',
  `reason` varchar(255) DEFAULT NULL COMMENT '申诉原因',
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
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户申诉表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `appeal`
--

LOCK TABLES `appeal` WRITE;
/*!40000 ALTER TABLE `appeal` DISABLE KEYS */;
INSERT INTO `appeal` VALUES (1,2,NULL,'post',1,'content','dd','dd',2,'2',3,'2026-01-27 13:27:22.849','2026-01-27 13:27:00.220','2026-01-27 13:27:00.220'),(2,2,NULL,'account',2,'account','312','23213',1,'申诉通过',3,'2026-01-27 17:08:42.264','2026-01-27 17:08:16.243','2026-01-27 17:08:16.243'),(3,2,NULL,'account',2,'account','1123','12321',1,'申诉通过',3,'2026-01-27 17:13:36.222','2026-01-27 17:13:17.782','2026-01-27 17:13:17.782'),(4,2,6,'punish',6,'punish','121','122',1,'申诉通过',3,'2026-01-27 17:29:50.377','2026-01-27 17:29:38.510','2026-01-27 17:29:38.510'),(5,2,NULL,'post',7,'content','恢复给我','尼玛',2,'你骂人',3,'2026-01-28 17:14:48.817','2026-01-28 17:14:20.139','2026-01-28 17:14:20.139'),(6,2,NULL,'post',7,'content','邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山','邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas邓琳赛和赛况华山端口aksldfjas',1,'申诉通过',3,'2026-01-28 17:15:29.258','2026-01-28 17:15:22.640','2026-01-28 17:15:22.640'),(7,2,NULL,'post',8,'content','111','1111',1,'申诉通过',3,'2026-01-28 17:18:23.843','2026-01-28 17:18:17.813','2026-01-28 17:18:17.813'),(8,2,NULL,'post',7,'content','11','11',1,'申诉通过',3,'2026-01-28 17:26:49.519','2026-01-28 17:26:34.921','2026-01-28 17:26:34.921'),(9,2,NULL,'post',7,'content','1','1',2,'1',3,'2026-01-28 17:29:05.124','2026-01-28 17:28:56.566','2026-01-28 17:28:56.566');
/*!40000 ALTER TABLE `appeal` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `audit_log`
--

DROP TABLE IF EXISTS `audit_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `audit_log` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `target_type` varchar(32) NOT NULL,
  `target_id` bigint unsigned NOT NULL,
  `action` varchar(32) NOT NULL,
  `result` varchar(32) NOT NULL,
  `reason` varchar(255) DEFAULT NULL,
  `admin_id` bigint unsigned DEFAULT NULL,
  `snapshot` json DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_target` (`target_type`,`target_id`),
  KEY `idx_admin` (`admin_id`,`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `audit_log`
--

LOCK TABLES `audit_log` WRITE;
/*!40000 ALTER TABLE `audit_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `audit_log` ENABLE KEYS */;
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
) ENGINE=InnoDB AUTO_INCREMENT=37 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `comment`
--

LOCK TABLES `comment` WRITE;
/*!40000 ALTER TABLE `comment` DISABLE KEYS */;
INSERT INTO `comment` VALUES (3,13,2,0,3,'ddsf',1,NULL,0,1,'2026-01-27 12:57:16.567','2026-01-27 12:57:16.574'),(4,12,2,0,4,'fsdfds',1,NULL,0,0,'2026-01-27 12:58:44.170','2026-01-27 12:58:44.171'),(5,14,1,0,5,'sdffsdadfsa',1,NULL,0,0,'2026-01-27 13:38:21.631','2026-01-27 13:38:21.633'),(6,13,2,0,6,'12312312',2,NULL,0,2,'2026-01-27 15:31:14.352','2026-01-27 15:31:14.354'),(7,17,4,0,7,'2132132',1,NULL,2,0,'2026-01-27 15:35:12.683','2026-01-27 15:35:12.687'),(8,17,2,7,7,'fsdfasdf',0,NULL,0,0,'2026-01-27 15:35:34.990','2026-01-27 15:35:34.990'),(9,17,2,0,9,'213321',2,NULL,0,1,'2026-01-27 16:16:20.330','2026-01-27 16:16:20.333'),(10,17,2,0,10,'12321',3,NULL,0,1,'2026-01-27 17:30:16.455','2026-01-27 17:30:16.457'),(11,17,2,10,10,'sdfdsfds',0,NULL,0,2,'2026-01-27 17:30:20.256','2026-01-27 17:30:20.256'),(12,17,2,11,10,'32432',0,NULL,2,0,'2026-01-27 17:36:42.391','2026-01-27 17:36:42.391'),(13,17,2,12,10,'dfasdf',0,NULL,2,0,'2026-01-27 17:36:45.471','2026-01-27 17:36:45.471'),(14,17,2,7,7,'wewe',0,NULL,0,0,'2026-01-27 17:45:28.812','2026-01-27 17:45:28.812'),(15,17,2,13,10,'dsaas d',0,NULL,2,0,'2026-01-27 17:46:15.503','2026-01-27 17:46:15.503'),(16,17,2,14,7,'dfdsf',0,NULL,2,0,'2026-01-27 17:49:08.027','2026-01-27 17:49:08.027'),(17,17,2,15,10,'sfadasd',0,NULL,2,0,'2026-01-27 17:49:13.011','2026-01-27 17:49:13.011'),(18,17,2,7,7,'dfdfs',0,NULL,0,0,'2026-01-27 17:49:27.764','2026-01-27 17:49:27.764'),(19,17,2,18,7,'dfsds',0,NULL,0,0,'2026-01-27 17:49:30.531','2026-01-27 17:49:30.531'),(20,17,2,11,10,'dsfsdf',0,NULL,0,1,'2026-01-27 17:52:25.504','2026-01-27 17:52:25.504'),(21,17,2,20,10,'sad',0,NULL,0,1,'2026-01-27 17:52:38.366','2026-01-27 17:52:38.366'),(22,17,2,19,7,'dsfds',0,NULL,0,0,'2026-01-27 17:57:55.553','2026-01-27 17:57:55.553'),(23,17,2,18,7,'sfdafs d',0,NULL,0,0,'2026-01-27 17:57:59.248','2026-01-27 17:57:59.248'),(24,17,2,21,10,'sdfsdf',0,NULL,0,1,'2026-01-27 17:58:07.708','2026-01-27 17:58:07.708'),(25,17,2,0,25,'dsfsadf',4,NULL,0,1,'2026-01-27 17:58:22.267','2026-01-27 17:58:22.267'),(26,17,1,0,26,'dsfsdf',5,NULL,0,0,'2026-01-27 17:58:58.723','2026-01-27 17:58:58.725'),(27,17,1,26,26,'dsfsadf',0,NULL,0,0,'2026-01-27 17:59:03.534','2026-01-27 17:59:03.534'),(28,17,1,27,26,'dsfsdf',0,NULL,0,0,'2026-01-27 17:59:07.403','2026-01-27 17:59:07.403'),(29,17,1,28,26,'dsfasdfdsa',0,NULL,0,0,'2026-01-27 17:59:11.382','2026-01-27 17:59:11.382'),(30,17,1,25,25,'dsfsdf',0,NULL,0,1,'2026-01-27 17:59:16.456','2026-01-27 17:59:16.456'),(31,17,1,30,25,'dsfasdf',0,NULL,0,0,'2026-01-27 17:59:19.047','2026-01-27 17:59:19.047'),(32,17,1,31,25,'dfsadf',0,NULL,0,0,'2026-01-27 17:59:25.779','2026-01-27 17:59:25.779'),(33,17,1,24,10,'sdf',0,NULL,0,1,'2026-01-27 18:18:09.851','2026-01-27 18:18:09.851'),(34,17,1,20,10,'dfdsaf',0,NULL,0,1,'2026-01-27 18:18:18.186','2026-01-27 18:18:18.186'),(35,13,2,3,3,'fgdfg',0,NULL,0,1,'2026-01-28 12:23:46.848','2026-01-28 12:23:46.848'),(36,13,2,35,3,'dfgdfsg',0,NULL,0,1,'2026-01-28 12:23:50.132','2026-01-28 12:23:50.132');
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
INSERT INTO `comment_like` VALUES (6,2,'2026-01-28 12:23:44'),(6,3,'2026-01-28 16:15:54'),(9,1,'2026-01-27 18:18:03'),(10,2,'2026-01-27 18:12:16'),(11,1,'2026-01-27 18:18:04'),(11,2,'2026-01-27 18:12:18'),(20,1,'2026-01-27 18:18:05'),(21,1,'2026-01-27 18:18:06'),(24,1,'2026-01-27 18:18:06'),(25,2,'2026-01-27 18:12:24'),(30,2,'2026-01-27 18:12:23'),(33,1,'2026-01-27 18:18:20'),(34,1,'2026-01-27 18:18:20'),(35,2,'2026-01-28 12:23:52'),(36,2,'2026-01-28 12:24:06');
/*!40000 ALTER TABLE `comment_like` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `config`
--

DROP TABLE IF EXISTS `config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `config` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `cfg_key` varchar(128) NOT NULL,
  `cfg_value` text,
  `description` varchar(255) DEFAULT NULL,
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_cfg_key` (`cfg_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `config`
--

LOCK TABLES `config` WRITE;
/*!40000 ALTER TABLE `config` DISABLE KEYS */;
/*!40000 ALTER TABLE `config` ENABLE KEYS */;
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
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `favorite_folder`
--

LOCK TABLES `favorite_folder` WRITE;
/*!40000 ALTER TABLE `favorite_folder` DISABLE KEYS */;
INSERT INTO `favorite_folder` VALUES (1,2,'默认收藏夹','系统默认收藏夹',1,'2026-01-23 15:49:07.219','2026-01-23 15:49:07.219'),(3,1,'默认收藏夹','系统默认收藏夹',1,'2026-01-23 18:27:55.590','2026-01-23 18:27:55.590'),(4,4,'默认收藏夹','系统默认收藏夹',1,'2026-01-27 12:38:09.528','2026-01-27 12:38:09.528'),(5,2,'12323231','213123321',0,'2026-01-28 13:05:13.832','2026-01-28 13:05:13.832'),(6,2,'1','d',0,'2026-01-28 13:05:25.713','2026-01-28 13:05:25.713'),(7,10,'默认收藏夹','系统默认收藏夹',1,'2026-01-28 13:12:18.737','2026-01-28 13:12:18.737');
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
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `favorite_item`
--

LOCK TABLES `favorite_item` WRITE;
/*!40000 ALTER TABLE `favorite_item` DISABLE KEYS */;
INSERT INTO `favorite_item` VALUES (2,1,2,12,'2026-01-25 11:15:06.849'),(3,4,4,13,'2026-01-27 12:38:10.560');
/*!40000 ALTER TABLE `favorite_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `media`
--

DROP TABLE IF EXISTS `media`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `media` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `url` varchar(255) NOT NULL,
  `type` varchar(32) NOT NULL,
  `size` bigint DEFAULT NULL,
  `width` int DEFAULT NULL,
  `height` int DEFAULT NULL,
  `user_id` bigint unsigned DEFAULT NULL,
  `post_id` bigint unsigned DEFAULT NULL,
  `hash` varchar(128) DEFAULT NULL,
  `storage` varchar(32) NOT NULL DEFAULT 'local',
  `status` tinyint NOT NULL DEFAULT '0',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY `idx_post` (`post_id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_hash` (`hash`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `media`
--

LOCK TABLES `media` WRITE;
/*!40000 ALTER TABLE `media` DISABLE KEYS */;
/*!40000 ALTER TABLE `media` ENABLE KEYS */;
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
) ENGINE=InnoDB AUTO_INCREMENT=37 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notify`
--

LOCK TABLES `notify` WRITE;
/*!40000 ALTER TABLE `notify` DISABLE KEYS */;
INSERT INTO `notify` VALUES (1,2,'post_audit_reject',16,'您的作品《123456》审核未通过，原因：123123',1,'2026-01-27 13:38:59.249'),(2,2,'post_audit_reject',17,'您的作品《0976》审核未通过，原因：butso',1,'2026-01-27 15:28:37.263'),(3,2,'post_audit_pass',17,'您的作品《0976》已通过审核',1,'2026-01-27 15:30:00.183'),(4,2,'comment',17,'版主小助手 评论了您的作品《0976》',1,'2026-01-27 15:35:12.696'),(5,4,'reply',8,'泡泡茶壶 回复了您的评论',1,'2026-01-27 15:35:34.992'),(6,2,'post_restore',6,'您的作品《test3》已恢复上架',1,'2026-01-27 16:06:14.300'),(7,2,'post_take_down',7,'您的作品《tes4》已被下架，原因：221312',1,'2026-01-27 16:06:18.306'),(8,2,'post_delete',4,'您的作品《test1》因违规内容已被删除',0,'2026-01-27 16:13:52.233'),(9,2,'user_unmute',NULL,'您的禁言已被解除，可以正常发言了',0,'2026-01-27 16:51:38.093'),(10,2,'user_warn',NULL,'您收到了管理员警告，原因：3432432',0,'2026-01-27 16:51:43.567'),(11,2,'user_mute',NULL,'您已被管理员禁言，原因：23123，禁言至 2026-01-28 16:51',0,'2026-01-27 16:51:52.957'),(12,2,'user_unban',NULL,'您的账号已解封，可以正常使用',0,'2026-01-27 17:07:06.518'),(13,2,'user_ban',7,'您的账号已被封禁，原因：12332。如有异议，可提交申诉',0,'2026-01-27 17:07:14.014'),(14,2,'user_unban',NULL,'您的账号已解封，可以正常使用',0,'2026-01-27 17:07:39.457'),(15,2,'user_ban',8,'您的账号已被封禁，原因：343。如有异议，可提交申诉',0,'2026-01-27 17:12:52.637'),(16,2,'appeal_approve',3,'您的账号申诉已通过，账号已解封，可以正常使用',0,'2026-01-27 17:13:36.235'),(17,4,'reply',14,'泡泡茶壶 回复了您的评论',0,'2026-01-27 17:45:28.818'),(18,4,'reply',18,'泡泡茶壶 回复了您的评论',0,'2026-01-27 17:49:27.767'),(19,2,'comment',17,'haha 评论了您的作品《0976》',0,'2026-01-27 17:58:58.733'),(20,2,'reply',30,'haha 回复了您的评论',0,'2026-01-27 17:59:16.458'),(21,2,'reply',33,'haha 回复了您的评论',0,'2026-01-27 18:18:09.855'),(22,2,'reply',34,'haha 回复了您的评论',0,'2026-01-27 18:18:18.188'),(23,2,'post_audit_pass',22,'您的作品《123312321》已通过审核',0,'2026-01-28 13:22:00.072'),(24,2,'post_audit_pass',21,'您的作品《123312321》已通过审核',0,'2026-01-28 13:22:00.087'),(25,2,'post_audit_pass',18,'您的作品《12323123231231》已通过审核',0,'2026-01-28 13:22:00.091'),(26,2,'user_warn',NULL,'您收到了管理员警告，原因：2',0,'2026-01-28 16:11:57.231'),(27,2,'user_warn',NULL,'您收到了管理员警告，原因：1',0,'2026-01-28 16:12:00.505'),(28,2,'user_warn',NULL,'您收到了管理员警告，原因：21321',0,'2026-01-28 16:12:04.235'),(29,2,'user_warn',NULL,'您收到了管理员警告，原因：123213',0,'2026-01-28 16:12:07.646'),(30,2,'appeal_reject',5,'您的申诉已被驳回，原因：你骂人',0,'2026-01-28 17:14:48.821'),(31,2,'post_take_down',8,'您的作品《test5》已被下架，原因：11111',0,'2026-01-28 17:17:40.122'),(32,2,'post_restore',7,'您的作品《tes4》已恢复上架',0,'2026-01-28 17:26:49.527'),(33,2,'appeal_approve',8,'您的作品下架申诉已通过，作品已恢复上架',0,'2026-01-28 17:26:49.533'),(34,10,'user_ban',13,'您的账号已被封禁，原因：1。如有异议，可提交申诉',0,'2026-01-28 17:28:08.361'),(35,10,'user_unban',NULL,'您的账号已解封，可以正常使用',0,'2026-01-28 17:28:11.020'),(36,2,'appeal_reject',9,'您的申诉已被驳回，原因：1',0,'2026-01-28 17:29:05.125');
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
) ENGINE=InnoDB AUTO_INCREMENT=59 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `op_log`
--

LOCK TABLES `op_log` WRITE;
/*!40000 ALTER TABLE `op_log` DISABLE KEYS */;
INSERT INTO `op_log` VALUES (1,3,'user:mute','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"endAt\": \"2026-02-01T12:57:00.5509036\", \"reason\": \"11111\", \"userId\": 2}','2026-01-27 12:57:00.567'),(2,NULL,'user:ban','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"123123\", \"userId\": 2}','2026-01-27 12:57:55.222'),(3,3,'admin:ban_user','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"123123\", \"targetUserId\": 2}','2026-01-27 12:57:55.226'),(4,NULL,'user:unban','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"userId\": 2}','2026-01-27 12:58:29.869'),(5,3,'admin:unban_user','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"targetUserId\": 2}','2026-01-27 12:58:29.874'),(6,NULL,'user:unmute','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"userId\": 2}','2026-01-27 12:59:51.544'),(7,3,'user:warn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"4332\", \"userId\": 2}','2026-01-27 12:59:56.736'),(8,NULL,'user:unmute','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"userId\": 2}','2026-01-27 13:18:17.125'),(9,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 2, \"appealId\": 1, \"handleReason\": \"2\"}','2026-01-27 13:27:22.857'),(10,NULL,'post:audit','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 15, \"auditReason\": \"323\", \"auditStatus\": 2}','2026-01-27 13:29:56.258'),(11,3,'admin:audit_post','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 15, \"auditStatus\": 2}','2026-01-27 13:29:56.261'),(12,NULL,'post:audit','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 16, \"auditReason\": \"123123\", \"auditStatus\": 2}','2026-01-27 13:38:59.259'),(13,3,'admin:audit_post','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 16, \"auditStatus\": 2}','2026-01-27 13:38:59.262'),(14,NULL,'post:audit','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 17, \"auditReason\": \"butso\", \"auditStatus\": 2}','2026-01-27 15:28:37.270'),(15,3,'admin:audit_post','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 17, \"auditStatus\": 2}','2026-01-27 15:28:37.282'),(16,NULL,'post:audit','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 17, \"auditReason\": null, \"auditStatus\": 1}','2026-01-27 15:30:00.185'),(17,3,'admin:audit_post','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 17, \"auditStatus\": 1}','2026-01-27 15:30:00.192'),(18,NULL,'admin:take_down_post','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 4, \"reason\": \"123123\"}','2026-01-27 15:39:16.857'),(19,NULL,'post:delete_violation','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 5, \"reason\": \"违规内容，已下架\"}','2026-01-27 15:48:13.352'),(20,3,'admin:delete_violation_post','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 5}','2026-01-27 15:48:13.358'),(21,NULL,'admin:take_down_post','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 6, \"reason\": \"1312312312\"}','2026-01-27 16:01:01.959'),(22,NULL,'admin:restore_post','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 6}','2026-01-27 16:06:14.304'),(23,NULL,'admin:take_down_post','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 7, \"reason\": \"221312\"}','2026-01-27 16:06:18.308'),(24,NULL,'admin:delete_violation_post','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 4, \"reason\": \"违规内容，已物理删除\"}','2026-01-27 16:13:52.234'),(25,3,'user:warn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"132321321\", \"userId\": 2}','2026-01-27 16:15:14.253'),(26,3,'user:mute','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"endAt\": \"2026-01-28T16:16:04.7108968\", \"reason\": \"3323\", \"userId\": 2}','2026-01-27 16:16:04.712'),(27,NULL,'user:unmute','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"userId\": 2}','2026-01-27 16:51:38.097'),(28,3,'user:warn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"3432432\", \"userId\": 2}','2026-01-27 16:51:43.568'),(29,3,'user:mute','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"endAt\": \"2026-01-28T16:51:52.9549205\", \"reason\": \"23123\", \"userId\": 2}','2026-01-27 16:51:52.958'),(30,NULL,'user:ban','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"23321\", \"userId\": 2}','2026-01-27 17:02:32.051'),(31,3,'admin:ban_user','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"23321\", \"targetUserId\": 2}','2026-01-27 17:02:32.062'),(32,NULL,'user:unban','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"userId\": 2}','2026-01-27 17:07:06.523'),(33,3,'admin:unban_user','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"targetUserId\": 2}','2026-01-27 17:07:06.527'),(34,3,'user:ban','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"12332\", \"userId\": 2}','2026-01-27 17:07:14.015'),(35,NULL,'user:unban','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"userId\": 2}','2026-01-27 17:07:39.458'),(36,3,'admin:unban_user','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"targetUserId\": 2}','2026-01-27 17:07:39.461'),(37,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 2, \"handleReason\": \"申诉通过\"}','2026-01-27 17:08:42.267'),(38,3,'user:ban','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"343\", \"userId\": 2}','2026-01-27 17:12:52.641'),(39,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 3, \"handleReason\": \"申诉通过\"}','2026-01-27 17:13:36.237'),(40,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 4, \"handleReason\": \"申诉通过\"}','2026-01-27 17:29:50.381'),(41,NULL,'post:audit','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 22, \"auditReason\": null, \"auditStatus\": 1}','2026-01-28 13:22:00.080'),(42,NULL,'post:audit','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 21, \"auditReason\": null, \"auditStatus\": 1}','2026-01-28 13:22:00.088'),(43,NULL,'post:audit','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 18, \"auditReason\": null, \"auditStatus\": 1}','2026-01-28 13:22:00.092'),(44,3,'admin:batch_audit_posts','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"count\": 3, \"postIds\": [22, 21, 18], \"auditStatus\": 1}','2026-01-28 13:22:00.101'),(45,3,'user:warn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"2\", \"userId\": 2}','2026-01-28 16:11:57.236'),(46,3,'user:warn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"1\", \"userId\": 2}','2026-01-28 16:12:00.506'),(47,3,'user:warn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"21321\", \"userId\": 2}','2026-01-28 16:12:04.236'),(48,3,'user:warn','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"123213\", \"userId\": 2}','2026-01-28 16:12:07.648'),(49,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 2, \"appealId\": 5, \"handleReason\": \"你骂人\"}','2026-01-28 17:14:48.824'),(50,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 6, \"handleReason\": \"申诉通过\"}','2026-01-28 17:15:29.260'),(51,NULL,'admin:take_down_post','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 8, \"reason\": \"11111\"}','2026-01-28 17:17:40.123'),(52,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 7, \"handleReason\": \"申诉通过\"}','2026-01-28 17:18:23.845'),(53,NULL,'admin:restore_post','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"postId\": 7}','2026-01-28 17:26:49.532'),(54,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 1, \"appealId\": 8, \"handleReason\": \"申诉通过\"}','2026-01-28 17:26:49.534'),(55,3,'user:ban','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"reason\": \"1\", \"userId\": 10}','2026-01-28 17:28:08.362'),(56,NULL,'user:unban','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"userId\": 10}','2026-01-28 17:28:11.021'),(57,3,'admin:unban_user','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"targetUserId\": 10}','2026-01-28 17:28:11.024'),(58,3,'appeal:handle','0:0:0:0:0:0:0:1','Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36','{\"status\": 2, \"appealId\": 9, \"handleReason\": \"1\"}','2026-01-28 17:29:05.127');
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
  `cover` varchar(255) DEFAULT NULL,
  `content` mediumtext,
  `images` json DEFAULT NULL,
  `role_tags` json DEFAULT NULL,
  `series_tags` json DEFAULT NULL,
  `style_tags` json DEFAULT NULL,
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
  PRIMARY KEY (`id`),
  KEY `idx_author` (`author_id`,`created_at`),
  KEY `idx_audit` (`audit_status`,`status`),
  KEY `idx_hot` (`hot_score`),
  FULLTEXT KEY `ft_post` (`title`,`content`)
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `post`
--

LOCK TABLES `post` WRITE;
/*!40000 ALTER TABLE `post` DISABLE KEYS */;
INSERT INTO `post` VALUES (5,2,'test2','http://localhost:8080/uploads/79864d93-4f60-4bd3-8042-5c7db5d2e12d.jpg','1231231','[\"http://localhost:8080/uploads/4ad2b6fe-5674-4765-8e6d-3f046f462a10.jpg\"]','[\"五条悟\"]','[\"咒术回战\"]','[\"古风\"]','妆造',1,1,2,'违规内容，已下架',3,0,0,0,3,'2026-01-23 18:31:36.239','2026-01-23 18:31:36.239',0,0,0),(6,2,'test3','http://localhost:8080/uploads/4f53fa5f-2767-48ca-98f7-ff30a45864b5.jpg','qw23','[\"http://localhost:8080/uploads/eb7ac92f-d253-47c6-a618-1fdb2c4529b9.jpg\"]','[\"五条悟\"]','[]','[]','其他',1,0,1,'1312312312',2,0,0,0,2,'2026-01-23 18:32:07.553','2026-01-23 18:32:07.553',0,0,1),(7,2,'tes4','http://localhost:8080/uploads/fffe55f3-614a-4eb0-9307-b8e792c95ced.jpg','','[\"http://localhost:8080/uploads/15fcce04-0e21-4c4b-a866-08c72fdec778.jpg\"]','[]','[]','[]','其他',1,0,1,'221312',2,0,0,0,2,'2026-01-23 18:32:16.850','2026-01-23 18:32:16.850',0,0,1),(8,2,'test5','http://localhost:8080/uploads/e599b379-e0eb-4c4b-b0bd-89734ce5b16d.jpg','dsfasdf','[\"http://localhost:8080/uploads/6cdbb69f-748b-4d0a-b343-46bef01d2fc1.jpg\"]','[]','[]','[]','其他',1,1,1,'11111',1,0,0,0,1,'2026-01-23 18:32:39.382','2026-01-23 18:32:39.382',0,0,0),(9,2,'test6','http://localhost:8080/uploads/d14fa6fe-5030-46b3-b17e-618607d618df.jpg','','[\"http://localhost:8080/uploads/a5a7e8df-b3ec-47e6-b8f4-3b6e8c10c4e1.jpg\"]','[]','[]','[]','其他',1,0,1,NULL,1,0,0,0,1,'2026-01-23 18:32:49.827','2026-01-23 18:32:49.827',0,0,1),(10,2,'test7','http://localhost:8080/uploads/d125d6bc-71df-4316-befc-a2b9a00a3886.jpg','','[\"http://localhost:8080/uploads/50526271-1839-46bd-9b9e-937be8f61026.jpg\"]','[]','[]','[]','其他',1,0,1,NULL,0,0,0,0,0,'2026-01-23 18:32:59.197','2026-01-23 18:32:59.197',0,0,0),(11,2,'test8','http://localhost:8080/uploads/28ed4623-dcd9-43dd-a7ba-c59d945d90ff.jpg','','[\"http://localhost:8080/uploads/d3bb78fc-434d-439a-8cd1-93ceeaed7599.jpg\"]','[]','[]','[]','其他',1,0,1,NULL,5,0,0,0,5,'2026-01-23 18:33:20.202','2026-01-23 18:33:20.202',0,0,0),(12,2,'test9','','haesdhsldhkldsajkldfjkldsakjlsdfjk;fdfdsdffddfs',NULL,'[]','[]','[]','妆造',1,0,1,NULL,3,1,1,1,13,'2026-01-23 18:39:40.613','2026-01-23 18:39:40.613',0,0,1),(13,4,'我是版主','http://localhost:8080/uploads/af5273c1-15f0-4895-a7a5-3f3bee077568.jpg','版主版主','[\"http://localhost:8080/uploads/be830510-c68f-49e2-bf0d-93ca1a0f4f37.jpg\"]','[\"五条悟\"]','[\"原神\"]','[\"古风\"]','其他',1,0,1,NULL,9,2,1,2,26,'2026-01-27 12:37:26.046','2026-01-27 12:37:26.046',0,1,0),(14,2,'hhaha','http://localhost:8080/uploads/9a5d0f56-2e90-44d0-a9f9-e74104b8401b.jpg','','[\"http://localhost:8080/uploads/53d42ad5-1de9-4597-868b-93f695a410e8.jpg\"]','[]','[]','[]','其他',1,0,1,NULL,1,0,0,1,3,'2026-01-27 13:20:00.600','2026-01-27 13:20:00.600',0,0,0),(15,2,'qwewr','http://localhost:8080/uploads/b6a50a6e-c67e-4a55-b9d3-9572cef84b1d.jpg','','[\"http://localhost:8080/uploads/bf392e51-cf3b-4805-95c2-e791e5b0fc85.jpg\"]','[]','[]','[]','其他',1,0,2,'323',0,0,0,0,0,'2026-01-27 13:27:48.303','2026-01-27 13:27:48.303',0,0,0),(17,2,'0976','http://localhost:8080/uploads/7bff31e3-2717-4c29-8c03-f53d85187618.jpg','1111111','[\"http://localhost:8080/uploads/b80c838f-6086-43ca-b68c-1d17724e706e.jpg\"]','[]','[]','[]','其他',1,0,1,'butso',7,1,0,4,20,'2026-01-27 15:12:20.969','2026-01-27 15:12:20.969',0,0,0),(18,2,'12323123231231','http://localhost:8080/uploads/6c38f13b-8c9e-4591-bb86-e748c51050c8.jpg','33343434342','[\"http://localhost:8080/uploads/1f5b53a1-3281-4807-b70f-440a85c9c4d6.jpg\", \"http://localhost:8080/uploads/cb0c61cb-ea2a-492e-a4b4-275d7d445523.jpg\", \"http://localhost:8080/uploads/b1b5526f-5d2d-4a20-b9ff-36b70ab3232d.jpg\", \"http://localhost:8080/uploads/0a19cf5d-5768-42c7-9c50-c43609f7a4af.jpg\", \"http://localhost:8080/uploads/fc895a26-679e-466b-af9f-87b7f41a8a49.jpg\", \"http://localhost:8080/uploads/7c677fba-81fd-4123-af4a-f0a19a5bff0a.jpg\", \"http://localhost:8080/uploads/34f7f48a-4301-4852-93c1-b7e60bc4740c.jpg\", \"http://localhost:8080/uploads/6d958e36-307c-451b-8b39-d0737499413f.jpg\", \"http://localhost:8080/uploads/ea30f82f-efee-48e3-8207-1d988c57ee9a.jpg\"]','[\"八重神子\"]','[\"Vocaloid\"]','[\"唯美\"]','展会',1,0,1,NULL,2,0,0,0,2,'2026-01-28 12:26:18.524','2026-01-28 12:26:18.524',0,0,0),(19,2,'123312321','http://localhost:8080/uploads/98fa83f5-3da7-4351-8098-e3ccebd3dfa1.jpg','2123123','[\"http://localhost:8080/uploads/204f8830-b70f-40ed-a114-e4be6e719803.jpg\"]','[]','[]','[]','其他',1,2,0,NULL,0,0,0,0,0,'2026-01-28 12:32:32.495','2026-01-28 12:42:11.010',1,0,0),(20,2,'123312321','http://localhost:8080/uploads/98fa83f5-3da7-4351-8098-e3ccebd3dfa1.jpg','2123123','[\"http://localhost:8080/uploads/204f8830-b70f-40ed-a114-e4be6e719803.jpg\"]','[]','[]','[]','其他',1,2,0,NULL,0,0,0,0,0,'2026-01-28 12:32:46.207','2026-01-28 12:42:03.534',1,0,0),(21,2,'123312321','http://localhost:8080/uploads/98fa83f5-3da7-4351-8098-e3ccebd3dfa1.jpg','2123123','[\"http://localhost:8080/uploads/204f8830-b70f-40ed-a114-e4be6e719803.jpg\"]','[]','[]','[]','其他',1,0,1,NULL,1,0,0,0,1,'2026-01-28 12:42:03.776','2026-01-28 12:42:03.776',0,0,0),(22,2,'123312321','http://localhost:8080/uploads/98fa83f5-3da7-4351-8098-e3ccebd3dfa1.jpg','2123123','[\"http://localhost:8080/uploads/204f8830-b70f-40ed-a114-e4be6e719803.jpg\"]','[]','[]','[]','其他',1,0,1,NULL,1,0,0,0,1,'2026-01-28 12:42:11.077','2026-01-28 12:42:11.077',0,0,0),(23,2,'asfdfdsafsadfsd','http://localhost:8080/uploads/4d2af405-8c6a-4dcb-a558-1135fe6af3d0.jpg','','[\"http://localhost:8080/uploads/c88babf3-85f4-46de-8001-d6e966811bc7.jpg\"]','[]','[]','[]','其他',1,2,0,NULL,0,0,0,0,0,'2026-01-28 12:42:50.910','2026-01-28 12:43:20.931',1,0,0),(24,2,'asfdfdsafsadfsd','http://localhost:8080/uploads/4d2af405-8c6a-4dcb-a558-1135fe6af3d0.jpg','','[\"http://localhost:8080/uploads/c88babf3-85f4-46de-8001-d6e966811bc7.jpg\"]','[]','[]','[]','其他',1,0,0,NULL,0,0,0,0,0,'2026-01-28 12:43:21.236','2026-01-28 12:43:21.236',0,0,0),(25,2,'111111','http://localhost:8080/uploads/40a986bc-43d5-4e07-b948-c58cbb37981c.jpg','','[\"http://localhost:8080/uploads/bc249258-2e24-489b-8ca1-85cfccdbf3c0.jpg\"]','[]','[]','[]','其他',0,2,0,NULL,0,0,0,0,0,'2026-01-28 12:48:17.896','2026-01-28 12:48:32.495',1,0,0),(26,2,'111111','http://localhost:8080/uploads/40a986bc-43d5-4e07-b948-c58cbb37981c.jpg','','[\"http://localhost:8080/uploads/bc249258-2e24-489b-8ca1-85cfccdbf3c0.jpg\"]','[]','[]','[]','其他',0,0,0,NULL,0,0,0,0,0,'2026-01-28 12:48:32.496','2026-01-28 12:48:32.496',0,0,0),(27,2,'2222222','http://localhost:8080/uploads/159e7df3-1eaf-431f-9bde-59c8254261bc.jpg','wedqwewq','[\"http://localhost:8080/uploads/7c793f2d-a13a-43b3-9b4e-393d53bbf9ef.jpg\"]','[\"五条悟\"]','[\"原神\"]','[\"唯美\"]','妆造',1,0,0,NULL,0,0,0,0,0,'2026-01-28 12:57:36.707','2026-01-28 12:57:36.707',0,0,0),(28,10,'等看海上花狂晒黄凯沙','http://localhost:8080/uploads/0ccb2e80-e77f-42c6-bf50-bb16f281490b.jpg','跟航空顶红的赛男坑红警但发放红单看韩红卡登芳','[\"http://localhost:8080/uploads/0af6e569-6337-4810-9431-dd8b60215c27.jpg\"]','[\"五条悟\"]','[]','[]','其他',1,0,0,NULL,0,0,0,0,0,'2026-01-28 13:14:28.079','2026-01-28 13:14:28.079',0,0,0);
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
INSERT INTO `post_like` VALUES (12,2,'2026-01-25 11:15:05.108'),(13,2,'2026-01-28 12:24:29.726'),(13,4,'2026-01-27 12:38:08.739'),(17,1,'2026-01-27 17:58:56.220');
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
INSERT INTO `post_tag` VALUES (5,11,'2026-01-23 18:31:36.240'),(5,20,'2026-01-23 18:31:36.244'),(5,34,'2026-01-23 18:31:36.246'),(6,11,'2026-01-23 18:32:07.555'),(13,11,'2026-01-27 12:37:26.052'),(13,18,'2026-01-27 12:37:26.063'),(13,34,'2026-01-27 12:37:26.066'),(18,17,'2026-01-28 12:26:18.528'),(18,22,'2026-01-28 12:26:18.535'),(18,32,'2026-01-28 12:26:18.537'),(27,11,'2026-01-28 12:58:42.879'),(27,18,'2026-01-28 12:58:42.882'),(27,32,'2026-01-28 12:58:42.884'),(28,11,'2026-01-28 13:14:28.080');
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
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `punish`
--

LOCK TABLES `punish` WRITE;
/*!40000 ALTER TABLE `punish` DISABLE KEYS */;
INSERT INTO `punish` VALUES (1,2,'mute','11111',3,'2026-01-27 12:57:00.558','2026-01-27 12:59:51.541','2026-01-27 12:57:00.561'),(2,2,'warn','4332',3,'2026-01-27 12:59:56.734',NULL,'2026-01-27 12:59:56.735'),(3,2,'warn','132321321',3,'2026-01-27 16:15:14.251',NULL,'2026-01-27 16:15:14.253'),(4,2,'mute','3323',3,'2026-01-27 16:16:04.711','2026-01-27 16:51:38.086','2026-01-27 16:16:04.712'),(5,2,'warn','3432432',3,'2026-01-27 16:51:43.564',NULL,'2026-01-27 16:51:43.565'),(6,2,'mute','23123',3,'2026-01-27 16:51:52.956','2026-01-27 17:29:50.378','2026-01-27 16:51:52.956'),(7,2,'ban','12332',3,'2026-01-27 17:07:14.011','2026-01-27 17:07:39.454','2026-01-27 17:07:14.013'),(8,2,'ban','343',3,'2026-01-27 17:12:52.632','2026-01-27 17:13:36.233','2026-01-27 17:12:52.635'),(9,2,'warn','2',3,'2026-01-28 16:11:57.224',NULL,'2026-01-28 16:11:57.227'),(10,2,'warn','1',3,'2026-01-28 16:12:00.503',NULL,'2026-01-28 16:12:00.504'),(11,2,'warn','21321',3,'2026-01-28 16:12:04.234',NULL,'2026-01-28 16:12:04.234'),(12,2,'warn','123213',3,'2026-01-28 16:12:07.645',NULL,'2026-01-28 16:12:07.645'),(13,10,'ban','1',3,'2026-01-28 17:28:08.359','2026-01-28 17:28:11.018','2026-01-28 17:28:08.360');
/*!40000 ALTER TABLE `punish` ENABLE KEYS */;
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
INSERT INTO `role` VALUES (5,'ADMIN','管理员','系统管理员，拥有所有权限','2026-01-17 17:20:20.352','2026-01-17 17:20:20.352'),(6,'MODERATOR','版主','内容版主，负责内容审核','2026-01-17 17:20:20.352','2026-01-17 17:20:20.352'),(7,'USER','普通用户','普通注册用户','2026-01-17 17:20:20.352','2026-01-17 17:20:20.352');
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
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `search_history`
--

LOCK TABLES `search_history` WRITE;
/*!40000 ALTER TABLE `search_history` DISABLE KEYS */;
INSERT INTO `search_history` VALUES (4,3,'8',1,'2026-01-18 14:09:29.679','2026-01-18 14:09:29.680'),(16,2,'初音未来',1,'2026-01-28 12:59:39.165','2026-01-28 12:59:39.168');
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
  `word` varchar(128) NOT NULL,
  `hit_count` bigint NOT NULL DEFAULT '0',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_word` (`word`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sensitive_word`
--

LOCK TABLES `sensitive_word` WRITE;
/*!40000 ALTER TABLE `sensitive_word` DISABLE KEYS */;
/*!40000 ALTER TABLE `sensitive_word` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stats_daily`
--

DROP TABLE IF EXISTS `stats_daily`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stats_daily` (
  `stat_date` date NOT NULL,
  `metric` varchar(64) NOT NULL,
  `value` bigint NOT NULL DEFAULT '0',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`stat_date`,`metric`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stats_daily`
--

LOCK TABLES `stats_daily` WRITE;
/*!40000 ALTER TABLE `stats_daily` DISABLE KEYS */;
/*!40000 ALTER TABLE `stats_daily` ENABLE KEYS */;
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
) ENGINE=InnoDB AUTO_INCREMENT=39 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tag`
--

LOCK TABLES `tag` WRITE;
/*!40000 ALTER TABLE `tag` DISABLE KEYS */;
INSERT INTO `tag` VALUES (1,'海神','role',4,'2026-01-16 18:31:29.402','2026-01-16 18:31:29.402'),(2,'等腮红','series',4,'2026-01-16 18:31:29.412','2026-01-16 18:31:29.412'),(3,'待定','style',1,'2026-01-16 19:13:29.367','2026-01-16 19:13:29.367'),(4,'dfdf','style',1,'2026-01-17 15:50:21.453','2026-01-17 15:50:21.453'),(5,'222','role',1,'2026-01-17 16:19:12.644','2026-01-17 16:19:12.644'),(6,'2323','series',1,'2026-01-17 16:19:12.648','2026-01-17 16:19:12.648'),(7,'23232','style',1,'2026-01-17 16:19:12.653','2026-01-17 16:19:12.653'),(8,'初音未来','role',151,'2026-01-17 17:21:15.406','2026-01-17 17:21:15.406'),(9,'雷姆','role',122,'2026-01-17 17:21:15.406','2026-01-17 17:21:15.406'),(10,'蕾姆','role',100,'2026-01-17 17:21:15.406','2026-01-17 17:21:15.406'),(11,'五条悟','role',189,'2026-01-17 17:21:15.406','2026-01-17 17:21:15.406'),(12,'炭治郎','role',90,'2026-01-17 17:21:15.406','2026-01-17 17:21:15.406'),(13,'祢豆子','role',113,'2026-01-17 17:21:15.406','2026-01-17 17:21:15.406'),(14,'胡桃','role',204,'2026-01-17 17:21:15.406','2026-01-17 17:21:15.406'),(15,'刻晴','role',162,'2026-01-17 17:21:15.406','2026-01-17 17:21:15.406'),(16,'甘雨','role',140,'2026-01-17 17:21:15.406','2026-01-17 17:21:15.406'),(17,'八重神子','role',133,'2026-01-17 17:21:15.406','2026-01-17 17:21:15.406'),(18,'原神','series',307,'2026-01-17 17:21:18.879','2026-01-17 17:21:18.879'),(19,'鬼灭之刃','series',252,'2026-01-17 17:21:18.879','2026-01-17 17:21:18.879'),(20,'咒术回战','series',223,'2026-01-17 17:21:18.879','2026-01-17 17:21:18.879'),(21,'Re:从零开始的异世界生活','series',182,'2026-01-17 17:21:18.879','2026-01-17 17:21:18.879'),(22,'Vocaloid','series',153,'2026-01-17 17:21:18.879','2026-01-17 17:21:18.879'),(23,'崩坏3','series',123,'2026-01-17 17:21:18.879','2026-01-17 17:21:18.879'),(24,'明日方舟','series',102,'2026-01-17 17:21:18.879','2026-01-17 17:21:18.879'),(25,'Fate系列','series',91,'2026-01-17 17:21:18.879','2026-01-17 17:21:18.879'),(26,'进击的巨人','series',80,'2026-01-17 17:21:18.879','2026-01-17 17:21:18.879'),(27,'我的英雄学院','series',70,'2026-01-17 17:21:18.879','2026-01-17 17:21:18.879'),(28,'甜美','style',201,'2026-01-17 17:21:22.014','2026-01-17 17:21:22.014'),(29,'酷炫','style',180,'2026-01-17 17:21:22.014','2026-01-17 17:21:22.014'),(30,'可爱','style',163,'2026-01-17 17:21:22.014','2026-01-17 17:21:22.014'),(31,'帅气','style',144,'2026-01-17 17:21:22.014','2026-01-17 17:21:22.014'),(32,'唯美','style',124,'2026-01-17 17:21:22.014','2026-01-17 17:21:22.014'),(33,'暗黑','style',104,'2026-01-17 17:21:22.014','2026-01-17 17:21:22.014'),(34,'古风','style',93,'2026-01-17 17:21:22.014','2026-01-17 17:21:22.014'),(35,'现代','style',80,'2026-01-17 17:21:22.014','2026-01-17 17:21:22.014'),(36,'日系','style',70,'2026-01-17 17:21:22.014','2026-01-17 17:21:22.014'),(37,'韩系','style',61,'2026-01-17 17:21:22.014','2026-01-17 17:21:22.014'),(38,'登塞进坑','style',1,'2026-01-23 17:59:06.431','2026-01-23 17:59:06.431');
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
  `phone` varchar(32) DEFAULT NULL,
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
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_email` (`email`),
  KEY `idx_status` (`status`),
  KEY `idx_last_login` (`last_login_at`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,'adfd','123@qq.com','15986217290','$2a$10$x3IN3fLWNgF/d3XG6.eDuekERx7cmraIjXke8YbKb9xFy7SX2/cf.','haha','http://localhost:8080/uploads/5dc235d3-d2de-40aa-a048-05276537583b.jpg','dsfdfsfdsfdf',0,'2019-01-14',NULL,0,NULL,NULL,'2026-01-16 18:26:57.088','2026-01-16 18:26:57.088',0),(2,'zeng','111@qq.com','15986217290','$2a$10$tEUzNIwHktYHKQoGi5.QRuxEpXR8PF528JD5sqlvNMgkgfxR0u5me','泡泡茶壶','http://localhost:8080/uploads/8969f491-0b81-40bd-8168-f1df966a40d6.jpg','2222<!--HOMEPAGE_CONFIG:{\"themeColor\":\"#d50e8f\",\"layout\":\"spacious\",\"showStats\":false,\"showTags\":false,\"showRecentPosts\":false,\"showFavorites\":true}-->',1,'2026-01-26','[\"咒术回战\", \"甜美\", \"酷炫\"]',0,NULL,NULL,'2026-01-17 16:17:22.420','2026-01-17 16:17:22.420',0),(3,'admin','admin@cosforum.com','13800000001','$2a$10$5ZEjrOkeubbabuJuURbZ4.Y6rS2AipV5KS5jWGb0Ds6rl2s1u6xYO','管理员','http://localhost:8080/uploads/71767c12-4785-4998-b627-6b62b1c251d7.jpg','系统管理员<!--HOMEPAGE_CONFIG:{\"themeColor\":\"#e70e70\",\"layout\":\"spacious\",\"showStats\":true,\"showTags\":true,\"showRecentPosts\":true}-->',1,'1990-01-01','[\"管理员\", \"二次元\"]',0,NULL,NULL,'2026-01-17 17:21:06.238','2026-01-17 17:40:04.885',0),(4,'moderator','moderator@cosforum.com','13800000002','$2a$10$5ZEjrOkeubbabuJuURbZ4.Y6rS2AipV5KS5jWGb0Ds6rl2s1u6xYO','版主小助手','http://localhost:8080/uploads/416afdf8-068a-4a08-b0f9-4713e2d35b40.jpg','内容审核版主',2,'1992-05-15','[\"版主\", \"审核\"]',0,NULL,NULL,'2026-01-17 17:21:06.238','2026-01-23 18:47:03.244',0),(5,'user1','user1@cosforum.com','13800000011','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy','Cosplay爱好者1','https://via.placeholder.com/100','热爱Cosplay的二次元爱好者',1,'1995-03-20','[\"Cosplay\", \"二次元\", \"摄影\"]',0,NULL,NULL,'2026-01-17 17:21:06.238','2026-01-17 17:21:06.238',0),(6,'user2','user2@cosforum.com','13800000012','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy','Cosplay爱好者2','https://via.placeholder.com/100','专业Cosplay摄影师',2,'1993-07-10','[\"Cosplay\", \"摄影\", \"后期\"]',0,NULL,NULL,'2026-01-17 17:21:06.238','2026-01-17 17:21:06.238',0),(7,'user3','user3@cosforum.com','13800000013','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy','Cosplay爱好者3','https://via.placeholder.com/100','喜欢角色扮演',1,'1998-11-25','[\"Cosplay\", \"角色扮演\"]',0,NULL,NULL,'2026-01-17 17:21:06.238','2026-01-17 17:21:06.238',0),(8,'user4','user4@cosforum.com','13800000014','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy','Cosplay爱好者4','https://via.placeholder.com/100','二次元文化传播者',2,'1996-09-05','[\"二次元\", \"Cosplay\", \"动漫\"]',0,NULL,NULL,'2026-01-17 17:21:06.238','2026-01-17 17:21:06.238',0),(9,'user5','user5@cosforum.com','13800000015','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy','Cosplay爱好者5','https://via.placeholder.com/100','妆造师',1,'1994-12-30','[\"妆造\", \"Cosplay\", \"美妆\"]',0,NULL,NULL,'2026-01-17 17:21:06.238','2026-01-17 17:21:06.238',0),(10,'abcd','1234@qq.com',NULL,'$2a$10$BERJy68XwzclKpKJB0bGG.jG7ByLO5UkOH8x9UGFxtY3wq.4Ena8.','曾博儒',NULL,NULL,0,NULL,NULL,0,NULL,NULL,'2026-01-28 13:12:18.727','2026-01-28 13:12:18.727',0);
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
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
INSERT INTO `user_role` VALUES (1,1,'2026-01-17 17:21:11.315'),(2,2,'2026-01-17 17:21:11.315'),(3,3,'2026-01-17 17:21:11.315'),(3,5,'2026-01-17 17:43:42.430'),(4,3,'2026-01-17 17:21:11.315'),(4,6,'2026-01-27 12:31:16.389'),(5,3,'2026-01-17 17:21:11.315'),(6,3,'2026-01-17 17:21:11.315'),(7,3,'2026-01-17 17:21:11.315');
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

-- Dump completed on 2026-01-28 17:51:59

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='敏感词库';
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `sensitive_word` WRITE;
/*!40000 ALTER TABLE `sensitive_word` DISABLE KEYS */;
/*!40000 ALTER TABLE `sensitive_word` ENABLE KEYS */;
UNLOCK TABLES;
