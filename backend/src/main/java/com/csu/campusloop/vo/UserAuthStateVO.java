package com.csu.campusloop.vo;

/**
 * 拦截器实时复核用户状态投影对象（按主键仅查少量列）。
 */
public class UserAuthStateVO {

    private Integer id;
    private Integer status;
    private Integer authStatus;
    private String role;
    private Integer creditScore;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Integer getAuthStatus() { return authStatus; }
    public void setAuthStatus(Integer authStatus) { this.authStatus = authStatus; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public Integer getCreditScore() { return creditScore; }
    public void setCreditScore(Integer creditScore) { this.creditScore = creditScore; }
}
