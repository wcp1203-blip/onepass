package com.ncu.ncuapiserver.repository;

import com.ncu.ncuapiserver.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 📦 學生數據倉庫 (JPA)
 * 使用 Spring Data JPA 進行數據庫操作
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    
    /**
     * 根據學號查詢學生
     */
    Optional<Student> findByStudentNumber(String studentNumber);
    
    /**
     * 根據部門查詢學生列表
     */
    List<Student> findByDepartment(String department);
    
    /**
     * 根據年級查詢學生列表
     */
    List<Student> findByGrade(Integer grade);
    
    /**
     * 檢查學號是否已存在
     */
    boolean existsByStudentNumber(String studentNumber);
    
    /**
     * 根據學號和部門查詢學生
     */
    @Query("SELECT s FROM Student s WHERE s.studentNumber = ?1 AND s.department = ?2")
    Optional<Student> findByStudentNumberAndDepartment(String studentNumber, String department);
    
    /**
     * 統計某部門的學生數量
     */
    long countByDepartment(String department);
    
    /**
     * 統計某年級的學生數量
     */
    long countByGrade(Integer grade);
}

