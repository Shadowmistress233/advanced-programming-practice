package com.csu.campusloop.mapper;

import com.csu.campusloop.entity.Skill;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 技能表 Mapper 接口。
 */
public interface SkillMapper {

    Skill selectById(@Param("id") Integer id);

    int insert(Skill skill);

    int updateById(Skill skill);

    List<Skill> selectByUserId(@Param("userId") Integer userId);
}
