-- MySQL dump 10.13  Distrib 8.0.36, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: ruoyi-vue-pro
-- ------------------------------------------------------
-- Server version	8.0.37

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
-- Table structure for table `graph_chat_conversation`
--

DROP TABLE IF EXISTS `graph_chat_conversation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `graph_chat_conversation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '对话编号',
  `user_id` bigint NOT NULL COMMENT '用户编号',
  `title` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '对话标题',
  `pinned` bit(1) NOT NULL COMMENT '是否置顶',
  `pinned_time` datetime DEFAULT NULL COMMENT '置顶时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint DEFAULT NULL COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识图谱问答对话表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `graph_chat_conversation`
--

LOCK TABLES `graph_chat_conversation` WRITE;
/*!40000 ALTER TABLE `graph_chat_conversation` DISABLE KEYS */;
INSERT INTO `graph_chat_conversation` VALUES (1,1,'新对话',_binary '\0','2026-04-29 19:54:01','1','2026-04-29 19:46:32','1','2026-05-01 20:01:20',_binary '',1),(2,1,'新对话',_binary '\0',NULL,'1','2026-05-01 20:01:21','1','2026-05-01 20:29:49',_binary '',1),(3,1,'新对话',_binary '\0',NULL,'1','2026-05-01 20:29:51','1','2026-05-01 20:40:35',_binary '',1),(4,1,'新对话',_binary '\0',NULL,'1','2026-05-01 20:40:36','1','2026-05-01 20:55:05',_binary '',1),(5,1,'新对话',_binary '\0',NULL,'1','2026-05-01 20:54:24','1','2026-05-01 20:58:56',_binary '',1),(6,1,'新对话',_binary '\0',NULL,'1','2026-05-01 20:55:11','1','2026-05-01 21:12:14',_binary '',1),(7,1,'新对话',_binary '\0',NULL,'1','2026-05-01 20:59:04','1','2026-05-01 21:12:13',_binary '',1),(8,1,'新对话',_binary '\0',NULL,'1','2026-05-01 21:08:41','1','2026-05-01 21:12:10',_binary '',1),(9,1,'新对话',_binary '\0',NULL,'1','2026-05-01 21:12:15','1','2026-05-02 14:05:30',_binary '',1),(10,1,'新对话',_binary '\0','2026-05-01 23:32:30','1','2026-05-01 22:35:06','1','2026-05-02 14:05:28',_binary '',1),(11,1,'新对话',_binary '\0',NULL,'1','2026-05-02 13:55:32','1','2026-05-02 14:05:26',_binary '',1),(12,1,'新对话',_binary '\0',NULL,'1','2026-05-02 14:05:08','1','2026-05-02 14:05:24',_binary '',1),(13,1,'新对话',_binary '\0',NULL,'1','2026-05-02 14:05:17','1','2026-05-02 14:05:22',_binary '',1),(14,1,'新对话',_binary '\0',NULL,'1','2026-05-02 14:09:51','1','2026-05-02 14:10:03',_binary '',1),(15,1,'新对话',_binary '\0',NULL,'1','2026-05-02 14:09:52','1','2026-05-02 14:10:01',_binary '',1),(16,1,'新对话',_binary '\0',NULL,'1','2026-05-02 14:10:05','1','2026-05-02 14:10:12',_binary '',1),(17,1,'新对话',_binary '\0',NULL,'1','2026-05-02 14:10:06','1','2026-05-02 14:10:10',_binary '',1),(18,1,'新对话',_binary '\0',NULL,'1','2026-05-02 14:17:28','1','2026-05-02 14:21:19',_binary '',1),(19,1,'新对话',_binary '\0',NULL,'1','2026-05-02 14:21:13','1','2026-05-02 14:21:17',_binary '',1),(20,1,'新对话',_binary '\0',NULL,'1','2026-05-02 14:21:20','1','2026-05-02 14:24:52',_binary '',1),(21,1,'新对话',_binary '\0',NULL,'1','2026-05-02 14:21:27','1','2026-05-02 14:24:49',_binary '',1),(22,1,'新对话',_binary '\0',NULL,'1','2026-05-02 14:24:42','1','2026-05-02 14:24:46',_binary '',1),(23,1,'新对话',_binary '\0','2026-05-02 15:13:28','1','2026-05-02 15:13:27','1','2026-05-02 15:13:30',_binary '\0',1),(24,1,'新对话',_binary '\0',NULL,'1','2026-05-02 15:13:40','1','2026-05-02 15:13:40',_binary '\0',1);
/*!40000 ALTER TABLE `graph_chat_conversation` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-05-02 16:30:14
