DROP TABLE IF EXISTS `message`;
DROP TABLE IF EXISTS `news`;
DROP TABLE IF EXISTS `order`;
DROP TABLE IF EXISTS `user`;
DROP TABLE IF EXISTS `venue`;

CREATE TABLE `message` (
  `messageID` int NOT NULL AUTO_INCREMENT,
  `state` int DEFAULT NULL,
  `userID` varchar(25) NOT NULL,
  `content` varchar(5000) DEFAULT NULL,
  `time` datetime DEFAULT NULL,
  PRIMARY KEY (`messageID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `news` (
  `newsID` int NOT NULL AUTO_INCREMENT,
  `title` varchar(100) DEFAULT NULL,
  `content` varchar(5000) DEFAULT NULL,
  `time` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`newsID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `order` (
  `orderID` int NOT NULL AUTO_INCREMENT,
  `userID` varchar(25) NOT NULL,
  `venueID` int NOT NULL,
  `order_time` datetime DEFAULT NULL,
  `start_time` datetime DEFAULT NULL,
  `hours` int DEFAULT NULL,
  `state` int DEFAULT NULL,
  `total` int DEFAULT NULL,
  PRIMARY KEY (`orderID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `user` (
  `id` int NOT NULL AUTO_INCREMENT,
  `userID` varchar(255) NOT NULL,
  `password` varchar(255) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `isadmin` int NOT NULL,
  `user_name` varchar(255) DEFAULT NULL,
  `picture` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE `venue` (
  `venueID` int NOT NULL AUTO_INCREMENT,
  `description` varchar(1000) DEFAULT NULL,
  `price` int DEFAULT NULL,
  `picture` varchar(255) DEFAULT NULL,
  `venue_name` varchar(255) DEFAULT NULL,
  `address` varchar(255) DEFAULT NULL,
  `close_time` varchar(255) DEFAULT NULL,
  `open_time` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`venueID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO `user` (`id`, `userID`, `password`, `email`, `phone`, `isadmin`, `user_name`, `picture`) VALUES
(1, 'it_user', 'it_pass', 'it@example.com', '10000000000', 0, '集成测试用户', ''),
(2, 'admin', 'admin_pass', 'admin@example.com', '10000000000', 1, '管理员', '');

INSERT INTO `venue` (`venueID`, `description`, `price`, `picture`, `venue_name`, `address`, `close_time`, `open_time`) VALUES
(1, '集成测试场馆', 200, '', '场馆2', '上海市杨浦区', '20:00', '09:00'),
(2, '备用场馆', 350, '', '场馆3', '上海市浦东新区', '21:00', '08:00');

INSERT INTO `news` (`newsID`, `title`, `content`, `time`) VALUES
(1, '测试新闻', '用于真实数据库集成测试的新闻数据', '2026-04-20 09:00:00.000000');

INSERT INTO `message` (`messageID`, `state`, `userID`, `content`, `time`) VALUES
(1, 1, 'it_user', '待审核留言', '2026-04-20 10:00:00'),
(2, 2, 'it_user', '首页展示留言', '2026-04-20 11:00:00');

INSERT INTO `order` (`orderID`, `userID`, `venueID`, `order_time`, `start_time`, `hours`, `state`, `total`) VALUES
(1, 'it_user', 1, '2026-04-20 12:00:00', '2026-04-25 10:00:00', 2, 2, 400),
(2, 'it_user', 2, '2026-04-21 12:00:00', '2026-04-26 15:00:00', 1, 1, 350);
