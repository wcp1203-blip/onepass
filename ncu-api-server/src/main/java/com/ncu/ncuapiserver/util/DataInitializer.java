package com.ncu.ncuapiserver.util;

import com.ncu.ncuapiserver.dto.StudentDTO;
import com.ncu.ncuapiserver.service.StudentService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 📝 數據初始化
 * 應用啟動時初始化示例學生數據
 */
@Component
public class DataInitializer implements CommandLineRunner {
    
    private final StudentService studentService;
    
    public DataInitializer(StudentService studentService) {
        this.studentService = studentService;
    }
    
    @Override
    public void run(String... args) throws Exception {
        // 檢查是否已有數據（避免重複插入）
        if (studentService.countStudents() == 0) {
            // 添加示例學生
            createSampleStudents();
        } else {
            System.out.println("✓ 數據庫已有 " + studentService.countStudents() + " 個學生記錄，跳過初始化");
        }
    }
    
    /**
     * 創建示例學生數據
     */
    private void createSampleStudents() {
        System.out.println("\n========== 📊 開始初始化示例數據 ==========\n");
        
        StudentDTO[] students = {
                StudentDTO.builder()
                        .studentNumber("1135220001")
                        .name("Kevin Chen")
                        .department("MIS")
                        .grade(2)
                        .email("kevin@ncu.edu.tw")
                        .phone("0912345678")
                        .enrolledCourses("CS101,CS201,CS301")
                        .build(),
                
                StudentDTO.builder()
                        .studentNumber("1135220002")
                        .name("Alice Wang")
                        .department("CS")
                        .grade(3)
                        .email("alice@ncu.edu.tw")
                        .phone("0987654321")
                        .enrolledCourses("CS401,CS501")
                        .build(),
                
                StudentDTO.builder()
                        .studentNumber("1135220003")
                        .name("Bob Lee")
                        .department("EE")
                        .grade(1)
                        .email("bob@ncu.edu.tw")
                        .phone("0912123456")
                        .enrolledCourses("EE101,EE102")
                        .build(),
                
                StudentDTO.builder()
                        .studentNumber("1135220004")
                        .name("Carol Liu")
                        .department("MIS")
                        .grade(4)
                        .email("carol@ncu.edu.tw")
                        .phone("0956789012")
                        .enrolledCourses("MIS401,MIS402,MIS403")
                        .build(),
                
                StudentDTO.builder()
                        .studentNumber("1135220005")
                        .name("David Ho")
                        .department("CS")
                        .grade(2)
                        .email("david@ncu.edu.tw")
                        .phone("0934567890")
                        .enrolledCourses("CS101,CS201")
                        .build()
        };
        
        for (StudentDTO student : students) {
            try {
                studentService.createStudent(student);
                System.out.println("✓ 已創建學生: " + student.getName() + " (" + student.getStudentNumber() + ")");
            } catch (Exception e) {
                System.err.println("✗ 創建學生失敗: " + student.getName() + " - " + e.getMessage());
            }
        }
        
        System.out.println("\n✅ 數據初始化完成！已創建 " + studentService.countStudents() + " 個學生記錄\n");
    }
}
