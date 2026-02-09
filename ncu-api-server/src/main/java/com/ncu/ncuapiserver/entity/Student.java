package com.ncu.ncuapiserver.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 📚 學生實體
 * 代表選課系統中的學生資訊
 * 使用 JPA 注解進行 ORM 映射
 */
@Entity
@Table(name = "students", indexes = {
    @Index(name = "idx_student_number", columnList = "student_number", unique = true),
    @Index(name = "idx_department", columnList = "department"),
    @Index(name = "idx_grade", columnList = "grade")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {
    
    /**
     * 學生 ID (主鍵，自動遞增)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 學號 (唯一約束)
     */
    @Column(name = "student_number", unique = true, nullable = false, length = 20)
    private String studentNumber;
    
    /**
     * 姓名
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    /**
     * 部門 / 系別 (例如: MIS, CS, EE)
     */
    @Column(name = "department", nullable = false, length = 50)
    private String department;
    
    /**
     * 年級 (1-4)
     */
    @Column(name = "grade", nullable = false)
    private Integer grade;
    
    /**
     * 郵箱
     */
    @Column(name = "email", length = 100)
    private String email;
    
    /**
     * 電話
     */
    @Column(name = "phone", length = 20)
    private String phone;
    
    /**
     * 課程列表 (格式: 逗號分隔的課程代碼)
     */
    @Column(name = "enrolled_courses", columnDefinition = "LONGTEXT")
    private String enrolledCourses;
    
    /**
     * 創建時間
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * 更新時間
     */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    /**
     * 自動設定創建時間
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    /**
     * 自動更新時間戳
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

