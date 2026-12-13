package com.csu.campusloop.controller;

import com.csu.campusloop.aspect.OperLog;
import com.csu.campusloop.dto.PasswordUpdateDTO;
import com.csu.campusloop.dto.ProfileUpdateDTO;
import com.csu.campusloop.service.UserProfileService;
import com.csu.campusloop.util.PermissionUtil;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.Result;
import com.csu.campusloop.vo.UserProfileVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

@RestController
@RequestMapping("/api/users/me")
public class UserProfileController {

    private final UserProfileService userProfileService;

    public UserProfileController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @GetMapping
    public Result<UserProfileVO> getProfile(
            @SessionAttribute(name = LoginUser.SESSION_KEY, required = false) LoginUser current) {
        PermissionUtil.checkLoggedIn(current);
        return Result.ok(userProfileService.getProfile(current.getUserId()));
    }

    @OperLog(type = "USER_PROFILE_UPDATE", desc = "修改个人基本资料")
    @PostMapping("/profile")
    public Result<UserProfileVO> updateProfile(
            @SessionAttribute(name = LoginUser.SESSION_KEY, required = false) LoginUser current,
            @RequestBody ProfileUpdateDTO dto) {
        PermissionUtil.checkLoggedIn(current);
        synchronized (current) {
            UserProfileVO profile = userProfileService.updateProfile(current.getUserId(), dto);
            current.setCampus(profile.getCampus());
            return Result.ok(profile);
        }
    }

    @OperLog(type = "USER_PASSWORD_CHANGE", desc = "修改账户登录密码")
    @PostMapping("/password")
    public Result<Void> updatePassword(
            @SessionAttribute(name = LoginUser.SESSION_KEY, required = false) LoginUser current,
            @RequestBody PasswordUpdateDTO dto) {
        PermissionUtil.checkLoggedIn(current);
        userProfileService.updatePassword(current.getUserId(), dto);
        return Result.ok();
    }
}
