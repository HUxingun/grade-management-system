package com.example.gms.controller;

import com.example.gms.common.ApiResponse;
import com.example.gms.entity.Major;
import com.example.gms.security.RequireRole;
import com.example.gms.service.MajorService;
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
@RequestMapping("/api/majors")
public class MajorController {

    private final MajorService majorService;

    public MajorController(MajorService majorService) {
        this.majorService = majorService;
    }

    @GetMapping
    public ApiResponse<List<Major>> list() {
        return ApiResponse.ok(majorService.list());
    }

    @PostMapping
    @RequireRole("ADMIN")
    public ApiResponse<Major> create(@RequestBody Major major) {
        return ApiResponse.ok("新增成功", majorService.create(major));
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    public ApiResponse<Major> update(@PathVariable Long id, @RequestBody Major major) {
        return ApiResponse.ok("修改成功", majorService.update(id, major));
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        majorService.delete(id);
        return ApiResponse.ok("删除成功", null);
    }
}
