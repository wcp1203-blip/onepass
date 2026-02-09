package com.ncu.ncuapiserver.service;

import com.ncu.ncuapiserver.dto.StudentDTO;
import com.ncu.ncuapiserver.entity.Student;
import com.ncu.ncuapiserver.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 👨‍🎓 學生業務邏輯服務
 * 處理所有與學生相關的業務邏輯
 */
@Service
@Transactional
public class StudentService {
    
    private final StudentRepository studentRepository;
    
    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }
    
    /**
     * 創建新學生
     */
    public StudentDTO createStudent(StudentDTO dto) {
        // 檢查學號是否已存在
        if (studentRepository.existsByStudentNumber(dto.getStudentNumber())) {
            throw new IllegalArgumentException("學號已存在: " + dto.getStudentNumber());
        }
        
        Student student = Student.builder()
                .studentNumber(dto.getStudentNumber())
                .name(dto.getName())
                .department(dto.getDepartment())
                .grade(dto.getGrade())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .enrolledCourses(dto.getEnrolledCourses() != null ? dto.getEnrolledCourses() : "")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        Student saved = studentRepository.save(student);
        return convertToDTO(saved);
    }
    
    /**
     * 更新學生資訊
     */
    public StudentDTO updateStudent(Long id, StudentDTO dto) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("學生不存在: " + id));
        
        // 檢查學號是否已被其他學生使用
        if (!student.getStudentNumber().equals(dto.getStudentNumber()) 
                && studentRepository.existsByStudentNumber(dto.getStudentNumber())) {
            throw new IllegalArgumentException("學號已存在: " + dto.getStudentNumber());
        }
        
        student.setStudentNumber(dto.getStudentNumber());
        student.setName(dto.getName());
        student.setDepartment(dto.getDepartment());
        student.setGrade(dto.getGrade());
        student.setEmail(dto.getEmail());
        student.setPhone(dto.getPhone());
        if (dto.getEnrolledCourses() != null) {
            student.setEnrolledCourses(dto.getEnrolledCourses());
        }
        student.setUpdatedAt(LocalDateTime.now());
        
        Student updated = studentRepository.save(student);
        return convertToDTO(updated);
    }
    
    /**
     * 根據 ID 獲取學生
     */
    @Transactional(readOnly = true)
    public StudentDTO getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("學生不存在: " + id));
        return convertToDTO(student);
    }
    
    /**
     * 獲取所有學生
     */
    @Transactional(readOnly = true)
    public List<StudentDTO> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 根據部門獲取學生
     */
    @Transactional(readOnly = true)
    public List<StudentDTO> getStudentsByDepartment(String department) {
        return studentRepository.findByDepartment(department).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 根據年級獲取學生
     */
    @Transactional(readOnly = true)
    public List<StudentDTO> getStudentsByGrade(Integer grade) {
        return studentRepository.findByGrade(grade).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 根據學號獲取學生
     */
    @Transactional(readOnly = true)
    public StudentDTO getStudentByNumber(String studentNumber) {
        Student student = studentRepository.findByStudentNumber(studentNumber)
                .orElseThrow(() -> new IllegalArgumentException("學生不存在: " + studentNumber));
        return convertToDTO(student);
    }
    
    /**
     * 刪除學生
     */
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new IllegalArgumentException("學生不存在: " + id);
        }
        studentRepository.deleteById(id);
    }
    
    /**
     * 獲取學生總數
     */
    @Transactional(readOnly = true)
    public long countStudents() {
        return studentRepository.count();
    }
    
    /**
     * 統計某部門的學生數量
     */
    @Transactional(readOnly = true)
    public long countByDepartment(String department) {
        return studentRepository.countByDepartment(department);
    }
    
    /**
     * 統計某年級的學生數量
     */
    @Transactional(readOnly = true)
    public long countByGrade(Integer grade) {
        return studentRepository.countByGrade(grade);
    }
    
    /**
     * 為學生選課
     */
    public StudentDTO enrollCourse(Long id, String courseCode) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("學生不存在: " + id));
        
        String currentCourses = student.getEnrolledCourses() != null ? student.getEnrolledCourses() : "";
        
        if (!currentCourses.contains(courseCode)) {
            if (currentCourses.isEmpty()) {
                student.setEnrolledCourses(courseCode);
            } else {
                student.setEnrolledCourses(currentCourses + "," + courseCode);
            }
            student.setUpdatedAt(LocalDateTime.now());
        }
        
        Student updated = studentRepository.save(student);
        return convertToDTO(updated);
    }
    
    /**
     * 為學生退課
     */
    public StudentDTO dropCourse(Long id, String courseCode) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("學生不存在: " + id));
        
        String currentCourses = student.getEnrolledCourses() != null ? student.getEnrolledCourses() : "";
        
        if (currentCourses.contains(courseCode)) {
            String[] courses = currentCourses.split(",");
            String updatedCourses = java.util.Arrays.stream(courses)
                    .filter(c -> !c.equals(courseCode))
                    .collect(Collectors.joining(","));
            student.setEnrolledCourses(updatedCourses);
            student.setUpdatedAt(LocalDateTime.now());
        }
        
        Student updated = studentRepository.save(student);
        return convertToDTO(updated);
    }
    
    /**
     * Entity 轉換為 DTO
     */
    private StudentDTO convertToDTO(Student student) {
        return StudentDTO.builder()
                .id(student.getId())
                .studentNumber(student.getStudentNumber())
                .name(student.getName())
                .department(student.getDepartment())
                .grade(student.getGrade())
                .email(student.getEmail())
                .phone(student.getPhone())
                .enrolledCourses(student.getEnrolledCourses())
                .createdAt(student.getCreatedAt())
                .updatedAt(student.getUpdatedAt())
                .build();
    }
}

