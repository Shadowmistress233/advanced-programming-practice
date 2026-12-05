package com.csu.campusloop.mapper;

import com.csu.campusloop.entity.User;
import com.csu.campusloop.vo.UserAuthStateVO;
import org.apache.ibatis.annotations.Param;

/**
 * 用户表 Mapper 接口。
 */
public interface UserMapper {

    User selectById(@Param("id") Integer id);

    User selectByIdForUpdate(@Param("id") Integer id);

    User selectByUsername(@Param("username") String username);

    UserAuthStateVO selectAuthStateById(@Param("id") Integer id);

    int insert(User user);

    int updateCreditScoreDelta(@Param("id") Integer id, @Param("delta") Integer delta);

    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);
}
