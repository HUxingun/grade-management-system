package com.example.gms.controller;

import com.example.gms.common.ApiResponse;
import com.example.gms.entity.Course;
import com.example.gms.security.RequireRole;
import com.example.gms.service.CourseService;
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
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public ApiResponse<List<Course>> list() {
        return ApiResponse.ok(courseService.list());
    }

    @PostMapping
    @RequireRole("ADMIN")
    public ApiResponse<Course> create(@RequestBody Course course) {
        return ApiResponse.ok("新增成功", courseService.create(course));
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    public ApiResponse<Course> update(@PathVariable Long id, @RequestBody Course course) {
        return ApiResponse.ok("修改成功", courseService.update(id, course));
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return ApiResponse.ok("删除成功", null);
    }
}
