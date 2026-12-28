package com.example.gms.controller;

import com.example.gms.common.ApiResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 健康检查，用于验证服务与数据库连通性。
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> health() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("service", "grade-management-system");
        try {
            Integer value = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            result.put("database", "connected");
            result.put("check", value);
            result.put("studentCount", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM student", Long.class));
        } catch (Exception exception) {
            result.put("database", "disconnected");
            result.put("error", exception.getMessage());
            return ApiResponse.fail(500, "数据库连接失败");
        }
        return ApiResponse.ok(result);
    }
}
