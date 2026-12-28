package com.example.gms.controller;

import com.example.gms.common.ApiResponse;
import com.example.gms.entity.Teacher;
import com.example.gms.security.RequireRole;
import com.example.gms.service.TeacherService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/teachers")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping
    @RequireRole({"ADMIN", "TEACHER"})
    public ApiResponse<List<Teacher>> list() {
        return ApiResponse.ok(teacherService.list());
    }

    @PostMapping
    @RequireRole("ADMIN")
    public ApiResponse<Teacher> create(@RequestBody Teacher teacher) {
        return ApiResponse.ok("新增教师成功，初始密码 123456", teacherService.create(teacher));
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    public ApiResponse<Teacher> update(@PathVariable Long id, @RequestBody Teacher teacher) {
        return ApiResponse.ok("修改成功", teacherService.update(id, teacher));
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        teacherService.delete(id);
        return ApiResponse.ok("删除成功", null);
    }
}
