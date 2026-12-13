package com.csu.campusloop.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.CampusLoopObjectMapper;
import com.csu.campusloop.controller.UserProfileController;
import com.csu.campusloop.dto.PasswordUpdateDTO;
import com.csu.campusloop.dto.ProfileUpdateDTO;
import com.csu.campusloop.entity.Review;
import com.csu.campusloop.entity.User;
import com.csu.campusloop.mapper.ReviewMapper;
import com.csu.campusloop.mapper.UserMapper;
import com.csu.campusloop.util.PasswordUtil;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.UserAuthStateVO;
import com.csu.campusloop.vo.UserProfileVO;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.ParameterMapping;
import org.apache.ibatis.session.Configuration;
import org.junit.Before;
import org.junit.Test;

public class UserProfileServiceTest {

    private static final int USER_ID = 7;
    private static final String ORIGINAL_TEST_SECRET = "start-123";
    private static final String NEW_TEST_SECRET = "changed-456";

    private final CampusLoopObjectMapper objectMapper = new CampusLoopObjectMapper();
    private final InMemoryUserMapper users = new InMemoryUserMapper();
    private final UserProfileServiceImpl service = new UserProfileServiceImpl(users, new TestReviewMapper());

    @Before
    public void setUp() {
        users.user.setId(USER_ID);
        users.user.setCampus("本部");
        users.user.setCollege("原学院");
        users.user.setRole("student");
        users.user.setCreditScore(87);
        users.user.setStudentNo("2026123456");
        users.user.setRealName("测试用户");
        users.user.setAuthStatus(1);
        users.user.setStatus(1);
        users.user.setPassword(PasswordUtil.encode(ORIGINAL_TEST_SECRET));
    }

    @Test
    public void onlyUpdatesEditableFieldsAndSynchronizesSession() throws Exception {
        ProfileUpdateDTO dto = objectMapper.readValue("""
                {"campus":" 新校区 ", "college":" 计算机学院 ", "role":"admin", "creditScore":999,
                 "studentNo":"替换学号", "realName":"替换姓名", "authStatus":0, "status":0}
                """, ProfileUpdateDTO.class);
        LoginUser current = new LoginUser();
        current.setUserId(USER_ID);
        current.setCampus("本部");

        UserProfileVO profile = new UserProfileController(service).updateProfile(current, dto).getData();

        assertEquals("新校区", users.user.getCampus());
        assertEquals("计算机学院", users.user.getCollege());
        assertEquals("新校区", current.getCampus());
        assertEquals("新校区", profile.getCampus());
        assertEquals("计算机学院", profile.getCollege());
        assertEquals("student", profile.getRole());
        assertEquals(Integer.valueOf(87), profile.getCreditScore());
        assertEquals("测试用户", users.user.getRealName());
        assertEquals("2026123456", users.user.getStudentNo());
        assertEquals(Integer.valueOf(1), users.user.getAuthStatus());
        assertEquals(Integer.valueOf(1), users.user.getStatus());
        assertTrue(PasswordUtil.matches(ORIGINAL_TEST_SECRET, users.user.getPassword()));
    }

    @Test
    public void returnsCreditSummaryAndMaskedStudentNumberWithoutSecrets() throws Exception {
        UserProfileVO profile = service.getProfile(USER_ID);
        JsonNode json = objectMapper.valueToTree(profile);

        assertEquals("2026****56", json.path("studentNo").asText());
        assertEquals("信用良好", profile.getCreditLevel());
        assertEquals(List.of("C", "A", "B", "D", "E"), profile.getTopTags());
        json.fieldNames().forEachRemaining(name -> {
            String lower = name.toLowerCase(Locale.ROOT);
            assertFalse(lower.contains("password") || lower.contains("pwd"));
        });
        assertFalse(json.toString().contains(users.user.getPassword()));
    }

    @Test
    public void profileSqlWritesOnlyCampusAndCollegeForTheMatchingUser() throws Exception {
        Configuration configuration = new Configuration();
        String resource = "mapper/UserMapper.xml";
        try (InputStream xml = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(xml, configuration, resource, configuration.getSqlFragments()).parse();
        }
        BoundSql statement = configuration.getMappedStatement(UserMapper.class.getName() + ".updateProfile")
                .getBoundSql(Map.of("id", USER_ID, "campus", "铁道", "college", "计算机学院"));

        assertEquals("UPDATE `user` SET campus = ?, college = ? WHERE id = ?",
                statement.getSql().replaceAll("\\s+", " ").trim());
        assertEquals(List.of("campus", "college", "id"),
                statement.getParameterMappings().stream().map(ParameterMapping::getProperty).toList());
    }

    @Test
    public void allowsPartialProfileUpdateWithoutClearingOtherField() throws Exception {
        ProfileUpdateDTO dto = objectMapper.readValue("""
                {"college":" 软件与智能学院 ", "studentNo":"999999"}
                """, ProfileUpdateDTO.class);

        UserProfileVO profile = service.updateProfile(USER_ID, dto);
        assertEquals("本部", profile.getCampus());
        assertEquals("软件与智能学院", profile.getCollege());
        assertEquals("2026****56", profile.getStudentNo());
    }

    @Test
    public void rejectsInvalidProfileWithoutWriting() {
        assertInvalidProfile("校外", "计算机学院");
        assertInvalidProfile("本部", " ");
        assertInvalidProfile("本部", "学".repeat(51));
        assertInvalidProfile("本部", "代考");
        assertEquals("本部", users.user.getCampus());
        assertEquals("原学院", users.user.getCollege());
    }

    @Test
    public void missingProfileReturnsUnauthorized() {
        BizException ex = assertThrows(BizException.class, () -> service.getProfile(999));
        assertEquals(1002, ex.getErrorCode().getCode());
    }

    @Test
    public void wrongOriginalPasswordReturns2303AndPreservesHash() {
        String originalHash = users.user.getPassword();

        BizException ex = assertThrows(BizException.class,
                () -> changePassword("incorrect", NEW_TEST_SECRET, NEW_TEST_SECRET));

        assertEquals(2303, ex.getErrorCode().getCode());
        assertEquals(originalHash, users.user.getPassword());
    }

    @Test
    public void mismatchedConfirmationReturns1001AndPreservesHash() {
        String originalHash = users.user.getPassword();

        BizException ex = assertThrows(BizException.class,
                () -> changePassword(ORIGINAL_TEST_SECRET, NEW_TEST_SECRET, "different"));

        assertEquals(1001, ex.getErrorCode().getCode());
        assertEquals(originalHash, users.user.getPassword());
    }

    @Test
    public void replacesHashAndRejectsReuseOfOldCredentials() throws Exception {
        PasswordUpdateDTO dto = objectMapper.readValue("""
                {"oldPassword":"start-123", "newPassword":"changed-456", "confirmPassword":"changed-456"}
                """, PasswordUpdateDTO.class);
        service.updatePassword(USER_ID, dto);

        assertFalse(NEW_TEST_SECRET.equals(users.user.getPassword()));
        assertTrue(PasswordUtil.matches(NEW_TEST_SECRET, users.user.getPassword()));
        assertFalse(PasswordUtil.matches(ORIGINAL_TEST_SECRET, users.user.getPassword()));
        BizException ex = assertThrows(BizException.class, () -> service.updatePassword(USER_ID, dto));
        assertEquals(2303, ex.getErrorCode().getCode());
    }

    private void assertInvalidProfile(String campus, String college) {
        ProfileUpdateDTO dto = new ProfileUpdateDTO();
        dto.setCampus(campus);
        dto.setCollege(college);
        BizException ex = assertThrows(BizException.class, () -> service.updateProfile(USER_ID, dto));
        assertEquals(1001, ex.getErrorCode().getCode());
    }

    private void changePassword(String original, String replacement, String confirmation) {
        PasswordUpdateDTO dto = new PasswordUpdateDTO();
        dto.setOldPassword(original);
        dto.setNewPassword(replacement);
        dto.setConfirmPassword(confirmation);
        service.updatePassword(USER_ID, dto);
    }

    private static final class InMemoryUserMapper implements UserMapper {
        private final User user = new User();

        @Override
        public User selectById(Integer id) {
            return user.getId().equals(id) ? user : null;
        }

        @Override
        public User selectByIdForUpdate(Integer id) {
            return selectById(id);
        }

        @Override
        public int updateProfile(Integer id, String campus, String college) {
            User stored = selectById(id);
            if (campus != null) {
                stored.setCampus(campus);
            }
            if (college != null) {
                stored.setCollege(college);
            }
            return 1;
        }

        @Override
        public int updatePassword(Integer id, String hash) {
            selectById(id).setPassword(hash);
            return 1;
        }

        @Override
        public User selectByUsername(String username) { throw new UnsupportedOperationException(); }

        @Override
        public UserAuthStateVO selectAuthStateById(Integer id) { throw new UnsupportedOperationException(); }

        @Override
        public int insert(User user) { throw new UnsupportedOperationException(); }

        @Override
        public int updateCreditScoreDelta(Integer id, Integer delta) { throw new UnsupportedOperationException(); }
    }

    private static final class TestReviewMapper implements ReviewMapper {
        @Override
        public List<Review> selectByToUserId(Integer toUserId) {
            assertEquals(Integer.valueOf(USER_ID), toUserId);
            Review first = new Review();
            first.setTags("A, C, D, E, F, ");
            Review second = new Review();
            second.setTags("B, C, A");
            Review third = new Review();
            third.setTags("B, C");
            return List.of(first, second, third, new Review());
        }

        @Override
        public Review selectById(Integer id) { throw new UnsupportedOperationException(); }

        @Override
        public int insert(Review review) { throw new UnsupportedOperationException(); }
    }
}
