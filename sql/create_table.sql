USE red;

CREATE TABLE IF NOT EXISTS `user` (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    realname VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    role INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS news (
    id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    image VARCHAR(200),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS story (
    id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    hero_name VARCHAR(100),
    image VARCHAR(200),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS message (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    content TEXT NOT NULL,
    status INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES `user`(id)
);

CREATE TABLE IF NOT EXISTS book (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    author VARCHAR(100),
    price DECIMAL(10,2) NOT NULL,
    stock INT DEFAULT 0,
    description TEXT,
    image VARCHAR(200),
    status INT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS orders (
    id INT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(50) NOT NULL UNIQUE,
    user_id INT NOT NULL,
    book_id INT NOT NULL,
    quantity INT NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    status INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    FOREIGN KEY (book_id) REFERENCES book(id)
);

CREATE TABLE IF NOT EXISTS question (
    id INT PRIMARY KEY AUTO_INCREMENT,
    content TEXT NOT NULL,
    option_a VARCHAR(500),
    option_b VARCHAR(500),
    option_c VARCHAR(500),
    option_d VARCHAR(500),
    answer VARCHAR(10) NOT NULL,
    score INT DEFAULT 10
);

CREATE TABLE IF NOT EXISTS answer_record (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    question_id INT NOT NULL,
    user_answer VARCHAR(10),
    is_correct INT DEFAULT 0,
    score INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    FOREIGN KEY (question_id) REFERENCES question(id)
);

INSERT INTO `user` (username, password, realname, role) VALUES ('admin', 'admin', '管理员', 1);
INSERT INTO `user` (username, password, realname, role) VALUES ('user', 'user', '普通用户', 0);

INSERT INTO news (title, content, image) VALUES ('庆祝建党100周年', '热烈庆祝中国共产党成立100周年，传承红色基因，弘扬革命精神。', 'news1.jpg');
INSERT INTO news (title, content, image) VALUES ('红色旅游景点推荐', '推荐全国各地著名的红色旅游景点，让我们一起重温革命历史。', 'news2.jpg');

INSERT INTO story (title, content, hero_name, image) VALUES ('刘胡兰的故事', '刘胡兰是著名的革命烈士，年仅15岁就为革命事业献出了生命。毛主席为她题词："生的伟大，死的光荣。"', '刘胡兰', 'story1.jpg');
INSERT INTO story (title, content, hero_name, image) VALUES ('董存瑞舍身炸碉堡', '董存瑞在解放隆化的战斗中，手托炸药包炸毁敌人碉堡，以自己的生命为部队开辟了前进道路。', '董存瑞', 'story2.jpg');

INSERT INTO book (name, author, price, stock, description, image) VALUES ('红岩', '罗广斌、杨益言', 39.80, 100, '《红岩》是一部经典的红色小说，讲述了重庆解放前夕地下党人的斗争故事。', 'book1.jpg');
INSERT INTO book (name, author, price, stock, description, image) VALUES ('毛泽东选集', '毛泽东', 88.00, 50, '收录了毛泽东同志的重要著作，是学习毛泽东思想的重要资料。', 'book2.jpg');
INSERT INTO book (name, author, price, stock, description, image) VALUES ('雷锋日记', '雷锋', 25.00, 200, '记录了雷锋同志的日常生活和思想感悟，是学习雷锋精神的必读之书。', 'book3.jpg');

INSERT INTO question (content, option_a, option_b, option_c, option_d, answer, score) VALUES ('中国共产党成立于哪一年？', '1920年', '1921年', '1922年', '1923年', 'B', 10);
INSERT INTO question (content, option_a, option_b, option_c, option_d, answer, score) VALUES ('长征开始于哪一年？', '1933年', '1934年', '1935年', '1936年', 'B', 10);
INSERT INTO question (content, option_a, option_b, option_c, option_d, answer, score) VALUES ('新中国成立于哪一年？', '1948年', '1949年', '1950年', '1951年', 'B', 10);
INSERT INTO question (content, option_a, option_b, option_c, option_d, answer, score) VALUES ('"生的伟大，死的光荣"是毛主席为谁题词的？', '董存瑞', '黄继光', '刘胡兰', '邱少云', 'C', 10);
INSERT INTO question (content, option_a, option_b, option_c, option_d, answer, score) VALUES ('雷锋精神的核心是什么？', '艰苦奋斗', '助人为乐', '爱岗敬业', '无私奉献', 'B', 10);
