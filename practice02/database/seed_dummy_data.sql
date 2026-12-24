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
-- Dumping data for table `approval_doc`
--

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `approval_doc` WRITE;
/*!40000 ALTER TABLE `approval_doc` DISABLE KEYS */;
INSERT INTO `approval_doc` VALUES
(1,'B00009','휴가원','연차신청서','개인사정으로 2026년 12월 15일 화요일에 연차를 신청합니다.','PENDING','2026-12-14 16:15:52',0),
(2,'B00009','기안서','고객지원팀 물품구매의 건','다음과 같이 청구합니다.','PENDING','2026-12-14 16:24:52',0),
(3,'B00021','기안서','인사 발령의 件 (1차)','2026년 12월 16일 인사 발령의 件을 다음과 같이 보고 드립니다.','WITHDRAWN','2026-12-16 10:26:59',0),
(4,'B00015','지출결의서','서비스기획팀 지출결의에 관한 件','다음과 같이 지출 결의를 보고드립니다.','PENDING','2026-12-16 17:15:43',0),
(5,'B00015','지출결의서','ㅇㅇㅇ','ㅂㅂㅂ','PENDING','2026-12-16 17:29:55',0),
(6,'B00021','기안서','기안합니다','1번','WITHDRAWN','2026-12-18 17:30:13',0),
(7,'B00021','휴가원','휴가 보고','이것도 해주세염','WITHDRAWN','2026-12-18 17:30:51',0),
(8,'B00021','기안서','기안합니다','1번','WITHDRAWN','2026-12-18 18:35:38',0),
(9,'B00021','기안서','인사 발령의 件 (1차 수정)','2026년 12월 16일 인사 발령의 件을 다음과 같이 보고 드립니다. 첨부파일은 나중에 드릴게요','PENDING','2026-12-18 19:14:53',0),
(10,'B00021','기안서','인사 발령의 件 (2차)','2026년 12월 18일 인사 발령의 件을 다음과 같이 보고 드립니다.','PENDING','2026-12-18 19:24:08',0),
(11,'B00021','기안서','인사과 업무보고1','인사과 업무 보고 드립니다.','PENDING','2026-12-23 14:42:17',0),
(12,'B00021','기안서','신입사원 입사 보고의 건','다음과 같이 보고합니다.','PENDING','2026-12-23 14:54:18',0);
/*!40000 ALTER TABLE `approval_doc` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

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
-- Dumping data for table `approval_line`
--

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `approval_line` WRITE;
/*!40000 ALTER TABLE `approval_line` DISABLE KEYS */;
INSERT INTO `approval_line` VALUES
(1,1,'B00001',1,'APPROVED','','2026-12-18 19:26:21',0,NULL),
(2,1,'B00000',2,'WAITING',NULL,NULL,0,NULL),
(3,2,'B00002',1,'WAITING',NULL,NULL,0,NULL),
(4,2,'B00001',2,'WAITING',NULL,NULL,0,NULL),
(5,2,'B00000',3,'WAITING',NULL,NULL,0,NULL),
(6,3,'B00011',1,'APPROVED','','2026-12-17 17:17:08',0,NULL),
(7,3,'B00001',2,'REJECTED','첨부파일이 빠졌네요...','2026-12-17 17:18:38',0,NULL),
(8,3,'B00000',3,'WAITING',NULL,NULL,0,NULL),
(9,4,'B00005',1,'WAITING',NULL,NULL,0,NULL),
(10,4,'B00001',2,'WAITING',NULL,NULL,0,NULL),
(11,4,'B00000',3,'WAITING',NULL,NULL,0,NULL),
(12,5,'B00005',1,'WAITING',NULL,NULL,0,NULL),
(13,5,'B00001',2,'WAITING',NULL,NULL,0,NULL),
(14,5,'B00000',3,'WAITING',NULL,NULL,0,NULL),
(15,6,'B00011',1,'WAITING',NULL,NULL,0,NULL),
(16,6,'B00001',2,'WAITING',NULL,NULL,0,NULL),
(17,6,'B00000',3,'WAITING',NULL,NULL,0,NULL),
(18,7,'B00011',1,'WAITING',NULL,NULL,0,NULL),
(19,7,'B00001',2,'WAITING',NULL,NULL,0,NULL),
(20,7,'B00000',3,'WAITING',NULL,NULL,0,NULL),
(21,8,'B00011',1,'APPROVED','','2026-12-18 18:38:42',0,NULL),
(22,8,'B00001',2,'WAITING',NULL,NULL,0,NULL),
(23,8,'B00000',3,'WAITING',NULL,NULL,0,NULL),
(24,9,'B00011',1,'WAITING',NULL,NULL,0,NULL),
(25,9,'B00001',2,'WAITING',NULL,NULL,0,NULL),
(26,9,'B00000',3,'WAITING',NULL,NULL,0,NULL),
(27,10,'B00011',1,'WAITING',NULL,NULL,0,NULL),
(28,10,'B00001',2,'WAITING',NULL,NULL,0,NULL),
(29,10,'B00000',3,'WAITING',NULL,NULL,0,NULL),
(30,11,'B00011',1,'WAITING',NULL,NULL,0,NULL),
(31,11,'B00001',2,'WAITING',NULL,NULL,0,NULL),
(32,11,'B00000',3,'WAITING',NULL,NULL,0,NULL),
(33,12,'B00011',1,'APPROVED','','2026-12-23 15:23:32',0,NULL),
(34,12,'B00001',2,'WAITING',NULL,NULL,0,NULL),
(35,12,'B00000',3,'WAITING',NULL,NULL,0,NULL);
/*!40000 ALTER TABLE `approval_line` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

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
-- Dumping data for table `approval_reference`
--

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `approval_reference` WRITE;
/*!40000 ALTER TABLE `approval_reference` DISABLE KEYS */;
INSERT INTO `approval_reference` VALUES
(1,12,'B00032','DRAFT','B00021',1,'2026-12-23 14:56:25','2026-12-23 14:54:18');
/*!40000 ALTER TABLE `approval_reference` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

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
-- Dumping data for table `board`
--

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `board` WRITE;
/*!40000 ALTER TABLE `board` DISABLE KEYS */;
INSERT INTO `board` VALUES
(1,'B00050','일반','선지민','1234','안녕하세요 선지민 사원입니다.','잘 부탁드립니다.','2026-12-05 16:26:20'),
(4,'B00001','공지','유지민 사장','9423','언녕하세요??','안녕?','2026-12-08 11:16:56'),
(7,'B00051','공지','박시원 대리','1234','나 입사함','대리로 낙하산','2026-12-08 15:49:34'),
(10,'B00001','자료','유지민 사장','$2a$10$V66X5X57RZgD0Cp3aYoYbucRMoL.O1xnJQNeVoLR0.EpuIM.j43d6','자료3','ㅇㅇ','2026-12-11 10:18:42'),
(11,'B00001','자료','유지민 사장','$2a$10$i8ZRSori92GvxVbQf4i18O8zO/txHPURLgcIl96lx1XrVHQk.FPSi','123','123','2026-12-11 10:49:10'),
(12,'B00001','자료','유지민 사장','$2a$10$ko4Eb23kINyh.i7kOQppHOl/E6zVQgHVZWr3QbtSq7k7a.7MyAf8G','345','ㄹㅇ','2026-12-11 10:51:21'),
(13,'B00001','자료','유지민 사장','$2a$10$Bjgmr9PTTZuM35NrC2Kh3ekrA1GlXa6zAM47NosvNgpscWpeJBtva','334','666','2026-12-11 11:11:44'),
(14,'B00001','자료','유지민 사장','$2a$10$VEox8QNOM1NtWBm1JM2vReAXMGP5BlUvmYrGzHMukJx4hLOPjVFR2','시안','자료공유','2026-12-11 11:26:29'),
(15,'B00001','자료','유지민 사장','$2a$10$vtzcu4WLaoCZkyK6.3q11efTr2kv7hbCD2n1A.OIxpTZliAmivA92','하암','ㄹㄹ','2026-12-11 11:45:32'),
(16,'B00001','자료','유지민 사장','$2a$10$7d.Dx/wfJAHX/e4ChZ4r6eeIHr7G4MdRIqL5JdeTbs.8maqsc2qoG','ㅇㅇ','ㅇㅈㅈ','2026-12-11 14:16:20'),
(17,'B00001','자료','유지민 사장','$2a$10$.VzpQu9w0gYKY3ytkcK6w.DmF4FW/3RI7hjfkx6UGXmfO.8nO.Jiy','ㅇㅇㅇ?','123','2026-12-11 14:17:56'),
(18,'B00005','자료','강서윤 부장','$2a$10$Pfzbv4f34CoTF9s52VbLVezC/6Xa4CBt2kqUNGIfcw4yFaDLWVB1m','업무메뉴얼','올립니다.','2026-12-11 15:45:04');
/*!40000 ALTER TABLE `board` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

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
-- Dumping data for table `employees`
--

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `employees` WRITE;
/*!40000 ALTER TABLE `employees` DISABLE KEYS */;
INSERT INTO `employees` VALUES
(1,'B00000','장은성','$2a$10$tYFXr1xtLLgp5Pdna/2iqOP6f0EsNnVuE1lb9nFxrfAfbygZnZmkC','010-2165-8386','대표이사','경영총괄','es.jang00@esgroup.com','USER'),
(2,'B00001','유지민','$2a$10$F/3I5sO3aCiqob1WptMgI.Hp2Y4vzdEfoKRIccelec0vRpYS4pPYG','010-2025-4815','사장','경영기획실','jm.yoo01@esgroup.com','USER'),
(3,'B00002','박도윤','$2a$10$2lKATsdd74SGm0fCenWZu.RvgiyDl5.vdzceg7jOKOr9uMjvUt7YW','010-6568-7830','이사','재무회계팀','dy.park02@esgroup.com','USER'),
(4,'B00003','최지우','$2a$10$RXW5Ag6GqD6X0i0/ze7/UeyM4ZU9.a8drvyF.KQfw8ttQydslqw9i','010-4750-3407','부장','플랫폼개발팀','jw.choi03@esgroup.com','USER'),
(5,'B00004','정하준','$2a$10$vJLuJzMZdmMPdSMZhlvpzuT0VJw4XXiyIHWSYg6LXUT/TASRgnkO2','010-6710-9190','부장','플랫폼개발팀','hj.jung04@esgroup.com','USER'),
(6,'B00005','강서윤','$2a$10$dZtAr8lB6Pig.XAzghNvreXnE8KY4beLvJBBHpLx1HWIDFAmJ4xYG','010-5546-6261','부장','서비스기획팀','sy.kang05@esgroup.com','USER'),
(7,'B00006','조은우','$2a$10$nER3h5Y8WQk/bqCV1u5PQeIJRIKiQ.tX1n3obQLq65XzpMtG2H9A6','010-3553-2763','차장','영업1팀','ew.jo06@esgroup.com','USER'),
(8,'B00007','윤지안','$2a$10$Q2TLC7JNjh3FULYW1eyO0e23JsSlOIm6.5DR6VX0Okq30AhvwGNc.','010-1502-9036','차장','마케팅팀','ja.yoon07@esgroup.com','USER'),
(9,'B00008','장시우','$2a$10$QMRYEyZglcn809emuvtbKuYZP8rR/5IKnpiQLPTgHKz66hktFeqZq','010-8268-2314','차장','인프라운영팀','sw.jang08@esgroup.com','ADMIN'),
(10,'B00009','임하윤','$2a$10$DU4LzLTTlKBERcGNtRhqtOJhIHdcGOQYLPh4DIUCSZXxWih66KjOC','010-1901-6201','차장','고객지원팀','hy.lim09@esgroup.com','USER'),
(11,'B00010','한주원','$2a$10$0yKtlxceQJgOKZQb3hFadeAxduHGyOuD.JR6J6Fqqp2G0BqqlFzQa','010-2909-3638','차장','경영기획팀','jw.han10@esgroup.com','USER'),
(12,'B00011','신수아','$2a$10$lSHXIYPTy75OTrEKYCTdf.Z87blzQm4hpXzmoZGhMInZpJk44oWxO','010-3409-8652','과장','인사팀','sa.shin11@esgroup.com','USER'),
(13,'B00012','오지호','$2a$10$.J/LcSzHJ31fZGs2W7mF3.v4OVprpO3QLXeh7QqyDbS9o4vpKNH2K','010-7208-1941','과장','재무회계팀','jh.oh12@esgroup.com','USER'),
(14,'B00013','서예은','$2a$10$uNpUibRvuS82Zde3fqTFQuWATq5eMc6fkNR6cs34P4ASEEuowFtlS','010-9589-4701','과장','플랫폼개발팀','ye.seo13@esgroup.com','USER'),
(15,'B00014','권준서','$2a$10$gP1KpaOC/zC3rQqR6bSbbuHTTNuWshW0eXB83026AyonzKBY83FR2','010-7580-1691','과장','플랫폼개발팀','js.kwon14@esgroup.com','USER'),
(16,'B00015','황다은','$2a$10$ZPMvREc03jk51QCIoHZsIOZsdKs9/snw4MXDNy7Q881I.hUq4kukm','010-7506-1384','과장','서비스기획팀','de.hwang15@esgroup.com','USER'),
(17,'B00016','안현우','$2a$10$xvqJdPUq9C1dwEjiF3qhC.t29fYRzHUzcqPUrzrXFMZqfxz6KusLW','010-1864-4113','과장','영업1팀','hw.ahn16@esgroup.com','USER'),
(18,'B00017','송지민','$2a$10$o.XJzFftfu5YDvjYP1FoPOS0YhAnkUgNvrgM7GJ6PqrvtPX6YqbwS','010-2512-5651','과장','마케팅팀','jm.song17@esgroup.com','USER'),
(19,'B00018','전민재','$2a$10$s1Rs/UX6hPaKaZZvJvRguOqeP0TK52CoGaVSqsKG2fC3hIYqNVcF.','010-8645-1066','과장','인프라운영팀','mj.jeon18@esgroup.com','USER'),
(20,'B00019','홍서현','$2a$10$kWQVwg6YauOnj0qnxPCfJe8LqcoFWhK977rSHfNT3YxqjKsRNZU52','010-4777-6700','과장','고객지원팀','sh.hong19@esgroup.com','USER'),
(21,'B00020','유도현','$2a$10$Ux5bGSTu84Y/FZ5bewu0L.R27AVxn6N.R9U0nkPxh2sQAF4H5VAp.','010-6758-5277','대리','경영기획팀','dh.yoo20@esgroup.com','USER'),
(22,'B00021','문채원','$2a$10$2CcTGrRzroCZxLAXsvBe9eyZ4TimD1ddvrO0TV04/p/yZ5LoWiQqW','010-8718-9262','대리','인사팀','cw.moon21@esgroup.com','USER'),
(23,'B00022','양건우','$2a$10$apNxGXhk6AGktp1ivRZaKugb2XzvqRWFp3I33z.bSmk5JiFz1b/Fu','010-4005-6548','대리','재무회계팀','gw.yang22@esgroup.com','USER'),
(24,'B00023','손아윤','$2a$10$zYml9dqi/MR8F9xmjoPy8OHjNtoIUwFJFvqK/y6hYMXJgVEyUR7yi','010-5997-5801','대리','플랫폼개발팀','ay.son23@esgroup.com','USER'),
(25,'B00024','배지훈','$2a$10$1L8LRRuun/Msm2NW3nO6t.RXH18yJdfUHQrFfKnEGVTpwJL1L5jYa','010-4661-1268','대리','플랫폼개발팀','jh.bae24@esgroup.com','USER'),
(26,'B00025','조예린','$2a$10$EnRgqCyn51.5jUCL0J3TqOzz1NKEC8S4IOc7AnAin2bMmPivsdw1S','010-5983-9842','대리','서비스기획팀','yr.jo25@esgroup.com','USER'),
(27,'B00026','백승현','$2a$10$QpSdBmp7oojdHH7sLCeipenvzztqGX4XFMBMQu25Q/9wxilnlSc9u','010-3792-8168','대리','영업2팀','sh.baek26@esgroup.com','USER'),
(28,'B00027','허소율','$2a$10$G/vP7miFUx4z7C1Qw0pT5uUPPo3omU8tdiQi0ElHbLU.eqDdnAAB2','010-8830-2749','대리','마케팅팀','sy.heo27@esgroup.com','USER'),
(29,'B00028','남태민','$2a$10$y5UG0and4vp4Jd10kDP54.6SbrmuB9Fo50NfZ8fshnzFzUle7Gh/q','010-3031-1388','대리','인프라운영팀','tm.nam28@esgroup.com','USER'),
(30,'B00029','심지유','$2a$10$vEc7WpfDdjHMK.c7wCchke.Et1kdmvy1WWvYnANzRmA.5pz.lOnti','010-6080-2853','대리','고객지원팀','jy.shim29@esgroup.com','USER'),
(31,'B00030','노우진','$2a$10$53xWb8xat5TOBtHOAjTtpOrugr78c2vuKc/dQWPUhZMt/jFiHI13m','010-1566-3754','대리','경영기획팀','wj.noh30@esgroup.com','USER'),
(32,'B00031','하채린','$2a$10$Qp.R4U7WxX6jp5Qd/FIItuYoWtAWmF/xfz0yoLca1y1MOcFNLBpwK','010-8117-9360','대리','인사팀','cr.ha31@esgroup.com','USER'),
(33,'B00032','곽동현','$2a$10$6NYELgbZ38wVxkfVYIS5W.9IKWNpcEVnahNC35E4wQvEOdwJ9qHdC','010-6155-1434','대리','재무회계팀','dh.kwak32@esgroup.com','USER'),
(34,'B00033','성예진','$2a$10$JtMdwM.kdKgwqHd14VxwW..HQwmAHgcvV5bAkxcHiG7c1TxJG5dz.','010-5231-8037','사원','플랫폼개발팀','yj.sung33@esgroup.com','USER'),
(35,'B00034','차민성','$2a$10$JXuX2mzfXTaFnFwTABT0fu7JTZhy2VXfHLF/DmQZthFQEeCoQ5pqm','010-2343-3245','사원','플랫폼개발팀','ms.cha34@esgroup.com','USER'),
(36,'B00035','주서진','$2a$10$28oqos7ZezeGdZUcHshtA.NpsjygdsSQCn1wi1gXYjFXvxWNiSxSC','010-3237-8602','사원','서비스기획팀','sj.joo35@esgroup.com','USER'),
(37,'B00036','우현준','$2a$10$TRpVbXmSeanTAnafajVc.OExnh59ha5SctctFiD7DzlDNtgJv73BW','010-8703-8609','사원','영업2팀','hj.woo36@esgroup.com','USER'),
(38,'B00037','구나연','$2a$10$YAQLbt3u7ymRq1y3opWkq.Tg5yUK6cZrsTaOFGjA0AsoC5KhU9v86','010-7867-8517','사원','마케팅팀','ny.koo37@esgroup.com','USER'),
(39,'B00038','신재윤','$2a$10$majmjcrap2QjrbRPn0L47uLnrkNIM6s/G3BuTlN1.uo3vRImDo9Cq','010-9371-9904','사원','인프라운영팀','jy.shin38@esgroup.com','USER'),
(40,'B00039','진가은','$2a$10$1Gm1DQApLdLpgKJ4s1yL..In8m3PvrEfdFIsCAeiDYG174NyWgptW','010-8316-6365','사원','고객지원팀','ge.jin39@esgroup.com','USER'),
(41,'B00040','민정우','$2a$10$uFFcP3BkSFRQ6D51wq1uPeGrt.LtW0t3f8s2cIfrzZ85QM1l8zzKi','010-9298-9855','사원','경영기획팀','jw.min40@esgroup.com','USER'),
(42,'B00041','류하린','$2a$10$bnenBGI5i24fuiPbQhPx/uFOHl7joM4xDcDx2k51IOFlv54zU2eaq','010-8341-6563','사원','인사팀','hr.ryu41@esgroup.com','USER'),
(43,'B00042','나도현','$2a$10$daNNHBC6gDB5/L/WBJWqku9l.TnAJ8uMSAjArGGRUQF0YrxYbWT8m','010-4277-9006','사원','재무회계팀','dh.na42@esgroup.com','USER'),
(44,'B00043','변서영','$2a$10$s1QT0e1kNmRv6tKkTwbtVuPKcrAb.56xiIXtSjiROAgx2Y9PAWXA.','010-1986-5327','사원','플랫폼개발팀','sy.byeon43@esgroup.com','USER'),
(45,'B00044','표준호','$2a$10$PswuQqvDKDoQKuDdNWjLLeqznDroWWR3uU/IY0WJp1tSrnolePU82','010-9418-5052','사원','플랫폼개발팀','jh.pyo44@esgroup.com','USER'),
(46,'B00045','탁지혜','$2a$10$FUBfZFuoe.M0cuTTeWFI/uMfIVrlF.XyyvnendBvjtn59VV8p9F1i','010-8880-1379','사원','서비스기획팀','jh.tak45@esgroup.com','USER'),
(47,'B00046','길성민','$2a$10$E0vsKYFkOXgq8BUzDNQtdOD7MdgbfAs/9tuHuLU5YRbZY3pc5bCWG','010-8138-2926','사원','영업2팀','sm.gil46@esgroup.com','USER'),
(48,'B00047','도수빈','$2a$10$O7XKc65zGyNzExAZLROHzePpO6eZu.WeKAaV3GlpdG/2KA7uZH2bS','010-8306-9882','사원','마케팅팀','sb.do47@esgroup.com','USER'),
(49,'B00048','염시현','$2a$10$fzhGZ66cXK5dg6Qa/CFzdecyfp7aPL0KpbwxiWiEvfctLXTv8PZ0m','010-5815-2599','사원','인프라운영팀','sh.yeom48@esgroup.com','USER'),
(50,'B00049','여지훈','$2a$10$O/buzbd7dh4g.Vss1YQ.qOQtkDdSW2q0UOIuun96mHz/EXcjA.nzO','010-8947-6091','사원','경영기획팀','jh.yeo49@esgroup.com','USER'),
(51,'B00050','선지민','$2a$10$FDIozzHa7PZbVUyvhwrQ2u6esI/xYiGt5AgCyw0B1.SbtVjS0JvMu','010-5555-3322','사원','플랫폼개발팀','jm.sun50@esgroup.com','USER'),
(52,'B00051','박시원','$2a$10$ePq7pcC1CaFzDZMP6490uuT5uxX/l8ig5WW269CjZnyRFFKyBg5Mm','010-1234-5678','대리','비서실','sw.park@esgroup.com','USER');
/*!40000 ALTER TABLE `employees` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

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
-- Dumping data for table `file_info`
--

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `file_info` WRITE;
/*!40000 ALTER TABLE `file_info` DISABLE KEYS */;
INSERT INTO `file_info` VALUES
(1,10,'이쁜이.png','20261211_101842_d7437279-a8fe-4579-86b1-106e55febd2a.png','C:/upload/20261211_101842_d7437279-a8fe-4579-86b1-106e55febd2a.png',2310395,'png'),
(2,11,'이쁜이.png','20261211_104910_33b2ed54-7773-4e9c-8914-7f17b9e12ae7.png','C:/upload/20261211_104910_33b2ed54-7773-4e9c-8914-7f17b9e12ae7.png',2310395,'png'),
(3,12,'이쁜이.png','20261211_105121_257ab723-8f53-40e7-b270-60b9a2dd7b39.png','C:/upload/20261211_105121_257ab723-8f53-40e7-b270-60b9a2dd7b39.png',2310395,'png'),
(4,13,'이쁜이.png','20261211_111144_5d354c19-bb4f-4822-9013-11ac13454d93.png','C:/upload/20261211_111144_5d354c19-bb4f-4822-9013-11ac13454d93.png',2310395,'png'),
(5,14,'몬스터.jpg','20261211_112629_c2df219e-0b85-41a4-9d95-4c782b6b2150.jpg','C:/upload/20261211_112629_c2df219e-0b85-41a4-9d95-4c782b6b2150.jpg',516950,'jpg'),
(6,15,'괴물.jpg','20261211_114532_1ec4b5ea-9764-45b9-8546-3c26852b7d4c.jpg','C:/upload/20261211_114532_1ec4b5ea-9764-45b9-8546-3c26852b7d4c.jpg',638484,'jpg'),
(7,16,'monster01.jpg','20261211_141620_03cdfc18-2a90-45dc-8b14-8c35e71573b5.jpg','C:/upload/20261211_141620_03cdfc18-2a90-45dc-8b14-8c35e71573b5.jpg',212032,'jpg'),
(8,16,'monster02.jpg','20261211_141620_824a5144-a0f0-450f-aece-17ad44c7f61f.jpg','C:/upload/20261211_141620_824a5144-a0f0-450f-aece-17ad44c7f61f.jpg',85294,'jpg'),
(9,16,'monster03.jpg','20261211_141620_c5e2493e-041e-46ec-bbed-c71c38c6aa0d.jpg','C:/upload/20261211_141620_c5e2493e-041e-46ec-bbed-c71c38c6aa0d.jpg',136704,'jpg'),
(10,17,'monster04.jpg','20261211_141756_f73d1804-7df4-4548-a479-87fa0cbfef27.jpg','C:/upload/20261211_141756_f73d1804-7df4-4548-a479-87fa0cbfef27.jpg',213454,'jpg'),
(11,18,'monster15.jpg','20261211_154504_1224cbc7-a32c-4b19-b00c-0ce617672a86.jpg','C:/upload/20261211_154504_1224cbc7-a32c-4b19-b00c-0ce617672a86.jpg',314596,'jpg');
/*!40000 ALTER TABLE `file_info` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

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
-- Dumping data for table `users`
--

SET @OLD_AUTOCOMMIT=@@AUTOCOMMIT, @@AUTOCOMMIT=0;
LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES
(1,'하루12','1234','010-5555-3334','wkdrnsdmstjd12@gmail.com'),
(2,'B101010(장은성)','1234','010-5555-3337','w1233@gmail.com'),
(3,'B101011(유지민)','1234','010-5555-3322','w1234@gmail.com'),
(4,'선지민','1234','010-5233-3337','jm.sun50@esgroup.com');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
COMMIT;
SET AUTOCOMMIT=@OLD_AUTOCOMMIT;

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

-- Dump completed on 2026-12-24 10:04:30
