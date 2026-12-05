package com.csu.campusloop.service.impl;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.dto.LoginDTO;
import com.csu.campusloop.entity.User;
import com.csu.campusloop.mapper.UserMapper;
import com.csu.campusloop.service.AuthService;
import com.csu.campusloop.util.PasswordUtil;
import com.csu.campusloop.util.RedisHelper;
import com.csu.campusloop.util.RedisKey;
import com.csu.campusloop.vo.LoginVO;
import com.csu.campusloop.vo.UserAuthStateVO;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * 用户登录与实时权限状态服务实现：
 * 严格遵循“防爆破预检 → BCrypt 与角色校验 → 最后校验停用态（防封禁名单枚举）”顺序。
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Set<String> ALLOWED_ROLES = new HashSet<>(Arrays.asList("student", "club", "admin"));
    private static final int MAX_FAIL_COUNT = 5;
    private static final long FAIL_WINDOW_SECONDS = 15 * 60L;
    private static final long LOCK_SECONDS = 5 * 60L;

    private final UserMapper userMapper;
    private final RedisHelper redisHelper;

    public AuthServiceImpl(UserMapper userMapper, RedisHelper redisHelper) {
        this.userMapper = userMapper;
        this.redisHelper = redisHelper;
    }

    @Override
    public LoginVO authenticate(LoginDTO dto) {
        String username = dto.getUsername().trim();
        String requestedRole = dto.getRole() != null ? dto.getRole().trim() : "";
        if (!requestedRole.isEmpty() && !ALLOWED_ROLES.contains(requestedRole)) {
            throw new BizException(ErrorCode.PARAM_ERROR, "角色参数非法");
        }

        String failKey = RedisKey.loginFail(username);
        String failCountStr = redisHelper.get(failKey);
        if (failCountStr != null) {
            try {
                if (Integer.parseInt(failCountStr) >= MAX_FAIL_COUNT) {
                    throw new BizException(ErrorCode.LOGIN_FAILED, "登录失败次数过多，请 5 分钟后再试");
                }
            } catch (NumberFormatException ignored) {
                // 忽略异常脏值
            }
        }

        User user = userMapper.selectByUsername(username);
        if (user == null) {
            recordLoginFailure(failKey);
            throw new BizException(ErrorCode.LOGIN_FAILED);
        }

        boolean passwordOk = PasswordUtil.matches(dto.getPassword(), user.getPassword());
        boolean roleOk = requestedRole.isEmpty() || requestedRole.equals(user.getRole());
        if (!passwordOk || !roleOk) {
            recordLoginFailure(failKey);
            throw new BizException(ErrorCode.LOGIN_FAILED);
        }

        // 密码与角色均校验通过后，再校验停用态（不计入防爆破失败）
        if (!Integer.valueOf(1).equals(user.getStatus())) {
            throw new BizException(ErrorCode.ACCOUNT_DISABLED);
        }

        redisHelper.delete(failKey);

        LoginVO vo = new LoginVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        vo.setCampus(user.getCampus());
        vo.setCreditScore(user.getCreditScore());
        vo.setAuthStatus(user.getAuthStatus());
        vo.setRedirect(resolveRedirect(user.getRole()));
        return vo;
    }

    @Override
    public UserAuthStateVO getAuthState(Integer userId) {
        if (userId == null) {
            return null;
        }
        return userMapper.selectAuthStateById(userId);
    }

    private void recordLoginFailure(String failKey) {
        Long count = redisHelper.incrWithExpire(failKey, FAIL_WINDOW_SECONDS);
        if (count != null && count >= MAX_FAIL_COUNT) {
            redisHelper.expire(failKey, LOCK_SECONDS);
        }
    }

    private String resolveRedirect(String role) {
        if ("admin".equals(role)) {
            return "/admin/dashboard";
        }
        if ("club".equals(role)) {
            return "/club/donations";
        }
        return "/index";
    }
}
