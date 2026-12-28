package com.example.gms.controller;

import com.example.gms.common.ApiResponse;
import com.example.gms.dto.ChangePasswordRequest;
import com.example.gms.dto.LoginRequest;
import com.example.gms.dto.LoginResponse;
import com.example.gms.security.UserContext;
import com.example.gms.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok("登录成功", authService.login(request));
    }

    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me() {
        var user = UserContext.get();
        return ApiResponse.ok(Map.of(
                "userId", user.userId(),
                "username", user.username(),
                "realName", user.realName() == null ? "" : user.realName(),
                "role", user.role(),
                "refId", user.refId() == null ? 0 : user.refId()
        ));
    }

    @PutMapping("/password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(request);
        return ApiResponse.ok("密码修改成功", null);
    }
}
