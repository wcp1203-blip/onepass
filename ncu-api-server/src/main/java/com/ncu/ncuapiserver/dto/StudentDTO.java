package com.ncu.ncuapiserver.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

/**
 * 📊 學生 DTO (資料傳輸物件)
 * 用於 API 請求和響應
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentDTO {
    
    @JsonProperty("id")
    private Long id;
    
    @JsonProperty("student_number")
    private String studentNumber;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("department")
    private String department;
    
    @JsonProperty("grade")
    private Integer grade;
    
    @JsonProperty("email")
    private String email;
    
    @JsonProperty("phone")
    private String phone;
    
    @JsonProperty("enrolled_courses")
    private String enrolledCourses;
    
    @JsonProperty("created_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonProperty("updated_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
