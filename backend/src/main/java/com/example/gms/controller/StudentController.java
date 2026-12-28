package com.example.gms.controller;

import com.example.gms.common.ApiResponse;
import com.example.gms.common.PageResult;
import com.example.gms.entity.Student;
import com.example.gms.security.RequireRole;
import com.example.gms.service.StudentService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    @RequireRole({"ADMIN", "TEACHER"})
    public ApiResponse<PageResult<Student>> page(@RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) Long clazzId,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(studentService.page(keyword, clazzId, page, size));
    }

    @GetMapping("/by-class/{clazzId}")
    @RequireRole({"ADMIN", "TEACHER"})
    public ApiResponse<List<Student>> byClass(@PathVariable Long clazzId) {
        return ApiResponse.ok(studentService.listByClazz(clazzId));
    }

    @PostMapping
    @RequireRole("ADMIN")
    public ApiResponse<Student> create(@RequestBody Student student) {
        return ApiResponse.ok("新增学生成功，初始密码 123456", studentService.create(student));
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    public ApiResponse<Student> update(@PathVariable Long id, @RequestBody Student student) {
        return ApiResponse.ok("修改成功", studentService.update(id, student));
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return ApiResponse.ok("删除成功", null);
    }
}
