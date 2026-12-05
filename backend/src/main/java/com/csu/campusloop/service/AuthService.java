package com.csu.campusloop.service;

import com.csu.campusloop.dto.LoginDTO;
import com.csu.campusloop.vo.LoginVO;
import com.csu.campusloop.vo.UserAuthStateVO;

/**
 * 用户认证与权限状态查询服务（模块 01）。
 */
public interface AuthService {

    LoginVO authenticate(LoginDTO dto);

    UserAuthStateVO getAuthState(Integer userId);
}
