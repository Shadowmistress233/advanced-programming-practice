package com.csu.campusloop.mapper;

import com.csu.campusloop.entity.Skill;
import com.csu.campusloop.vo.SkillVO;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 技能表 Mapper 接口。
 *
 * <p>模块 04 扩展方法：同类有效条数统计、大厅筛选分页（联表发布人信息）、
 * 关闭与重新启用、编辑（仅本人有效技能）。所有过滤参数一律 {@code #{}} 占位，排序固定不暴露给前端。
 */
public interface SkillMapper {

    Skill selectById(@Param("id") Integer id);

    int insert(Skill skill);

    int updateById(Skill skill);

    List<Skill> selectByUserId(@Param("userId") Integer userId);

    /**
     * 统计某用户某类型的有效技能条数（status = 1），用于“同类最多 3 条”上限校验。
     */
    int countActiveByUserAndType(@Param("userId") Integer userId, @Param("skillType") Integer skillType);

    /**
     * 技能大厅分页：仅有效记录，名称/期望内容模糊匹配 + 类型/熟练度等值过滤，固定按发布时间倒序。
     */
    List<SkillVO> selectPage(@Param("keyword") String keyword,
                             @Param("skillType") Integer skillType,
                             @Param("level") String level);

    /**
     * 关闭本人技能：status 1 -> 0，带归属与前置状态条件，防止越权关闭他人技能。
     */
    int closeByOwner(@Param("id") Integer id, @Param("userId") Integer userId);

    /**
     * 重新启用本人技能：status 0 -> 1（上限校验在 Service 内完成）。
     */
    int reopenByOwner(@Param("id") Integer id, @Param("userId") Integer userId);

    /**
     * 编辑本人有效技能：仅更新名称/熟练度/期望内容/说明，技能类型发布后不可改。
     */
    int updateActiveByOwner(Skill skill);
}