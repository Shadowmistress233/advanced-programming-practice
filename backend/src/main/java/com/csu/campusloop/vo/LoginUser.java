package com.csu.campusloop.vo;

import java.io.Serializable;

/**
 * 写入 HttpSession 的精简会话对象（严禁包含密码字段）。
 */
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;
    public static final String SESSION_KEY = "SESSION_LOGIN_USER";

    private Integer userId;
    private String username;
    private String realName;
    private String role;
    private String campus;
    private Integer authStatus;

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getCampus() { return campus; }
    public void setCampus(String campus) { this.campus = campus; }
    public Integer getAuthStatus() { return authStatus; }
    public void setAuthStatus(Integer authStatus) { this.authStatus = authStatus; }
}
