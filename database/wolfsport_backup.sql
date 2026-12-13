CREATE DATABASE IF NOT EXISTS wolfsport CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE wolfsport;
-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: wolfsport
-- ------------------------------------------------------
-- Server version	8.0.46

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
-- Table structure for table `cart_items`
--

DROP TABLE IF EXISTS `cart_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cart_items` (
  `cart_item_id` bigint NOT NULL AUTO_INCREMENT,
  `cart_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `quantity` int NOT NULL DEFAULT '1',
  `added_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`cart_item_id`),
  UNIQUE KEY `uq_cart_product` (`cart_id`,`product_id`),
  KEY `fk_cart_items_products` (`product_id`),
  CONSTRAINT `fk_cart_items_carts` FOREIGN KEY (`cart_id`) REFERENCES `carts` (`cart_id`),
  CONSTRAINT `fk_cart_items_products` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`),
  CONSTRAINT `chk_cart_quantity` CHECK ((`quantity` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cart_items`
--

LOCK TABLES `cart_items` WRITE;
/*!40000 ALTER TABLE `cart_items` DISABLE KEYS */;
INSERT INTO `cart_items` VALUES (3,1,5,1,'2026-10-30 17:46:43'),(4,2,7,2,'2026-10-30 17:46:43'),(25,3,15,1,'2026-12-07 11:22:10');
/*!40000 ALTER TABLE `cart_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `carts`
--

DROP TABLE IF EXISTS `carts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `carts` (
  `cart_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`cart_id`),
  UNIQUE KEY `user_id` (`user_id`),
  CONSTRAINT `fk_carts_users` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `carts`
--

LOCK TABLES `carts` WRITE;
/*!40000 ALTER TABLE `carts` DISABLE KEYS */;
INSERT INTO `carts` VALUES (1,2,'2026-10-30 17:46:35','2026-10-30 17:46:35'),(2,3,'2026-10-30 17:46:35','2026-10-30 17:46:35'),(3,1,'2026-11-02 09:21:03','2026-11-02 09:21:03'),(4,6,'2026-11-03 19:08:11','2026-11-03 19:08:11'),(5,7,'2026-12-07 11:35:04','2026-12-07 11:35:04');
/*!40000 ALTER TABLE `carts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `categories`
--

DROP TABLE IF EXISTS `categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categories` (
  `category_id` bigint NOT NULL AUTO_INCREMENT,
  `category_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ACTIVE',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`category_id`),
  UNIQUE KEY `category_name` (`category_name`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categories`
--

LOCK TABLES `categories` WRITE;
/*!40000 ALTER TABLE `categories` DISABLE KEYS */;
INSERT INTO `categories` VALUES (1,'Bóng đá','Các sản phẩm phục vụ môn bóng đá','ACTIVE','2026-10-30 17:46:06'),(2,'Bóng rổ','Dụng cụ và phụ kiện bóng rổ','ACTIVE','2026-10-30 17:46:06'),(3,'Cầu lông','Vợt, cầu và phụ kiện cầu lông','ACTIVE','2026-10-30 17:46:06'),(4,'Dụng cụ tập gym','Tạ, thiết bị và dụng cụ tập gym','ACTIVE','2026-10-30 17:46:06'),(5,'Bóng chuyền','Dụng cụ phục vụ môn bóng chuyền','ACTIVE','2026-10-30 17:46:06'),(6,'pickleball','Dụng cụ phục vụ chơi Pickleball','ACTIVE','2026-11-03 20:09:24'),(7,'ĐÁ CẦU','Dụng cụ hỗ trợ môn đá cầu','ACTIVE','2026-11-24 06:24:15');
/*!40000 ALTER TABLE `categories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_items`
--

DROP TABLE IF EXISTS `order_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_items` (
  `order_item_id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `product_name` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `quantity` int NOT NULL,
  `unit_price` decimal(12,2) NOT NULL,
  `subtotal` decimal(12,2) NOT NULL,
  PRIMARY KEY (`order_item_id`),
  KEY `fk_order_items_orders` (`order_id`),
  KEY `fk_order_items_products` (`product_id`),
  CONSTRAINT `fk_order_items_orders` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`),
  CONSTRAINT `fk_order_items_products` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`),
  CONSTRAINT `chk_order_item_price` CHECK (((`unit_price` >= 0) and (`subtotal` >= 0))),
  CONSTRAINT `chk_order_item_quantity` CHECK ((`quantity` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_items`
--

LOCK TABLES `order_items` WRITE;
/*!40000 ALTER TABLE `order_items` DISABLE KEYS */;
INSERT INTO `order_items` VALUES (1,1,1,'Bóng đá Adidas',2,450000.00,900000.00),(2,1,5,'Vợt cầu lông Yonex',1,850000.00,850000.00),(3,2,7,'Tạ tay 5kg',2,250000.00,500000.00),(4,3,10,'Lưới bóng chuyền',1,700000.00,700000.00),(5,4,12,'strap tập',2,50000.00,100000.00),(6,4,7,'Tạ tay 5kg',1,250000.00,250000.00),(7,4,10,'Lưới bóng chuyền',3,700000.00,2100000.00),(8,5,9,'Bóng chuyền Mikasa',1,550000.00,550000.00),(9,6,12,'strap tập',1,50000.00,50000.00),(10,7,10,'Lưới bóng chuyền',5,700000.00,3500000.00),(11,8,12,'strap tập',1,50000.00,50000.00),(12,9,10,'Lưới bóng chuyền',1,700000.00,700000.00),(13,10,10,'Lưới bóng chuyền',1,700000.00,700000.00),(14,11,12,'strap tập',1,50000.00,50000.00),(15,12,9,'Bóng chuyền Mikasa',1,550000.00,550000.00),(16,13,15,'tạ 20kg',1,600000.00,600000.00),(17,13,7,'Tạ tay 5kg',1,250000.00,250000.00),(18,14,8,'Thảm yoga',1,200000.00,200000.00),(19,14,7,'Tạ tay 5kg',1,250000.00,250000.00);
/*!40000 ALTER TABLE `order_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `order_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `receiver_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `receiver_phone` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `shipping_address` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `total_amount` decimal(12,2) NOT NULL DEFAULT '0.00',
  `status` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PENDING',
  `note` text COLLATE utf8mb4_unicode_ci,
  `payment_method` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'COD',
  `payment_status` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'UNPAID',
  `payment_ref` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `paid_at` datetime DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`order_id`),
  KEY `fk_orders_users` (`user_id`),
  CONSTRAINT `fk_orders_users` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `chk_order_amount` CHECK ((`total_amount` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (1,2,'Nguyễn Văn An','0912345678','Hà Nội',1750000.00,'COMPLETED','Giao hàng giờ hành chính','COD','UNPAID',NULL,NULL,'2026-10-30 17:46:58','2026-11-03 17:48:29'),(2,3,'Trần Thị Bình','0987654321','Bắc Ninh',500000.00,'COMPLETED','Vui lòng gọi trước khi giao','COD','UNPAID',NULL,NULL,'2026-10-30 17:46:58','2026-11-07 16:41:17'),(3,6,'Trần Trung Anh','0833936348','12341',700000.00,'CANCELLED',NULL,'COD','UNPAID',NULL,NULL,'2026-11-07 16:18:06','2026-11-07 16:18:26'),(4,6,'Trần Trung Anh','0833936348','12341',2450000.00,'CANCELLED',NULL,'COD','UNPAID',NULL,NULL,'2026-11-07 16:19:44','2026-11-07 16:20:18'),(5,6,'Trần Trung Anh','0833936347','12341',550000.00,'PENDING',NULL,'COD','UNPAID',NULL,NULL,'2026-11-07 16:42:04','2026-11-07 16:42:04'),(6,6,'Trần Trung Anh','0833936347','12341',50000.00,'PENDING',NULL,'COD','UNPAID',NULL,NULL,'2026-11-12 09:50:41','2026-11-12 09:50:41'),(7,6,'Trần Trung Anh','0833936347','12341',3500000.00,'COMPLETED',NULL,'COD','UNPAID',NULL,NULL,'2026-11-12 09:51:28','2026-11-24 06:23:47'),(8,6,'Trần Trung Anh','0833936347','12341',50000.00,'CANCELLED',NULL,'COD','UNPAID',NULL,NULL,'2026-11-23 16:06:31','2026-11-24 06:21:41'),(9,6,'Trần Trung Anh','0833936347','12341',700000.00,'CANCELLED',NULL,'COD','UNPAID',NULL,NULL,'2026-11-23 17:19:48','2026-11-24 06:21:37'),(10,6,'Trần Trung Anh','0833936347','12341',700000.00,'CANCELLED',NULL,'COD','UNPAID',NULL,NULL,'2026-11-24 06:15:25','2026-11-24 06:21:33'),(11,1,'Nguyễn Hữu Phúc','0901234567','Ngã 5 Kiến An, Hải Phòng',50000.00,'COMPLETED','che tên giúp em','COD','UNPAID',NULL,NULL,'2026-12-07 11:03:33','2026-12-07 11:04:11'),(12,7,'Ngo Van Cong','03655522003','huh, Thái Nguyên',550000.00,'PENDING','kh','COD','UNPAID',NULL,NULL,'2026-12-07 11:35:46','2026-12-07 11:35:46'),(13,7,'Ngo Van Cong','03655522003','Ngã 5 Kiến An, An Giang',850000.00,'COMPLETED',NULL,'COD','PAID',NULL,'2026-12-13 17:07:09','2026-12-13 14:07:27','2026-12-13 17:07:08'),(14,7,'Ngo Van Cong','03655522003','Ngã 5 Kiến An, Cần Thơ',450000.00,'COMPLETED',NULL,'COD','PAID',NULL,'2026-12-13 14:08:39','2026-12-13 14:07:51','2026-12-13 14:08:38');
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `products`
--

DROP TABLE IF EXISTS `products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `products` (
  `product_id` bigint NOT NULL AUTO_INCREMENT,
  `category_id` bigint NOT NULL,
  `product_name` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `price` decimal(12,2) NOT NULL,
  `stock_quantity` int NOT NULL DEFAULT '0',
  `image_url` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ACTIVE',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`product_id`),
  KEY `fk_products_categories` (`category_id`),
  CONSTRAINT `fk_products_categories` FOREIGN KEY (`category_id`) REFERENCES `categories` (`category_id`),
  CONSTRAINT `chk_product_price` CHECK ((`price` >= 0)),
  CONSTRAINT `chk_product_stock` CHECK ((`stock_quantity` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=78 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `products`
--

LOCK TABLES `products` WRITE;
/*!40000 ALTER TABLE `products` DISABLE KEYS */;
INSERT INTO `products` VALUES (1,2,'Bóng đá Adidas','Bóng đá tập luyện Adidas',450000.00,500,'images/sp-77835bcf-a2c3-4c4a-bedd-a349bd1698c5.jpg','ACTIVE','2026-10-30 17:46:18','2026-12-13 17:44:12'),(5,3,'Vợt cầu lông Yonex','Vợt cầu lông cho người mới',850000.00,20,'images/vot-cau-long-yonex.jpg','ACTIVE','2026-10-30 17:46:18','2026-11-03 19:30:40'),(6,3,'Ống cầu lông','Ống cầu lông tập luyện',180000.00,60,'images/ong-cau-long-bao-sinh-pro.jpg','ACTIVE','2026-10-30 17:46:18','2026-11-03 19:31:59'),(7,4,'Tạ tay 5kg','Tạ tay bọc cao su',250000.00,38,'images/ta-tay-5kg.jpg','ACTIVE','2026-10-30 17:46:18','2026-12-13 14:07:51'),(8,4,'Thảm yoga','Thảm tập yoga chống trơn trượt',200000.00,34,'images/tham-yoga.jpg','ACTIVE','2026-10-30 17:46:18','2026-12-13 14:07:51'),(9,5,'Bóng chuyền Mikasa','Bóng chuyền đa năng',550000.00,23,'images/bong-chuyen-mikasa.jpg','ACTIVE','2026-10-30 17:46:18','2026-12-07 11:35:46'),(10,5,'Lưới bóng chuyền','Lưới bóng chuyền tập luyện',700000.00,10,'images/luoi-bong-chuyen.jpg','ACTIVE','2026-10-30 17:46:18','2026-11-24 06:21:37'),(12,4,'strap tập','',50000.00,90,'images/strap-tap.jpg','ACTIVE','2026-11-02 09:30:12','2026-12-13 17:41:58'),(15,4,'tạ 20kg','Tạ đẹp lắm',600000.00,4,'images/sp-6bb6d0fa-57ef-4739-9bde-e67043ff5679.jpg','ACTIVE','2026-12-07 10:44:19','2026-12-13 14:07:27'),(16,1,'bóng số 5','',250000.00,50,'images/sp-29b08d96-7e26-4227-9c97-9886078f6c0f.jpg','ACTIVE','2026-12-13 17:37:44','2026-12-13 17:37:44'),(17,3,'vợt cầu lông boshika','',500000.00,6,'images/sp-a530ff12-3750-478b-bbcb-087ff4c7534e.jpg','ACTIVE','2026-12-13 17:41:50','2026-12-13 17:41:50'),(18,1,'Bóng đá Adidas Starlancer số 5','Bóng khâu máy chuẩn số 5, độ nảy ổn định, phù hợp tập luyện và thi đấu phong trào.',420000.00,49,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(19,1,'Bóng đá Nike Premier League số 5','Bóng thi đấu cao cấp, bề mặt chống thấm, giữ form tốt sau nhiều trận.',780000.00,27,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(20,1,'Bóng đá Molten F5V3400 số 5','Bóng thi đấu chuẩn Molten, lớp da PU mềm, cảm giác bóng tốt.',650000.00,58,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(21,1,'Bóng đá Động Lực UHV 2.07 số 4','Bóng sân 7 người số 4, bền bỉ, giá dễ tiếp cận.',290000.00,14,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(22,1,'Giày đá bóng Nike Mercurial Vapor TF','Giày đinh TF cho sân cỏ nhân tạo, nhẹ và ôm chân, tăng tốc tốt.',1850000.00,17,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(23,1,'Giày đá bóng Adidas Predator Club TF','Giày sân cỏ nhân tạo, bề mặt tăng ma sát khi sút và chuyền bóng.',1250000.00,76,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(24,1,'Giày đá bóng Puma Future Play TF','Giày đá bóng ôm chân linh hoạt, đế TF bám sân tốt.',1050000.00,20,NULL,'INACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(25,1,'Giày đá bóng Mizuno Morelia Neo TF','Giày da mềm cao cấp, form chuẩn chân người Việt, êm và bền.',2350000.00,54,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(26,1,'Găng tay thủ môn Adidas Predator Training','Lòng găng latex bám bóng tốt, có xương bảo vệ ngón tay.',590000.00,82,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(27,1,'Ống bảo vệ ống đồng Nike Mercurial Lite','Mút bảo vệ nhẹ, ôm chân, giảm chấn khi va chạm.',220000.00,15,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(28,1,'Tất đá bóng chống trượt Kamito','Tất dày, đế có hạt chống trượt, thoáng khí và thấm mồ hôi.',90000.00,72,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(29,1,'Túi đựng giày đá bóng 2 ngăn','Túi vải chống nước, ngăn riêng cho giày và phụ kiện.',150000.00,35,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(30,2,'Bóng rổ Spalding TF-1000 số 7','Bóng da PU dùng trong nhà, độ bám tốt, chuẩn size 7.',720000.00,12,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(31,2,'Bóng rổ Molten GG7X số 7','Bóng thi đấu chuẩn quốc tế, 12 múi, nảy chính xác.',1350000.00,19,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(32,2,'Bóng rổ Wilson Evolution số 7','Bóng da composite cao cấp, cảm giác chạm mềm, bám tay.',1650000.00,0,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(33,2,'Bóng rổ Nike Elite Tournament số 6','Bóng số 6 cho nữ và thiếu niên, bề mặt bám tốt.',980000.00,63,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(34,2,'Giày bóng rổ Nike Zoom Freak','Đệm Zoom Air êm, hỗ trợ cổ chân, bám sàn tốt khi đổi hướng.',2450000.00,61,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(35,2,'Giày bóng rổ Adidas Harden Vol.7','Giày bóng rổ đệm Boost, ôm chân, phù hợp lối chơi tốc độ.',2150000.00,16,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(36,2,'Giày bóng rổ Under Armour Curry Flow','Đế liền không dây buộc nhẹ, bám sàn cực tốt.',2650000.00,38,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(37,2,'Bơm bóng kèm kim','Bơm tay nhỏ gọn, dùng được cho bóng rổ, bóng đá, bóng chuyền.',60000.00,19,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(38,2,'Băng bảo vệ đầu gối bóng rổ','Băng đàn hồi hỗ trợ khớp gối, thấm hút mồ hôi.',160000.00,78,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(39,2,'Ba lô bóng rổ có ngăn đựng bóng','Ba lô chống nước, ngăn riêng cho bóng và giày.',350000.00,62,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(40,2,'Bảng bóng rổ treo tường mini','Bảng mini kèm vành, lắp cửa phòng, phù hợp tập ném.',1200000.00,15,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(41,2,'Băng cổ tay thấm mồ hôi Nike (cặp)','Chất liệu cotton dày, thấm mồ hôi tốt, co giãn.',120000.00,80,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(42,3,'Vợt cầu lông Yonex Astrox 77','Vợt thiên công, khung carbon nhẹ, cho cú đập mạnh và chính xác.',2450000.00,23,'images/vot-cau-long-yonex.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(43,3,'Vợt cầu lông Yonex Nanoflare 270','Vợt nhẹ đầu, linh hoạt, phù hợp lối chơi phản tạt tốc độ.',1950000.00,36,'images/vot-cau-long-yonex.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(44,3,'Vợt cầu lông Lining Axforce 80','Vợt cân bằng giữa công và thủ, khung chắc, bền bỉ.',2150000.00,0,'images/vot-cau-long-yonex.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(45,3,'Vợt cầu lông Victor Thruster K 12','Vợt thiên công đầu nặng, hỗ trợ lực đập mạnh.',2250000.00,88,'images/vot-cau-long-yonex.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(46,3,'Vợt cầu lông Kawasaki Passion P8','Vợt phổ thông cho người mới tập, nhẹ và dễ điều khiển.',550000.00,88,'images/vot-cau-long-yonex.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(47,3,'Ống cầu lông Bảo Sinh Pro (12 quả)','Cầu lông vũ bay ổn định, độ bền cao khi tập luyện.',260000.00,82,'images/ong-cau-long-bao-sinh-pro.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(48,3,'Ống cầu lông Yonex AS-50 (12 quả)','Cầu lông thi đấu, lông ngỗng chọn lọc, bay chuẩn.',650000.00,15,'images/ong-cau-long-bao-sinh-pro.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(49,3,'Ống cầu lông Hải Yến S68 (12 quả)','Cầu lông tập luyện giá tốt, độ bền khá.',210000.00,81,'images/ong-cau-long-bao-sinh-pro.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(50,3,'Giày cầu lông Yonex Power Cushion 65','Đệm Power Cushion giảm chấn, đế bám sàn gỗ tốt.',2350000.00,82,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(51,3,'Quấn cán vợt Yonex AC102 (3 cuộn)','Quấn cán thấm mồ hôi, bám tay, dễ thay.',85000.00,58,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(52,3,'Túi vợt cầu lông 2 ngăn','Túi đựng 2 vợt kèm ngăn phụ kiện, chống nước.',450000.00,14,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(53,3,'Lưới cầu lông di động','Lưới kèm khung gấp gọn, lắp nhanh ở sân bãi.',1150000.00,36,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(54,4,'Tạ tay bọc cao su 5kg','Tạ tay bọc cao su chống trơn, bảo vệ sàn.',250000.00,13,'images/ta-tay-5kg.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(55,4,'Tạ tay bọc cao su 10kg','Tạ tay 10kg bọc cao su, tay cầm khía chống trượt.',480000.00,79,'images/ta-tay-5kg.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(56,4,'Tạ tay điều chỉnh 20kg (cặp)','Bộ tạ tay tháo lắp, dễ điều chỉnh mức tạ theo bài tập.',990000.00,0,'images/ta-tay-5kg.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(57,4,'Thảm tập yoga TPE 6mm','Thảm chống trượt hai mặt, dày 6mm, kèm túi đựng.',220000.00,25,'images/tham-yoga.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(58,4,'Thảm tập yoga cao su thiên nhiên 8mm','Thảm cao su thiên nhiên bám tốt, độ đàn hồi cao.',480000.00,45,'images/tham-yoga.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(59,4,'Thảm tập gym gấp gọn 10mm','Thảm gấp 4, dày 10mm, êm khớp khi tập sàn.',350000.00,61,'images/tham-yoga.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(60,4,'Dây kháng lực 5 mức (bộ)','Bộ 5 dây cao su tập toàn thân với nhiều mức lực kéo.',180000.00,26,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(61,4,'Dây nhảy tốc độ có bi','Dây nhảy lõi cáp thép, tay cầm chống trượt, xoay nhanh.',95000.00,77,NULL,'INACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(62,4,'Con lăn tập bụng 2 bánh','Con lăn hỗ trợ tập cơ bụng, có tay cầm mút êm.',160000.00,23,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(63,4,'Strap quấn cổ tay tập tạ','Dây hỗ trợ cổ tay khi nâng tạ nặng, giảm áp lực.',120000.00,81,'images/strap-tap.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(64,4,'Găng tay tập gym nửa ngón','Găng có đệm lòng bàn tay, thoáng khí, chống chai tay.',140000.00,47,'images/strap-tap.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(65,4,'Xà đơn gắn cửa','Xà đơn lắp khung cửa, không cần khoan, chịu lực tới 120kg.',390000.00,79,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(66,4,'Bình lắc protein 700ml','Bình có lò xo đánh tan bột, nắp kín chống tràn.',85000.00,31,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(67,4,'Ghế tập tạ đa năng','Ghế điều chỉnh nhiều góc, khung thép chắc chắn.',1850000.00,21,NULL,'ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(68,5,'Bóng chuyền Mikasa V200W','Bóng thi đấu chuẩn quốc tế, bề mặt bám tay, nảy ổn định.',1150000.00,82,'images/bong-chuyen-mikasa.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(69,5,'Bóng chuyền Mikasa MVA330','Bóng tập luyện và thi đấu phong trào, bền bỉ.',850000.00,81,'images/bong-chuyen-mikasa.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(70,5,'Bóng chuyền Molten V5M5000','Bóng thi đấu cao cấp, 18 múi, cảm giác chạm mềm.',1050000.00,89,'images/bong-chuyen-mikasa.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(71,5,'Bóng chuyền Động Lực UCV 2.0','Bóng tập luyện giá tốt, phù hợp trường học và câu lạc bộ.',320000.00,32,'images/bong-chuyen-mikasa.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(72,5,'Bóng chuyền bãi biển Mikasa VLS300','Bóng chuyên dụng cho bãi biển, chống nước, chịu nắng.',780000.00,55,'images/bong-chuyen-mikasa.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(73,5,'Lưới bóng chuyền thi đấu 9.5m','Lưới dài 9.5m, viền chắc, kèm dây căng.',700000.00,20,'images/luoi-bong-chuyen.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(74,5,'Lưới bóng chuyền tập luyện','Lưới nhẹ, dễ lắp đặt, phù hợp sân phong trào.',450000.00,78,'images/luoi-bong-chuyen.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:44:51'),(75,5,'Trụ bóng chuyền di động','Cặp trụ có bánh xe, điều chỉnh được độ cao lưới.',2200000.00,16,'images/sp-313cca38-09e4-4d47-ae02-88eec748f771.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:47:29'),(76,5,'Giày bóng chuyền Mizuno Wave Lightning','Đệm Wave giảm chấn khi nhảy, bám sàn tốt.',2100000.00,80,'images/sp-1475bca5-0da1-4597-98e4-9127bb3c4b6f.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:46:42'),(77,5,'Băng bảo vệ đầu gối bóng chuyền (cặp)','Đệm dày bảo vệ gối khi đỡ bóng và lăn.',190000.00,15,'images/sp-75c4f422-5dda-4f6e-939a-035af135a314.jpg','ACTIVE','2026-12-13 17:44:51','2026-12-13 17:46:23');
/*!40000 ALTER TABLE `products` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `user_id` bigint NOT NULL AUTO_INCREMENT,
  `full_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `address` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `role` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'CUSTOMER',
  `status` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ACTIVE',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'Admin Wolfsport','admin@wolfsport.com','$2a$10$ufx28x0R1C8R28ekxYmEZOWUidAHcKNOF3zzBsyryAgAkb32ZWVHW','0901234567','Hà Nội','ADMIN','ACTIVE','2026-10-30 17:45:41','2026-11-03 17:48:28'),(2,'Nguyễn Văn An','an@gmail.com','$2a$10$bvS4q3dCyI5Xgqro3iUhEOaEm0nTCBqW6LttbckmUlY6/BbBa/e..','0912345678','Hà Nội','CUSTOMER','ACTIVE','2026-10-30 17:45:41','2026-11-03 17:48:28'),(3,'Trần Thị Bình','binh@gmail.com','$2a$10$ynjtAuVi3ZI9guZznvP.4O3EHqihkmGx1QnW21o9uycnjOIg/HBcS','0987654321','Bắc Ninh','CUSTOMER','ACTIVE','2026-10-30 17:45:41','2026-11-03 17:48:28'),(5,'Khách hàng demo','customer@wolfsport.com','$2a$10$WWox/PQ4AGG/S2pkKZpssuuWJlI4ssaT470uBXei8v7/97aIyTUb.',NULL,NULL,'CUSTOMER','ACTIVE','2026-11-02 09:07:12','2026-11-02 09:07:12'),(6,'Trần Trung Anh','trungganhtran@gmail.com','$2a$10$vXl/LbZw9.W1eEBfhsAi2efSsr0C8zrhKXhz0dx8iHx62UBqugZpy','0833936347','12341','CUSTOMER','ACTIVE','2026-11-03 18:58:56','2026-11-03 18:58:56'),(7,'Ngo Van Cong','congngo@gmail.com','$2a$10$/lZWZHQF4kCLY6c.KtpgZ.E8G8mBHUkUCOhNXjz6ugwyhsJuNJrWu','03655522003',NULL,'CUSTOMER','ACTIVE','2026-12-07 09:58:50','2026-12-07 09:58:50');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-13 17:48:09
