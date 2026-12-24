/*M!999999\- enable the sandbox mode */ 
-- MariaDB dump 10.19-12.3.2-MariaDB, for Win64 (AMD64)
--
-- Host: localhost    Database: groupware
-- ------------------------------------------------------
-- Server version	12.3.2-MariaDB

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*M!100616 SET @OLD_NOTE_VERBOSITY=@@NOTE_VERBOSITY, NOTE_VERBOSITY=0 */;

--
-- Current Database: `groupware`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `groupware` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_uca1400_ai_ci */;

USE `groupware`;

--
-- Table structure for table `approval_doc`
--

DROP TABLE IF EXISTS `approval_doc`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `approval_doc` (
  `doc_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `drafter_emp_num` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_uca1400_ai_ci DEFAULT NULL,
  `doc_type` varchar(50) NOT NULL,
  `title` varchar(200) NOT NULL,
  `content` text NOT NULL,
  `doc_status` varchar(20) NOT NULL DEFAULT 'PENDING',
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `is_proxy_approved` tinyint(1) NOT NULL DEFAULT 0 COMMENT '전결 종결 여부(0:일반, 1:전결)',
  PRIMARY KEY (`doc_id`),
  KEY `fk_approval_doc_drafter` (`drafter_emp_num`),
  CONSTRAINT `fk_approval_doc_drafter` FOREIGN KEY (`drafter_emp_num`) REFERENCES `employees` (`emp_num`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `approval_line`
--

DROP TABLE IF EXISTS `approval_line`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `approval_line` (
  `line_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '결재선 번호',
  `doc_id` bigint(20) NOT NULL COMMENT '결재 문서 번호',
  `approver_emp_num` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_uca1400_ai_ci DEFAULT NULL COMMENT '결재자 사번',
  `step_order` int(11) NOT NULL COMMENT '결재 순서',
  `line_status` varchar(20) NOT NULL DEFAULT 'WAITING' COMMENT '결재선 처리 상태',
  `comment` varchar(500) DEFAULT NULL COMMENT '결재 의견',
  `approved_at` datetime DEFAULT NULL COMMENT '결재 처리일시',
  `is_proxy` tinyint(1) NOT NULL DEFAULT 0 COMMENT '전결 처리 여부',
  `proxy_reason` varchar(500) DEFAULT NULL COMMENT '전결 사유',
  PRIMARY KEY (`line_id`),
  KEY `fk_approval_line_doc` (`doc_id`),
  KEY `fk_approval_line_approver` (`approver_emp_num`),
  CONSTRAINT `fk_approval_line_approver` FOREIGN KEY (`approver_emp_num`) REFERENCES `employees` (`emp_num`) ON DELETE SET NULL,
  CONSTRAINT `fk_approval_line_doc` FOREIGN KEY (`doc_id`) REFERENCES `approval_doc` (`doc_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=36 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='전자결재 결재선';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `approval_reference`
--

DROP TABLE IF EXISTS `approval_reference`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `approval_reference` (
  `ref_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '참조 PK',
  `doc_id` bigint(20) NOT NULL COMMENT '문서 ID',
  `ref_emp_num` varchar(20) NOT NULL COMMENT '참조자 사번',
  `ref_type` varchar(20) NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT(상신시), MID(결재중추가)',
  `added_by_emp_num` varchar(20) NOT NULL COMMENT '지정자 사번',
  `is_read` tinyint(1) NOT NULL DEFAULT 0 COMMENT '열람 여부(0:미열람, 1:열람)',
  `read_at` datetime DEFAULT NULL COMMENT '열람 여부(0:미열람, 1:열람)',
  `created_at` datetime NOT NULL DEFAULT current_timestamp() COMMENT '등록 시각',
  PRIMARY KEY (`ref_id`),
  UNIQUE KEY `uq_doc_ref_emp` (`doc_id`,`ref_emp_num`),
  UNIQUE KEY `uq_approval_reference_doc_emp` (`doc_id`,`ref_emp_num`),
  KEY `idx_ref_emp_read` (`ref_emp_num`,`is_read`),
  CONSTRAINT `fk_ref_doc` FOREIGN KEY (`doc_id`) REFERENCES `approval_doc` (`doc_id`),
  CONSTRAINT `fk_ref_emp` FOREIGN KEY (`ref_emp_num`) REFERENCES `employees` (`emp_num`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='전자결재 참조자 테이블';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `board`
--

DROP TABLE IF EXISTS `board`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `board` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '게시글 번호',
  `emp_num` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_uca1400_ai_ci DEFAULT NULL,
  `type_name` varchar(20) NOT NULL COMMENT '말머리 (공지, 자료, 일반)',
  `user_name` varchar(50) NOT NULL COMMENT '작성자',
  `pass` varchar(100) NOT NULL COMMENT '수정/삭제용 비밀번호',
  `title` varchar(200) NOT NULL COMMENT '제목',
  `content` text NOT NULL COMMENT '내용',
  `created_at` datetime NOT NULL DEFAULT current_timestamp() COMMENT '작성일시',
  PRIMARY KEY (`id`),
  KEY `fk_board_employees_emp_num` (`emp_num`),
  CONSTRAINT `fk_board_employees_emp_num` FOREIGN KEY (`emp_num`) REFERENCES `employees` (`emp_num`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='사내 게시판';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `employees`
--

DROP TABLE IF EXISTS `employees`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `employees` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `emp_num` varchar(20) NOT NULL,
  `name` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `tel` varchar(20) NOT NULL,
  `position` varchar(30) NOT NULL,
  `dept` varchar(50) NOT NULL,
  `email` varchar(100) NOT NULL,
  `role` varchar(20) NOT NULL DEFAULT 'USER',
  PRIMARY KEY (`id`),
  UNIQUE KEY `emp_no` (`emp_num`),
  UNIQUE KEY `email` (`email`),
  UNIQUE KEY `emp_num` (`emp_num`)
) ENGINE=InnoDB AUTO_INCREMENT=53 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `file_info`
--

DROP TABLE IF EXISTS `file_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `file_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '파일 PK',
  `board_id` bigint(20) NOT NULL COMMENT '게시글 ID (FK)',
  `original_name` varchar(255) NOT NULL COMMENT '원본 파일명',
  `saved_name` varchar(255) NOT NULL COMMENT '실제 저장 파일명',
  `saved_path` varchar(500) NOT NULL COMMENT '저장 경로',
  `size` bigint(20) NOT NULL COMMENT '파일 크기 (bytes)',
  `extension` varchar(20) NOT NULL COMMENT '파일 확장자',
  PRIMARY KEY (`id`),
  KEY `idx_file_info_board_id` (`board_id`),
  CONSTRAINT `fk_file_info_board` FOREIGN KEY (`board_id`) REFERENCES `board` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='게시글 첨부파일 정보';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `tel` varchar(30) DEFAULT NULL,
  `email` varchar(150) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping routines for database 'groupware'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*M!100616 SET NOTE_VERBOSITY=@OLD_NOTE_VERBOSITY */;

-- Dump completed on 2026-12-24 10:06:45
