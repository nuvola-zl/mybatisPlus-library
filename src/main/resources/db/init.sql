-- =====================================================
-- 数据库初始化脚本
-- =====================================================
CREATE DATABASE IF NOT EXISTS library_mybatisplus
CHARACTER SET utf8mb4
COLLATE utf8mb4_general_ci;

USE library_mybatisplus;

-- 1. 图书表 book
CREATE TABLE book (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '书名',
    author VARCHAR(100) COMMENT '作者',
    publisher VARCHAR(100) COMMENT '出版社',
    price DECIMAL(10,2) COMMENT '价格',
    category VARCHAR(50) COMMENT '分类（计算机/文学等）',
    stock INT DEFAULT 1 COMMENT '库存数量',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书表';

-- 2. 读者表 reader
CREATE TABLE reader (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) COMMENT '电话',
    email VARCHAR(100) COMMENT '邮箱',
    register_date DATE NOT NULL COMMENT '注册日期',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='读者表';

-- 3. 借阅记录表 borrow_record
CREATE TABLE borrow_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    reader_id BIGINT COMMENT '读者ID',
    book_id BIGINT COMMENT '图书ID',
    borrow_date DATE NOT NULL COMMENT '借阅日期',
    due_date DATE NOT NULL COMMENT '应还日期',
    return_date DATE COMMENT '实际归还日期（NULL表示未归还）',
    status VARCHAR(20) DEFAULT 'BORROWED' COMMENT '状态：BORROWED, RETURNED, OVERDUE',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    FOREIGN KEY (reader_id) REFERENCES reader(id),
    FOREIGN KEY (book_id) REFERENCES book(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借阅记录表';

-- =====================================================
-- 初始化测试数据
-- =====================================================

-- 插入图书数据 (6本)
INSERT INTO book (title, author, publisher, price, category, stock, is_deleted, create_time, update_time) VALUES
('深入理解Java虚拟机', '周志明', '机械工业出版社', 89.00, '计算机', 5, 0, NOW(), NOW()),
('Python编程从入门到实践', 'Eric Matthes', '人民邮电出版社', 79.00, '计算机', 3, 0, NOW(), NOW()),
('三体：黑暗森林', '刘慈欣', '重庆出版社', 45.00, '科幻', 4, 0, NOW(), NOW()),
('活着', '余华', '作家出版社', 35.00, '文学', 6, 0, NOW(), NOW()),
('百年孤独', '加西亚·马尔克斯', '上海出版公司', 55.00, '文学', 2, 0, NOW(), NOW()),
('MySQL必知必会', 'Ben Forta', '人民邮电出版社', 49.00, '计算机', 0, 0, NOW(), NOW());

-- 插入读者数据 (6位)
INSERT INTO reader (name, phone, email, register_date, is_deleted, create_time, update_time) VALUES
('张三', '13800138001', 'zhangsan@example.com', '2024-01-10', 0, NOW(), NOW()),
('李四', '13800138002', 'lisi@example.com', '2024-02-15', 0, NOW(), NOW()),
('王芳', '13800138003', 'wangfang@example.com', '2024-03-20', 0, NOW(), NOW()),
('赵磊', '13800138004', 'zhaolei@example.com', '2024-04-25', 0, NOW(), NOW()),
('陈婷', '13800138005', 'chenting@example.com', '2024-05-30', 0, NOW(), NOW()),
('刘洋', '13800138006', 'liuyang@example.com', '2024-06-01', 0, NOW(), NOW());

-- 插入借阅记录数据 (14条，覆盖已归还、未归还、逾期等状态)
INSERT INTO borrow_record (reader_id, book_id, borrow_date, due_date, return_date, status, create_time, update_time) VALUES
-- 张三 (reader_id=1) 的借阅记录
(1, 1, '2024-10-01', '2024-10-15', '2024-10-14', 'RETURNED', NOW(), NOW()),
(1, 2, '2024-10-20', '2024-11-03', NULL, 'BORROWED', NOW(), NOW()),
(1, 3, '2024-09-01', '2024-09-15', '2024-09-10', 'RETURNED', NOW(), NOW()),
-- 李四 (reader_id=2) 的借阅记录
(2, 4, '2024-09-15', '2024-09-29', '2024-09-28', 'RETURNED', NOW(), NOW()),
(2, 5, '2024-10-25', '2024-11-08', NULL, 'BORROWED', NOW(), NOW()),
(2, 1, '2024-08-01', '2024-08-15', '2024-08-10', 'RETURNED', NOW(), NOW()),
-- 王芳 (reader_id=3) 的借阅记录（含逾期）
(3, 6, '2024-10-05', '2024-10-19', NULL, 'OVERDUE', NOW(), NOW()),
(3, 2, '2024-09-10', '2024-09-24', '2024-09-20', 'RETURNED', NOW(), NOW()),
(3, 3, '2024-10-15', '2024-10-29', NULL, 'BORROWED', NOW(), NOW()),
-- 赵磊 (reader_id=4) 的借阅记录
(4, 4, '2024-10-08', '2024-10-22', '2024-10-21', 'RETURNED', NOW(), NOW()),
(4, 5, '2024-09-20', '2024-10-04', '2024-10-03', 'RETURNED', NOW(), NOW()),
(4, 1, '2024-10-18', '2024-11-01', NULL, 'BORROWED', NOW(), NOW()),
-- 陈婷 (reader_id=5) 的借阅记录（含逾期）
(5, 2, '2024-09-25', '2024-10-09', NULL, 'OVERDUE', NOW(), NOW()),
(5, 3, '2024-10-12', '2024-10-26', '2024-10-25', 'RETURNED', NOW(), NOW());

-- 验证数据
SELECT '图书数量' AS Info, COUNT(*) FROM book;
SELECT '读者数量' AS Info, COUNT(*) FROM reader;
SELECT '借阅记录数量' AS Info, COUNT(*) FROM borrow_record;
SELECT '借阅记录状态统计' AS Info, status, COUNT(*) FROM borrow_record GROUP BY status;