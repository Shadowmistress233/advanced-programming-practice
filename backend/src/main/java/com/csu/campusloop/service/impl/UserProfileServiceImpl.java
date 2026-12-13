package com.csu.campusloop.service.impl;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.dto.PasswordUpdateDTO;
import com.csu.campusloop.dto.ProfileUpdateDTO;
import com.csu.campusloop.entity.Review;
import com.csu.campusloop.entity.User;
import com.csu.campusloop.mapper.ReviewMapper;
import com.csu.campusloop.mapper.UserMapper;
import com.csu.campusloop.service.CreditService;
import com.csu.campusloop.service.UserProfileService;
import com.csu.campusloop.util.PasswordUtil;
import com.csu.campusloop.util.SensitiveWordUtil;
import com.csu.campusloop.vo.UserProfileVO;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserProfileServiceImpl implements UserProfileService {

    private static final Set<String> CAMPUSES = Set.of("本部", "新校区", "铁道", "湘雅");

    private final UserMapper userMapper;
    private final ReviewMapper reviewMapper;

    public UserProfileServiceImpl(UserMapper userMapper, ReviewMapper reviewMapper) {
        this.userMapper = userMapper;
        this.reviewMapper = reviewMapper;
    }

    @Override
    public UserProfileVO getProfile(Integer userId) {
        User user = requireUser(userMapper.selectById(userId));
        int score = user.getCreditScore() != null ? user.getCreditScore() : 100;

        UserProfileVO profile = new UserProfileVO();
        profile.setUserId(user.getId());
        profile.setUsername(user.getUsername());
        profile.setRealName(user.getRealName());
        profile.setStudentNo(maskStudentNo(user.getStudentNo()));
        profile.setCollege(user.getCollege());
        profile.setCampus(user.getCampus());
        profile.setRole(user.getRole());
        profile.setAuthStatus(user.getAuthStatus());
        profile.setCreditScore(score);
        profile.setCreditLevel(CreditService.resolveLevel(score));
        profile.setTopTags(topTags(userId));
        return profile;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserProfileVO updateProfile(Integer userId, ProfileUpdateDTO dto) {
        if (dto == null || (dto.getCampus() == null && dto.getCollege() == null)) {
            throw new BizException(ErrorCode.PARAM_ERROR);
        }
        String campus = null;
        if (dto.getCampus() != null) {
            campus = dto.getCampus().strip();
            if (!CAMPUSES.contains(campus)) {
                throw new BizException(ErrorCode.PARAM_ERROR);
            }
        }
        String college = null;
        if (dto.getCollege() != null) {
            college = dto.getCollege().strip();
            if (college.isBlank() || college.length() > 50 || SensitiveWordUtil.contains(college)) {
                throw new BizException(ErrorCode.PARAM_ERROR);
            }
        }

        userMapper.updateProfile(userId, campus, college);
        return getProfile(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePassword(Integer userId, PasswordUpdateDTO dto) {
        if (dto == null) {
            throw new BizException(ErrorCode.PARAM_ERROR);
        }
        String oldPassword = dto.getOldPassword();
        String newPassword = dto.getNewPassword();
        if (oldPassword == null || oldPassword.isBlank() || newPassword == null || newPassword.isBlank()
                || newPassword.length() < 6 || newPassword.length() > 20
                || !newPassword.equals(dto.getConfirmPassword())) {
            throw new BizException(ErrorCode.PARAM_ERROR);
        }

        User user = requireUser(userMapper.selectByIdForUpdate(userId));
        if (!PasswordUtil.matches(oldPassword, user.getPassword())) {
            throw new BizException(ErrorCode.OLD_PASSWORD_WRONG);
        }
        userMapper.updatePassword(userId, PasswordUtil.encode(newPassword));
    }

    private User requireUser(User user) {
        if (user == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return user;
    }

    private List<String> topTags(Integer userId) {
        Map<String, Long> counts = reviewMapper.selectByToUserId(userId).stream()
                .map(Review::getTags)
                .filter(Objects::nonNull)
                .flatMap(tags -> Arrays.stream(tags.split(",")))
                .map(String::strip)
                .filter(tag -> !tag.isEmpty())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(5)
                .map(Map.Entry::getKey)
                .toList();
    }

    private String maskStudentNo(String studentNo) {
        if (studentNo == null || studentNo.isEmpty()) {
            return studentNo;
        }
        if (studentNo.length() <= 6) {
            return "*".repeat(studentNo.length());
        }
        return studentNo.substring(0, 4) + "*".repeat(studentNo.length() - 6)
                + studentNo.substring(studentNo.length() - 2);
    }
}
