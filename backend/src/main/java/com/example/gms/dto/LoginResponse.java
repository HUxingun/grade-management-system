package com.example.gms.dto;

public record LoginResponse(String token, Long userId, String username, String realName, String role, Long refId) {
}
