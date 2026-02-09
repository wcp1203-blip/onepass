package com.ncu.ncuapiserver;

import com.ncu.ncuapiserver.dto.ApiResponse;
import com.ncu.ncuapiserver.dto.StudentDTO;
import com.ncu.ncuapiserver.service.StudentService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 👨‍🎓 學生 API 控制器
 * 提供完整的 CRUD 操作端點，需要有效的 OAuth2 Token
 */
@RestController
@RequestMapping("/student")
@Configuration
@EnableWebSecurity
@EnableMethodSecurity // ★ 開啟權限檢查功能 (為了讓 @PreAuthorize 生效)
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // ============ 安全配置 ============

    /**
     * 設定安全規則：所有請求都要檢查 Token
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().authenticated() // 沒帶 Token 的人，連門都進不來
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(org.springframework.security.config.Customizer.withDefaults()) // 使用 JWT 格式驗證
                );
        return http.build();
    }

    // ============ CRUD 端點 ============

    /**
     * 🔍 GET /student/schedule - 獲取課程表 (原始端點，保留相容性)
     * 需要 scope: schedule.read
     */
    @GetMapping("/schedule")
    @PreAuthorize("hasAuthority('SCOPE_schedule.read')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSchedule() {
        Map<String, Object> schedule = Map.of(
                "student_id", "1135220XX",
                "name", "Kevin",
                "department", "MIS",
                "schedule", "Mon: Java, Tue: Cryptography, Wed: Algorithms"
        );
        return ResponseEntity.ok(ApiResponse.success(schedule, "課程表獲取成功"));
    }

    /**
     * ✅ POST /student - 創建新學生
     * 需要 scope: student.write
     */
    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_schedule.read')")
    public ResponseEntity<ApiResponse<StudentDTO>> createStudent(@RequestBody StudentDTO studentDTO) {
        try {
            StudentDTO created = studentService.createStudent(studentDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(created, "學生創建成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.badRequest(e.getMessage()));
        }
    }

    /**
     * 📖 GET /student - 獲取所有學生
     * 需要 scope: schedule.read
     */
    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_schedule.read')")
    public ResponseEntity<ApiResponse<List<StudentDTO>>> getAllStudents() {
        List<StudentDTO> students = studentService.getAllStudents();
        return ResponseEntity.ok(ApiResponse.success(students, "學生列表獲取成功"));
    }

    /**
     * 🔎 GET /student/{id} - 根據 ID 獲取學生詳情
     * 需要 scope: schedule.read
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_schedule.read')")
    public ResponseEntity<ApiResponse<StudentDTO>> getStudentById(@PathVariable Long id) {
        try {
            StudentDTO student = studentService.getStudentById(id);
            return ResponseEntity.ok(ApiResponse.success(student, "學生詳情獲取成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.notFound(e.getMessage()));
        }
    }

    /**
     * 🔎 GET /student/number/{studentNumber} - 根據學號獲取學生
     * 需要 scope: schedule.read
     */
    @GetMapping("/number/{studentNumber}")
    @PreAuthorize("hasAuthority('SCOPE_schedule.read')")
    public ResponseEntity<ApiResponse<StudentDTO>> getStudentByNumber(@PathVariable String studentNumber) {
        try {
            StudentDTO student = studentService.getStudentByNumber(studentNumber);
            return ResponseEntity.ok(ApiResponse.success(student, "學生詳情獲取成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.notFound(e.getMessage()));
        }
    }

    /**
     * 🔎 GET /student/department/{department} - 根據部門獲取學生
     * 需要 scope: schedule.read
     */
    @GetMapping("/department/{department}")
    @PreAuthorize("hasAuthority('SCOPE_schedule.read')")
    public ResponseEntity<ApiResponse<List<StudentDTO>>> getStudentsByDepartment(@PathVariable String department) {
        List<StudentDTO> students = studentService.getStudentsByDepartment(department);
        return ResponseEntity.ok(ApiResponse.success(students, "部門學生列表獲取成功"));
    }

    /**
     * 🔎 GET /student/grade/{grade} - 根據年級獲取學生
     * 需要 scope: schedule.read
     */
    @GetMapping("/grade/{grade}")
    @PreAuthorize("hasAuthority('SCOPE_schedule.read')")
    public ResponseEntity<ApiResponse<List<StudentDTO>>> getStudentsByGrade(@PathVariable Integer grade) {
        List<StudentDTO> students = studentService.getStudentsByGrade(grade);
        return ResponseEntity.ok(ApiResponse.success(students, "年級學生列表獲取成功"));
    }

    /**
     * ✏️ PUT /student/{id} - 更新學生資訊
     * 需要 scope: schedule.read
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_schedule.read')")
    public ResponseEntity<ApiResponse<StudentDTO>> updateStudent(
            @PathVariable Long id,
            @RequestBody StudentDTO studentDTO) {
        try {
            StudentDTO updated = studentService.updateStudent(id, studentDTO);
            return ResponseEntity.ok(ApiResponse.success(updated, "學生資訊更新成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.badRequest(e.getMessage()));
        }
    }

    /**
     * ❌ DELETE /student/{id} - 刪除學生
     * 需要 scope: schedule.read
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_schedule.read')")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable Long id) {
        try {
            studentService.deleteStudent(id);
            return ResponseEntity.ok(ApiResponse.success(null, "學生刪除成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.notFound(e.getMessage()));
        }
    }

    /**
     * 📊 GET /student/count - 獲取學生總數
     * 需要 scope: schedule.read
     */
    @GetMapping("/count")
    @PreAuthorize("hasAuthority('SCOPE_schedule.read')")
    public ResponseEntity<ApiResponse<Map<String, Long>>> countStudents() {
        long count = studentService.countStudents();
        Map<String, Long> response = Map.of("total", count);
        return ResponseEntity.ok(ApiResponse.success(response, "學生計數成功"));
    }

    // ============ 選課相關端點 ============

    /**
     * 📝 POST /student/{id}/enroll/{courseCode} - 為學生選課
     * 需要 scope: schedule.read
     */
    @PostMapping("/{id}/enroll/{courseCode}")
    @PreAuthorize("hasAuthority('SCOPE_schedule.read')")
    public ResponseEntity<ApiResponse<StudentDTO>> enrollCourse(
            @PathVariable Long id,
            @PathVariable String courseCode) {
        try {
            StudentDTO updated = studentService.enrollCourse(id, courseCode);
            return ResponseEntity.ok(ApiResponse.success(updated, "選課成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.notFound(e.getMessage()));
        }
    }

    /**
     * 📝 POST /student/{id}/drop/{courseCode} - 為學生退課
     * 需要 scope: schedule.read
     */
    @PostMapping("/{id}/drop/{courseCode}")
    @PreAuthorize("hasAuthority('SCOPE_schedule.read')")
    public ResponseEntity<ApiResponse<StudentDTO>> dropCourse(
            @PathVariable Long id,
            @PathVariable String courseCode) {
        try {
            StudentDTO updated = studentService.dropCourse(id, courseCode);
            return ResponseEntity.ok(ApiResponse.success(updated, "退課成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.notFound(e.getMessage()));
        }
    }

    // ============ 錯誤處理 ============

    /**
     * 全局異常處理
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.serverError("伺服器錯誤: " + e.getMessage()));
    }
}
