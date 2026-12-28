package com.example.gms.security;

/**
 * 当前登录用户信息，由 JWT 解析得到。
 */
public record LoginUser(Long userId, String username, String realName, String role, Long refId) {
}
