package com.csu.campusloop.service;

import com.csu.campusloop.dto.PasswordUpdateDTO;
import com.csu.campusloop.dto.ProfileUpdateDTO;
import com.csu.campusloop.vo.UserProfileVO;

public interface UserProfileService {

    UserProfileVO getProfile(Integer userId);

    UserProfileVO updateProfile(Integer userId, ProfileUpdateDTO dto);

    void updatePassword(Integer userId, PasswordUpdateDTO dto);
}
