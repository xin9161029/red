/*
 Navicat Premium Dump SQL

 Source Server         : zjx
 Source Server Type    : MySQL
 Source Server Version : 100432 (10.4.32-MariaDB)
 Source Host           : localhost:3306
 Source Schema         : red

 Target Server Type    : MySQL
 Target Server Version : 100432 (10.4.32-MariaDB)
 File Encoding         : 65001

 Date: 15/07/2026 19:25:33
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for answer_record
-- ----------------------------
DROP TABLE IF EXISTS `answer_record`;
CREATE TABLE `answer_record`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `question_id` int NOT NULL,
  `user_answer` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `is_correct` int NULL DEFAULT 0,
  `score` int NULL DEFAULT 0,
  `quiz_type` int NULL DEFAULT 1,
  `batch_id` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `create_time` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `question_id`(`question_id` ASC) USING BTREE,
  CONSTRAINT `answer_record_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `answer_record_ibfk_2` FOREIGN KEY (`question_id`) REFERENCES `question` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 97 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of answer_record
-- ----------------------------
INSERT INTO `answer_record` VALUES (57, 2, 12, 'B', 1, 10, 2, '1783946893051_2_2', '2026-07-13 20:48:13');
INSERT INTO `answer_record` VALUES (58, 2, 13, 'B', 1, 10, 2, '1783946893051_2_2', '2026-07-13 20:48:13');
INSERT INTO `answer_record` VALUES (59, 2, 14, 'BC', 0, 0, 2, '1783946893051_2_2', '2026-07-13 20:48:13');
INSERT INTO `answer_record` VALUES (60, 2, 15, 'B', 1, 10, 2, '1783946893051_2_2', '2026-07-13 20:48:13');
INSERT INTO `answer_record` VALUES (61, 2, 16, 'ABC', 0, 0, 2, '1783946893051_2_2', '2026-07-13 20:48:13');
INSERT INTO `answer_record` VALUES (62, 1, 17, 'A', 0, 0, 3, '1783946944830_1_3', '2026-07-13 20:49:04');
INSERT INTO `answer_record` VALUES (63, 1, 18, 'B', 1, 10, 3, '1783946944830_1_3', '2026-07-13 20:49:04');
INSERT INTO `answer_record` VALUES (64, 1, 19, 'ABC', 0, 0, 3, '1783946944830_1_3', '2026-07-13 20:49:04');
INSERT INTO `answer_record` VALUES (65, 1, 20, 'ABC', 0, 0, 3, '1783946944830_1_3', '2026-07-13 20:49:04');
INSERT INTO `answer_record` VALUES (66, 1, 21, 'B', 0, 0, 3, '1783946944830_1_3', '2026-07-13 20:49:04');
INSERT INTO `answer_record` VALUES (67, 1, 1, 'B', 1, 10, 1, '1783947265556_1_1', '2026-07-13 20:54:25');
INSERT INTO `answer_record` VALUES (68, 1, 2, 'B', 1, 10, 1, '1783947265556_1_1', '2026-07-13 20:54:25');
INSERT INTO `answer_record` VALUES (69, 1, 3, 'B', 1, 10, 1, '1783947265556_1_1', '2026-07-13 20:54:25');
INSERT INTO `answer_record` VALUES (70, 1, 4, 'C', 1, 10, 1, '1783947265556_1_1', '2026-07-13 20:54:25');
INSERT INTO `answer_record` VALUES (71, 1, 5, 'B', 1, 10, 1, '1783947265556_1_1', '2026-07-13 20:54:25');
INSERT INTO `answer_record` VALUES (72, 1, 7, 'B', 1, 10, 1, '1783947265556_1_1', '2026-07-13 20:54:25');
INSERT INTO `answer_record` VALUES (73, 1, 8, 'A', 1, 10, 1, '1783947265556_1_1', '2026-07-13 20:54:25');
INSERT INTO `answer_record` VALUES (74, 1, 9, 'A', 1, 10, 1, '1783947265556_1_1', '2026-07-13 20:54:25');
INSERT INTO `answer_record` VALUES (75, 1, 10, 'B', 1, 10, 1, '1783947265556_1_1', '2026-07-13 20:54:25');
INSERT INTO `answer_record` VALUES (76, 1, 11, 'C', 1, 10, 1, '1783947265556_1_1', '2026-07-13 20:54:25');
INSERT INTO `answer_record` VALUES (77, 1, 12, 'B', 1, 10, 2, '1783947288566_1_2', '2026-07-13 20:54:48');
INSERT INTO `answer_record` VALUES (78, 1, 13, 'C', 0, 0, 2, '1783947288566_1_2', '2026-07-13 20:54:48');
INSERT INTO `answer_record` VALUES (79, 1, 14, 'ABC', 0, 0, 2, '1783947288566_1_2', '2026-07-13 20:54:48');
INSERT INTO `answer_record` VALUES (80, 1, 15, 'B', 1, 10, 2, '1783947288566_1_2', '2026-07-13 20:54:48');
INSERT INTO `answer_record` VALUES (81, 1, 16, 'ABC', 0, 0, 2, '1783947288566_1_2', '2026-07-13 20:54:48');
INSERT INTO `answer_record` VALUES (82, 2, 17, 'A', 0, 0, 3, '1783949941650_2_3', '2026-07-13 21:39:01');
INSERT INTO `answer_record` VALUES (83, 2, 18, 'B', 1, 10, 3, '1783949941650_2_3', '2026-07-13 21:39:01');
INSERT INTO `answer_record` VALUES (84, 2, 19, 'ABC', 0, 0, 3, '1783949941650_2_3', '2026-07-13 21:39:01');
INSERT INTO `answer_record` VALUES (85, 2, 20, 'ABC', 0, 0, 3, '1783949941650_2_3', '2026-07-13 21:39:01');
INSERT INTO `answer_record` VALUES (86, 2, 21, 'B', 0, 0, 3, '1783949941650_2_3', '2026-07-13 21:39:01');
INSERT INTO `answer_record` VALUES (87, 2, 1, 'B', 1, 10, 1, '1784029175312_2_1', '2026-07-14 19:39:35');
INSERT INTO `answer_record` VALUES (88, 2, 2, 'B', 1, 10, 1, '1784029175312_2_1', '2026-07-14 19:39:35');
INSERT INTO `answer_record` VALUES (89, 2, 3, 'B', 1, 10, 1, '1784029175312_2_1', '2026-07-14 19:39:35');
INSERT INTO `answer_record` VALUES (90, 2, 4, 'C', 1, 10, 1, '1784029175312_2_1', '2026-07-14 19:39:35');
INSERT INTO `answer_record` VALUES (91, 2, 5, 'B', 1, 10, 1, '1784029175312_2_1', '2026-07-14 19:39:35');
INSERT INTO `answer_record` VALUES (92, 2, 7, 'B', 1, 10, 1, '1784029175312_2_1', '2026-07-14 19:39:35');
INSERT INTO `answer_record` VALUES (93, 2, 8, 'B', 0, 0, 1, '1784029175312_2_1', '2026-07-14 19:39:35');
INSERT INTO `answer_record` VALUES (94, 2, 9, 'C', 0, 0, 1, '1784029175312_2_1', '2026-07-14 19:39:35');
INSERT INTO `answer_record` VALUES (95, 2, 10, 'B', 1, 10, 1, '1784029175312_2_1', '2026-07-14 19:39:35');
INSERT INTO `answer_record` VALUES (96, 2, 11, 'C', 1, 10, 1, '1784029175312_2_1', '2026-07-14 19:39:35');

-- ----------------------------
-- Table structure for book
-- ----------------------------
DROP TABLE IF EXISTS `book`;
CREATE TABLE `book`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `author` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `price` decimal(10, 2) NOT NULL,
  `stock` int NULL DEFAULT 0,
  `sales` int NULL DEFAULT 0,
  `description` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `image` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `status` int NULL DEFAULT 1,
  `create_time` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of book
-- ----------------------------
INSERT INTO `book` VALUES (1, '红岩', '罗广斌、杨益言', 39.80, 48, 2, '《红岩》是一部经典的红色小说，讲述了重庆解放前夕地下党人的斗争故事。', 'bd1585f5-850f-4f19-ab39-0cccec6caf02.jpg', 1, '2026-07-05 20:43:11');
INSERT INTO `book` VALUES (10, '《红星照耀中国》（西行漫记）', '埃德加·斯诺', 22.80, 48, 2, '纪实报告文学，客观记录中国工农红军与苏区真实面貌，展现长征精神、革命理想。', '37669d0e-e259-4a62-ac1b-933a5f5127a8.jpg', 1, '2026-07-12 20:43:11');
INSERT INTO `book` VALUES (11, '《可爱的中国》', '方志敏', 23.00, 48, 2, '方志敏狱中散文，饱含家国情怀、民族气节，抒发对祖国未来的深情期盼。', '9c00ff67-81f1-4281-8303-a9461df0c8f5.jpg', 1, '2026-07-12 20:43:56');
INSERT INTO `book` VALUES (12, '《浴血荣光》', '金一南', 28.00, 50, 0, '聚焦党史军史关键人物与事件，解读奋斗历程、精神传承，厚重好读。', '1c3992eb-8eeb-4e82-b989-c7a94a13468d.jpg', 1, '2026-07-12 20:44:55');
INSERT INTO `book` VALUES (13, '《钢铁是怎样炼成的》', '奥斯特洛夫斯基', 25.00, 46, 4, '讲述保尔·柯察金成长，诠释坚韧不拔、无私奉献的革命精神与人生信念。', 'f103b9d1-d5f6-4a62-8cfc-a6fe6e7dddde.jpg', 1, '2026-07-12 20:47:01');
INSERT INTO `book` VALUES (14, '《抗日战争》', '王树增', 68.00, 47, 3, '全景式纪实军史，完整梳理 1937-1945 全民族抗战，记录国共战场、无数英雄人物，海量一手史料，文笔厚重纪实，还原民族浴血抗争全过程。', 'b248ef6a-e1f8-4350-9fa2-adbeee26573e.jpg', 1, '2026-07-12 20:49:21');

-- ----------------------------
-- Table structure for message
-- ----------------------------
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `content` text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `status` int NULL DEFAULT 0,
  `create_time` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `message_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of message
-- ----------------------------
INSERT INTO `message` VALUES (1, 2, '学习红色精神', 1, '2026-07-10 20:03:10');
INSERT INTO `message` VALUES (3, 2, '学习', 0, '2026-07-11 11:02:16');
INSERT INTO `message` VALUES (4, 2, '学习红色精神', 1, '2026-07-14 19:40:13');

-- ----------------------------
-- Table structure for news
-- ----------------------------
DROP TABLE IF EXISTS `news`;
CREATE TABLE `news`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `content` text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `author` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `image` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `status` int NULL DEFAULT 1,
  `view_count` int NULL DEFAULT 0,
  `images` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `create_time` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of news
-- ----------------------------
INSERT INTO `news` VALUES (5, '庆祝建党 105 周年大会在北京人民大会堂隆重举行', '7 月 1 日上午，庆祝中国共产党成立 105 周年大会在北京人民大会堂隆重举办，习近平总书记出席大会并发表重要讲话，为本次 “七一勋章” 获得者颁授党内最高荣誉勋章。总书记在讲话中全面回顾百余年党的奋斗征程，系统阐释中国共产党百年奋斗形成的独特优势，号召全体党员传承伟大建党精神，立足新时代勇担民族复兴使命。本次颁授的 “七一勋章” 获得者扎根基层、默默奉献，涵盖乡村振兴、工业建设、基层治理、科教攻坚等多个领域，是千万普通党员中的先进榜样。大会同步面向全国直播，各地机关、学校、企业组织党员群众集中收看，掀起学习党史、汲取奋进力量的热潮', '共产党员网宣传组', '4ca4277f-fff5-4985-a4bb-72ce15c229e4.jpg', 1, 24, '4ca4277f-fff5-4985-a4bb-72ce15c229e4.jpg', '2026-07-11 09:47:42');
INSERT INTO `news` VALUES (7, '“红色记忆・英烈丰碑” 长征主题全国首展于江西于都开幕', '为纪念红军长征胜利 90 周年，6 月 25 日，“红色记忆・英烈丰碑” 长征主题展陈全国首展在江西于都中央红军长征出发地纪念园正式开幕。本次展览聚焦长征路上牺牲的革命英烈，展出上千件珍贵革命文物、历史手稿、战地影像，通过实物陈列、场景复原、沉浸式光影影片三种形式，还原红军万里长征浴血奋战的壮阔历程，深度解读伟大长征精神的时代内涵。展览将沿长征途经多省巡回展出，面向青少年推出配套研学课程，组织中小学生实地参观、诵读英烈家书，让长征红色基因代代传承。', '红色文旅研究院', '43c8c989-0a8d-4340-8da4-788077851157.jpg', 1, 4, '43c8c989-0a8d-4340-8da4-788077851157.jpg,04a8a5b3-f468-47ab-a994-615df354ed87.jpg', '2026-07-11 10:55:43');
INSERT INTO `news` VALUES (8, '成都启动 2026 “青少年党史学习月” 行走思政课活动', '7 月 9 日，成都市关工委主办的 2026 年 “青少年党史学习月” 启动仪式在成都建川博物馆党史纪念馆举行，50 余名中小学生参与首场沉浸式行走思政课。活动邀请退休老党员、“五老” 宣讲员讲述雷锋生平事迹，结合党史知识竞答、红歌合唱、集体宣誓等互动环节，把厚重党史转化为青少年易于理解、乐于参与的实景课堂。活动覆盖全市中小学，整个七月将持续开展红色地标寻访、烈士陵园祭扫、红色故事征文等系列实践活动，引导青少年厚植爱国情怀。', '校园思政编辑部', 'c2cbc37a-bd7f-46f6-a34f-fee70c458e41.jpg', 1, 3, 'c2cbc37a-bd7f-46f6-a34f-fee70c458e41.jpg', '2026-07-11 10:57:12');
INSERT INTO `news` VALUES (9, '广州依托百年红色工运史打造沉浸式水上红色课堂', '2026 年是第三次全国劳动大会在广州召开 100 周年，广州市总工会深度挖掘本地红色工运历史，串联省港大罢工旧址、劳动大会旧址打造水上红色研学航线。游船航行途中同步开展流动思政讲解，配套发行收录 3000 余幅历史照片的《羊城百年工运图史》，组织大国工匠、一线职工登船分享奋斗故事，创新红色文化传播形式，激励广大职工传承工人阶级红色血脉，立足岗位实干奋进。', '羊城工运宣传组', '93ac9767-32af-4aaa-b533-c9d4ea12f306.jpg', 1, 4, '93ac9767-32af-4aaa-b533-c9d4ea12f306.jpg,ba9d4e06-0fc6-4ccf-804b-067dfbc76dbc.jpg', '2026-07-11 11:00:27');
INSERT INTO `news` VALUES (10, '传承井冈星火，赓续红色血脉 —— 井冈山革命文物专题展正式开展', '为纪念井冈山革命根据地创建 99 周年，7 月 12 日，井冈山革命文物专题展在井冈山革命博物馆正式开展。本次展览聚焦井冈山斗争时期革命先辈事迹，展出千余件枪支、书信、生活用品等红色文物，借助实物陈列、历史影像复原、情景情景剧演绎三种形式，再现工农红军扎根井冈山、开展武装斗争的艰苦岁月，深度诠释井冈山精神内核。展览后续将走进省内各大中小学巡展，配套红色宣讲、重走红军路研学活动，引导青少年感悟革命岁月，传承红色革命精神。', '红色文旅研究院', 'b0822031-7123-454c-ac11-4cf87248ee90.png', 1, 4, 'b0822031-7123-454c-ac11-4cf87248ee90.png,73945d34-f9b2-4580-a5b1-23ae36bef24f.png', '2026-07-13 19:10:30');
INSERT INTO `news` VALUES (11, '“铁血江淮河汉” 淮海战役红色史料展于徐州纪念馆启幕', '为缅怀淮海战役革命先烈，7 月 11 日，“铁血江淮河汉” 淮海战役红色史料全国巡展首站落地徐州淮海战役纪念馆。本次展览汇集数百份前线电报、战士日记、支前百姓遗物等珍贵史料，采用实物展区、沙盘场景还原、沉浸式历史短片三类展陈方式，完整重现淮海战役军民同心、决胜中原的壮阔史实，挖掘人民战争精神的时代价值。展览计划走遍苏鲁豫皖四省，面向青少年开设红色课堂，组织学生诵读支前家书、聆听老兵口述历史，让淮海战役红色记忆代代相传。', '红色文旅研究院', '668d4b97-e5fe-4f37-bd7a-4a213986a21c.png', 1, 7, '668d4b97-e5fe-4f37-bd7a-4a213986a21c.png', '2026-07-13 19:11:30');

-- ----------------------------
-- Table structure for news_comment
-- ----------------------------
DROP TABLE IF EXISTS `news_comment`;
CREATE TABLE `news_comment`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `news_id` int NOT NULL,
  `user_id` int NOT NULL,
  `username` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `content` text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `like_count` int NULL DEFAULT 0,
  `create_time` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `news_id`(`news_id` ASC) USING BTREE,
  CONSTRAINT `news_comment_ibfk_1` FOREIGN KEY (`news_id`) REFERENCES `news` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of news_comment
-- ----------------------------
INSERT INTO `news_comment` VALUES (1, 9, 2, '普通用户', '不错', 0, '2026-07-11 11:00:52');
INSERT INTO `news_comment` VALUES (2, 11, 2, '普通用户', '学习红色精神', 0, '2026-07-14 19:38:43');

-- ----------------------------
-- Table structure for orders
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `order_no` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `user_id` int NOT NULL,
  `book_id` int NOT NULL,
  `quantity` int NOT NULL,
  `total_price` decimal(10, 2) NOT NULL,
  `status` int NULL DEFAULT 0,
  `pay_method` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `create_time` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `order_no`(`order_no` ASC) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `book_id`(`book_id` ASC) USING BTREE,
  CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `orders_ibfk_2` FOREIGN KEY (`book_id`) REFERENCES `book` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of orders
-- ----------------------------
INSERT INTO `orders` VALUES (2, '5ca7036ef88844bdbecd', 2, 14, 1, 68.00, 1, NULL, '2026-07-12 20:57:16');
INSERT INTO `orders` VALUES (3, '65193b2b476d40149389', 2, 10, 1, 22.80, 1, NULL, '2026-07-12 21:38:18');
INSERT INTO `orders` VALUES (4, '179f0d1445e44b30acd1', 2, 1, 1, 39.80, 0, NULL, '2026-07-13 08:54:07');
INSERT INTO `orders` VALUES (5, 'd64750ba53544b36be22', 2, 1, 1, 39.80, 0, NULL, '2026-07-13 08:54:23');
INSERT INTO `orders` VALUES (6, 'b538a4b221474af99a53', 2, 13, 1, 25.00, 0, NULL, '2026-07-13 08:57:18');
INSERT INTO `orders` VALUES (7, '8475f1da611f4d98a660', 2, 13, 1, 25.00, 0, NULL, '2026-07-13 09:03:24');
INSERT INTO `orders` VALUES (8, 'fb991f0526044d728ee6', 2, 11, 1, 23.00, 0, 'wechat', '2026-07-13 09:25:23');
INSERT INTO `orders` VALUES (9, 'e0ffa47d2ae44fb18540', 2, 11, 1, 23.00, 0, 'alipay', '2026-07-13 09:25:48');
INSERT INTO `orders` VALUES (10, 'a7f49cd3a1904f93b7cf', 2, 10, 1, 22.80, 0, 'alipay', '2026-07-13 09:25:48');
INSERT INTO `orders` VALUES (11, '430f368cb06e46669956', 2, 14, 1, 68.00, 0, 'wechat', '2026-07-14 19:40:37');
INSERT INTO `orders` VALUES (12, '409ccbf8a5f346d3a391', 2, 14, 1, 68.00, 0, 'alipay', '2026-07-14 19:40:56');
INSERT INTO `orders` VALUES (13, '69c657b57f0c496cbd22', 2, 13, 1, 25.00, 1, 'alipay', '2026-07-14 19:40:56');
INSERT INTO `orders` VALUES (14, '1a1ec9929d724d82a5b1', 1, 13, 1, 25.00, 0, 'wechat', '2026-07-14 19:45:09');

-- ----------------------------
-- Table structure for question
-- ----------------------------
DROP TABLE IF EXISTS `question`;
CREATE TABLE `question`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `content` text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `option_a` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `option_b` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `option_c` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `option_d` varchar(500) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `answer` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `score` int NULL DEFAULT 10,
  `type` int NULL DEFAULT 1,
  `quiz_type` int NULL DEFAULT 1,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 22 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of question
-- ----------------------------
INSERT INTO `question` VALUES (1, '中国共产党成立于哪一年？', '1920年', '1921年', '1922年', '1923年', 'B', 10, 1, 1);
INSERT INTO `question` VALUES (2, '长征开始于哪一年？', '1933年', '1934年', '1935年', '1936年', 'B', 10, 1, 1);
INSERT INTO `question` VALUES (3, '新中国成立于哪一年？', '1948年', '1949年', '1950年', '1951年', 'B', 10, 1, 1);
INSERT INTO `question` VALUES (4, '\"生的伟大，死的光荣\"是毛主席为谁题词的？', '董存瑞', '黄继光', '刘胡兰', '邱少云', 'C', 10, 1, 1);
INSERT INTO `question` VALUES (5, '雷锋精神的核心是什么？', '艰苦奋斗', '助人为乐', '爱岗敬业', '无私奉献', 'B', 10, 1, 1);
INSERT INTO `question` VALUES (7, '成为党探索中国社会主义建设道路良好开端的文章，是毛泽东发表的：', '《论人民民主专政》', '《论十大关系》', '《纪念孙中山先生》', '《关于正确处理人民内部矛盾的问题》', 'B', 10, 1, 1);
INSERT INTO `question` VALUES (8, '《论十大关系》的前五条主要讨论经济问题，其中前三条讲重工业和轻工业、农业的关系，沿海工业和内地工业的关系，经济建设和国防建设的关系。这实际上明确提出了：', '中国的工业化道路问题', '中国的经济建设问题', '中国的工业发展问题', '工业发展的平衡问题', 'A', 10, 1, 1);
INSERT INTO `question` VALUES (9, '毛泽东系统论述社会主义社会矛盾理论的著作是：', '《关于正确处理人民内部矛盾的问题》', '《新民主主义论》', '《论十大关系》', '《中国社会各阶级的分析》', 'A', 10, 1, 1);
INSERT INTO `question` VALUES (10, '毛泽东在《关于正确处理人民内部矛盾的问题》的报告中指出，社会主义社会的基本矛盾是：', '人民内部的非对抗性的矛盾', '生产关系和生产力之间、上层建筑和经济基础之间的矛盾', '无产阶级和资产阶级之间、社会主义和资本主义之间的矛盾', '人民日益增长的物质文化需要同落后的社会生产之间的矛盾', 'B', 10, 1, 1);
INSERT INTO `question` VALUES (11, '毛泽东认为社会主义社会基本矛盾的特点是：', '相适应', '相矛盾', '又相适应又相矛盾', '不相适应又不相矛盾', 'C', 10, 1, 1);
INSERT INTO `question` VALUES (12, '中国共产党的根本宗旨是：', '实现共产主义', '全心全意为人民服务', '建设社会主义', '实现民族复兴', 'B', 10, 1, 2);
INSERT INTO `question` VALUES (13, '中国共产党的最高理想和最终目标是：', '实现社会主义现代化', '实现共产主义', '实现中华民族伟大复兴', '全面建设小康社会', 'B', 10, 1, 2);
INSERT INTO `question` VALUES (14, '以下哪些是中国共产党的优良作风？', '理论联系实际', '密切联系群众', '批评与自我批评', '以上都是', 'D', 10, 2, 2);
INSERT INTO `question` VALUES (15, '中国共产党成立的时间是：', '1921年7月1日', '1921年7月23日', '1922年7月1日', '1922年7月23日', 'B', 10, 1, 2);
INSERT INTO `question` VALUES (16, '以下哪些属于红船精神的内涵？', '开天辟地、敢为人先的首创精神', '坚定理想、百折不挠的奋斗精神', '立党为公、忠诚为民的奉献精神', '以上都是', 'D', 10, 2, 2);
INSERT INTO `question` VALUES (17, '长征精神的核心是：', '不怕牺牲、英勇战斗', '坚定信念、艰苦奋斗', '实事求是、独立自主', '团结互助、顾全大局', 'B', 10, 1, 3);
INSERT INTO `question` VALUES (18, '遵义会议召开的时间是：', '1934年1月', '1935年1月', '1936年1月', '1937年1月', 'B', 10, 1, 3);
INSERT INTO `question` VALUES (19, '以下哪些是长征中的重要事件？', '四渡赤水', '飞夺泸定桥', '爬雪山过草地', '以上都是', 'D', 10, 2, 3);
INSERT INTO `question` VALUES (20, '延安精神的主要内容包括：', '坚定正确的政治方向', '解放思想、实事求是的思想路线', '全心全意为人民服务的根本宗旨', '以上都是', 'D', 10, 2, 3);
INSERT INTO `question` VALUES (21, '抗日民族统一战线正式形成的标志是：', '西安事变的和平解决', '七七事变', '国共合作宣言的发表', '淞沪会战', 'C', 10, 1, 3);

-- ----------------------------
-- Table structure for story
-- ----------------------------
DROP TABLE IF EXISTS `story`;
CREATE TABLE `story`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `content` text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `hero_name` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `image` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `category` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `view_count` int NULL DEFAULT 0,
  `status` int NULL DEFAULT 0,
  `is_top` int NULL DEFAULT 0,
  `create_time` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of story
-- ----------------------------
INSERT INTO `story` VALUES (8, '烈火守纪律——邱少云', '1952年抗美援朝潜伏任务，邱少云与战友埋伏在敌军阵地前。敌人投放燃烧弹，大火蔓延到他身上。为不暴露整个潜伏队伍，他强忍火烧剧痛，纹丝不动，双手抠进泥土，直至壮烈牺牲。他用生命严守潜伏纪律，保障后续总攻顺利开展。', '邱少云', '邱少云.png', '', 0, 1, 0, '2026-07-11 09:21:49');
INSERT INTO `story` VALUES (9, '胸膛堵枪眼——黄继光', '上甘岭战役中，敌军地堡机枪死死压制我方冲锋，多名战士负伤。通讯员黄继光主动突击，先后摧毁两处外围火力点，自身多处中弹。面对持续扫射的主机枪口，他拼尽最后力气扑上去，用胸膛堵住枪口，敌军火力骤停，战友们顺势攻占高地，牺牲时年仅21岁。', '黄继光', '黄继光.png', '', 1, 1, 0, '2026-07-11 09:22:15');
INSERT INTO `story` VALUES (10, '扎根兰考治风沙——焦裕禄', '兰考常年遭受风沙、盐碱、内涝“三害”，百姓流离逃荒。焦裕禄调任县委书记后，不顾严重肝病，走遍全县村落，实地勘测风沙风口，带领群众栽种泡桐、开挖河道治理灾害。他把工资接济困难百姓，肝痛发作就用硬物顶住腹部坚持工作，最终积劳成疾病逝，用一生践行为民服务初心。', '焦裕禄', '焦裕禄.png', '', 1, 1, 0, '2026-07-11 09:22:52');
INSERT INTO `story` VALUES (11, '宁死不屈，英烈千秋——狼牙山五壮士', '抗日战争时期，八路军战士马宝玉、葛振林、宋学义、胡德林、胡福才五位勇士，为掩护大部队和当地群众安全转移，主动将侵华日军引上狼牙山绝境。他们凭借险要地形顽强阻击敌人，浴血奋战、奋勇杀敌，打退日军多次疯狂进攻。在子弹打光、退路断绝、身陷重围的绝境中，五壮士誓死不当俘虏，毅然砸毁枪支，高呼抗日口号，纵身跳下万丈悬崖。他们以决绝之举彰显民族气节，用青春热血守护家国山河，谱写了一曲气贯长虹的抗日壮歌。', '狼牙山五壮士', '狼牙山五壮士（幸存者）.png', '', 2, 1, 0, '2026-07-13 18:42:50');
INSERT INTO `story` VALUES (12, '铁肩担道，热血忠魂——李大钊', '中国共产主义先驱李大钊，是最早传播马克思主义的革命志士，毕生投身救国救民运动。后遭反动军阀逮捕入狱，敌人以高官厚禄百般利诱，又以严刑拷打残酷折磨，妄图让他背弃革命信仰、供出革命同志。李大钊大义凛然、初心不改，始终坚守革命气节，痛斥反动势力的丑恶行径，最终慷慨赴死、英勇就义，用生命践行了为民族解放奋斗终身的铮铮誓言。', '李大钊', '0c25a609-c79f-481c-b4b8-a6a7f409018d.png', '', 4, 1, 0, '2026-07-13 18:49:32');
INSERT INTO `story` VALUES (13, '冰魂铁骨，忠烈千秋——杨靖宇', '抗日民族英雄杨靖宇，担任东北抗日联军主要将领，常年坚守白山黑水抗击日寇。在极端严寒、弹尽粮绝的绝境中，日军多次派兵围剿，并用高官厚禄劝降，逼迫他放弃抗日斗争。杨靖宇孤身鏖战、誓死不降，以草根树皮、棉絮充饥，坚守阵地浴血杀敌，直至壮烈牺牲。他以钢铁般的意志坚守家国大义，用赤诚热血铸就不朽抗日丰碑。', '杨靖宇', '6a8a20f3-7dbc-4a34-a647-2d05f08901a4.png', '', 0, 1, 0, '2026-07-13 18:51:26');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `password` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `realname` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `phone` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `email` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `role` int NULL DEFAULT 0,
  `create_time` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', 'admin', '管理员', NULL, NULL, 1, '2026-07-05 11:53:21');
INSERT INTO `user` VALUES (2, 'user', 'user', '普通用户', NULL, NULL, 0, '2026-07-05 11:53:21');
INSERT INTO `user` VALUES (4, 'zjx', '123', 'z', '123456', '', 0, '2026-07-13 10:35:31');

SET FOREIGN_KEY_CHECKS = 1;
