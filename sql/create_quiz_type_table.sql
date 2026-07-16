USE red;

CREATE TABLE IF NOT EXISTS quiz_type (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO quiz_type (id, name, description) VALUES (1, '毛泽东思想概论', '探索社会主义建设道路的理论成果');
INSERT INTO quiz_type (id, name, description) VALUES (2, '党的建设与红船精神', '中国共产党的基本理论与精神传承');
INSERT INTO quiz_type (id, name, description) VALUES (3, '长征精神与延安精神', '中国革命历史中的伟大精神');
