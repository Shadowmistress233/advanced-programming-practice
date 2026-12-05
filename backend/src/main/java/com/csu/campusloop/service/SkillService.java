package com.csu.campusloop.service;

import com.csu.campusloop.dto.SkillInviteDTO;
import com.csu.campusloop.dto.SkillQuery;
import com.csu.campusloop.dto.SkillSaveDTO;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.PageResult;
import com.csu.campusloop.vo.SkillDetailVO;
import com.csu.campusloop.vo.SkillInviteResultVO;
import com.csu.campusloop.vo.SkillStatusVO;
import com.csu.campusloop.vo.SkillVO;

/**
 * 技能交换服务（模块 04）：接口 #12 ~ #15。
 *
 * <p>边界：技能交换仅做“发布展示 + 双向互补识别 + 站内信邀约撮合”，
 * 不生成物品流转单、不占用物品锁、不进入线上核销与积分体系。
 */
public interface SkillService {

    /**
     * 发布 / 编辑 / 关闭（skillId 为空即新增，status=0 即关闭）。
     */
    SkillStatusVO save(SkillSaveDTO dto, LoginUser current);

    /**
     * 技能大厅：按名称、类型、熟练度筛选分页（公开）。
     */
    PageResult<SkillVO> page(SkillQuery query);

    /**
     * 详情：登录用户可见，含与当前用户的双向互补判定。
     */
    SkillDetailVO detail(Integer id, LoginUser current);

    /**
     * 互换邀约：不可邀约本人、不可邀约已关闭技能，成功写站内通知。
     */
    SkillInviteResultVO invite(Integer id, SkillInviteDTO dto, LoginUser current);
}