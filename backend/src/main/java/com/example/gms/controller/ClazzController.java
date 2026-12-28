package com.example.gms.controller;

import com.example.gms.common.ApiResponse;
import com.example.gms.entity.Clazz;
import com.example.gms.security.RequireRole;
import com.example.gms.service.ClazzService;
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
@RequestMapping("/api/classes")
public class ClazzController {

    private final ClazzService clazzService;

    public ClazzController(ClazzService clazzService) {
        this.clazzService = clazzService;
    }

    @GetMapping
    public ApiResponse<List<Clazz>> list(@RequestParam(required = false) Long majorId) {
        return ApiResponse.ok(clazzService.list(majorId));
    }

    @PostMapping
    @RequireRole("ADMIN")
    public ApiResponse<Clazz> create(@RequestBody Clazz clazz) {
        return ApiResponse.ok("新增成功", clazzService.create(clazz));
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    public ApiResponse<Clazz> update(@PathVariable Long id, @RequestBody Clazz clazz) {
        return ApiResponse.ok("修改成功", clazzService.update(id, clazz));
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        clazzService.delete(id);
        return ApiResponse.ok("删除成功", null);
    }
}
