package com.csu.campusloop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 登录入参（POST /api/auth/login）。
 */
public class LoginDTO {

    @NotBlank(message = "登录账号不能为空")
    @Size(min = 3, max = 30, message = "登录账号长度须为 3～30 位")
    private String username;

    @NotBlank(message = "登录密码不能为空")
    @Size(min = 6, max = 20, message = "登录密码长度须为 6～20 位")
    private String password;

    /** 可选：前端选中的角色标签（student / club / admin），权限以库中 user.role 为准 */
    private String role;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
