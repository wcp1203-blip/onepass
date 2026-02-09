-- 📊 OnePass 選課系統 - MySQL 數據庫初始化腳本

-- 1. 創建數據庫
CREATE DATABASE IF NOT EXISTS ncu_onepass CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ncu_onepass;

-- 2. 創建學生表
CREATE TABLE IF NOT EXISTS students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '學生 ID',
    student_number VARCHAR(20) NOT NULL UNIQUE COMMENT '學號',
    name VARCHAR(100) NOT NULL COMMENT '姓名',
    department VARCHAR(50) NOT NULL COMMENT '部門/系別',
    grade INT NOT NULL COMMENT '年級 (1-4)',
    email VARCHAR(100) COMMENT '郵箱',
    phone VARCHAR(20) COMMENT '電話',
    enrolled_courses LONGTEXT COMMENT '選課列表 (逗號分隔)',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '創建時間',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    
    -- 索引優化查詢性能
    KEY idx_student_number (student_number),
    KEY idx_department (department),
    KEY idx_grade (grade),
    KEY idx_created_at (created_at),
    KEY idx_updated_at (updated_at)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='學生信息表';

-- 3. 插入示例數據 (可選)
INSERT INTO students (student_number, name, department, grade, email, phone, enrolled_courses) 
VALUES 
    ('1135220001', 'Kevin Chen', 'MIS', 2, 'kevin@ncu.edu.tw', '0912345678', 'CS101,CS201,CS301'),
    ('1135220002', 'Alice Wang', 'CS', 3, 'alice@ncu.edu.tw', '0987654321', 'CS401,CS501'),
    ('1135220003', 'Bob Lee', 'EE', 1, 'bob@ncu.edu.tw', '0912123456', 'EE101,EE102'),
    ('1135220004', 'Carol Liu', 'MIS', 4, 'carol@ncu.edu.tw', '0956789012', 'MIS401,MIS402,MIS403'),
    ('1135220005', 'David Ho', 'CS', 2, 'david@ncu.edu.tw', '0934567890', 'CS101,CS201')
ON DUPLICATE KEY UPDATE updated_at = CURRENT_TIMESTAMP;

-- 4. 驗證數據
SELECT COUNT(*) as total_students FROM students;
SELECT * FROM students LIMIT 5;

-- 5. 查詢統計
-- 按部門統計
SELECT department, COUNT(*) as count FROM students GROUP BY department;

-- 按年級統計
SELECT grade, COUNT(*) as count FROM students GROUP BY grade;
