package com.csu.campusloop.vo;

import java.util.List;

public class UserProfileVO {
    private Integer userId;
    private String username;
    private String realName;
    private String studentNo;
    private String college;
    private String campus;
    private String role;
    private Integer authStatus;
    private Integer creditScore;
    private String creditLevel;
    private List<String> topTags;

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }
    public String getCampus() { return campus; }
    public void setCampus(String campus) { this.campus = campus; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public Integer getAuthStatus() { return authStatus; }
    public void setAuthStatus(Integer authStatus) { this.authStatus = authStatus; }
    public Integer getCreditScore() { return creditScore; }
    public void setCreditScore(Integer creditScore) { this.creditScore = creditScore; }
    public String getCreditLevel() { return creditLevel; }
    public void setCreditLevel(String creditLevel) { this.creditLevel = creditLevel; }
    public List<String> getTopTags() { return topTags; }
    public void setTopTags(List<String> topTags) { this.topTags = topTags; }
}
