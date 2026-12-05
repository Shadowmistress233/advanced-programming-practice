package com.csu.campusloop.service.impl;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.dto.SkillInviteDTO;
import com.csu.campusloop.dto.SkillQuery;
import com.csu.campusloop.dto.SkillSaveDTO;
import com.csu.campusloop.entity.Notify;
import com.csu.campusloop.entity.Skill;
import com.csu.campusloop.entity.User;
import com.csu.campusloop.mapper.NotifyMapper;
import com.csu.campusloop.mapper.SkillMapper;
import com.csu.campusloop.mapper.UserMapper;
import com.csu.campusloop.service.SkillService;
import com.csu.campusloop.util.PermissionUtil;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.PageResult;
import com.csu.campusloop.vo.SkillDetailVO;
import com.csu.campusloop.vo.SkillInviteResultVO;
import com.csu.campusloop.vo.SkillStatusVO;
import com.csu.campusloop.vo.SkillVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 技能交换服务实现（模块 04）。
 *
 * <p>关键规则：同类有效技能最多 3 条（落在 Service 而非数据库约束，因为“有效”是业务状态）；
 * {@code skill_type} 发布后不可改；已关闭技能不可见、不可邀约；互补判定只做技能名交集，保证可解释。
 *
 * <p><b>已登记的偏离（待模块 10 协调）</b>：邀约通知直接写 {@code notify} 表（NotifyMapper），
 * 未走 {@code NotifyService.send}。原因是后者的实现内部 try/catch 吞掉异常，无法满足
 * 《03-05》四（四）4/6“邀约通知写失败必须抛 5001 并回滚”的强一致要求；
 * 待模块 10 提供“不吞异常”的 {@code sendStrict} 后，本类应改为单向调用该接口。
 */
@Service
public class SkillServiceImpl implements SkillService {

    private static final Logger log = LoggerFactory.getLogger(SkillServiceImpl.class);

    private static final int TYPE_OFFER = 1;
    private static final int TYPE_NEED = 2;
    private static final int STATUS_ACTIVE = 1;
    private static final int STATUS_CLOSED = 0;
    private static final int MAX_ACTIVE_PER_TYPE = 3;
    private static final Set<String> VALID_LEVELS = new HashSet<>(List.of("入门", "熟练", "精通"));
    private static final String NOTIFY_TYPE_SYSTEM = "system";

    private final SkillMapper skillMapper;
    private final UserMapper userMapper;
    private final NotifyMapper notifyMapper;

    public SkillServiceImpl(SkillMapper skillMapper, UserMapper userMapper, NotifyMapper notifyMapper) {
        this.skillMapper = skillMapper;
        this.userMapper = userMapper;
        this.notifyMapper = notifyMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SkillStatusVO save(SkillSaveDTO dto, LoginUser current) {
        PermissionUtil.checkAuthenticatedStudent(current);
        Integer userId = current.getUserId();
        Integer targetStatus = dto.getStatus();
        if (targetStatus != null && targetStatus != STATUS_ACTIVE && targetStatus != STATUS_CLOSED) {
            throw new BizException(ErrorCode.PARAM_ERROR, "status 仅支持 1 有效 或 0 关闭");
        }
        boolean closing = Integer.valueOf(STATUS_CLOSED).equals(targetStatus);

        if (dto.getSkillId() != null) {
            Skill exist = skillMapper.selectById(dto.getSkillId());
            if (exist == null) {
                throw new BizException(ErrorCode.INVALID_STATE, "该技能不存在或已被关闭");
            }
            PermissionUtil.checkOwner(userId, exist.getUserId());

            // 关闭：只要求 ID，条件更新保证“本人 + 当前有效”
            if (closing) {
                if (Integer.valueOf(STATUS_CLOSED).equals(exist.getStatus())) {
                    return new SkillStatusVO(exist.getId(), STATUS_CLOSED);
                }
                if (skillMapper.closeByOwner(dto.getSkillId(), userId) != 1) {
                    throw new BizException(ErrorCode.INVALID_STATE, "技能状态已变化，请刷新后重试");
                }
                return new SkillStatusVO(dto.getSkillId(), STATUS_CLOSED);
            }

            // 编辑：技能类型发布后不可改（否则可绕过同类 3 条上限）
            if (dto.getSkillType() != null && !dto.getSkillType().equals(exist.getSkillType())) {
                throw new BizException(ErrorCode.INVALID_STATE, "技能类型发布后不可修改");
            }
            validateEditableFields(dto);
            // 已关闭技能只有显式传 status=1 才允许重新启用；重新启用需重新校验同类 3 条上限
            if (Integer.valueOf(STATUS_CLOSED).equals(exist.getStatus())) {
                if (!Integer.valueOf(STATUS_ACTIVE).equals(targetStatus)) {
                    throw new BizException(ErrorCode.INVALID_STATE, "该技能已关闭，如需编辑请先重新启用");
                }
                checkActiveLimit(userId, exist.getSkillType());
                if (skillMapper.reopenByOwner(dto.getSkillId(), userId) != 1) {
                    throw new BizException(ErrorCode.INVALID_STATE, "技能状态已变化，请刷新后重试");
                }
            }
            Skill edit = new Skill();
            edit.setId(dto.getSkillId());
            edit.setUserId(userId);
            edit.setSkillName(dto.getSkillName().trim());
            edit.setLevel(trimToNull(dto.getLevel()));
            edit.setExpectSkill(trimToNull(dto.getExpectSkill()));
            edit.setDescription(trimToNull(dto.getDescription()));
            if (skillMapper.updateActiveByOwner(edit) != 1) {
                throw new BizException(ErrorCode.INVALID_STATE, "技能状态已变化，请刷新后重试");
            }
            return new SkillStatusVO(dto.getSkillId(), STATUS_ACTIVE);
        }

        // 新增
        validateNewSkill(dto);
        checkActiveLimit(userId, dto.getSkillType());
        Skill entity = new Skill();
        entity.setUserId(userId);
        entity.setSkillName(dto.getSkillName().trim());
        entity.setSkillType(dto.getSkillType());
        entity.setLevel(trimToNull(dto.getLevel()));
        entity.setExpectSkill(trimToNull(dto.getExpectSkill()));
        entity.setDescription(trimToNull(dto.getDescription()));
        entity.setStatus(STATUS_ACTIVE);
        skillMapper.insert(entity);
        return new SkillStatusVO(entity.getId(), STATUS_ACTIVE);
    }

    @Override
    public PageResult<SkillVO> page(SkillQuery query) {
        Integer skillType = query.getSkillType();
        if (skillType != null && skillType != TYPE_OFFER && skillType != TYPE_NEED) {
            throw new BizException(ErrorCode.PARAM_ERROR, "技能类型仅支持 1 我能提供 或 2 我需要");
        }
        String level = trimToNull(query.getLevel());
        if (level != null && !VALID_LEVELS.contains(level)) {
            throw new BizException(ErrorCode.PARAM_ERROR, "熟练度仅支持：入门/熟练/精通");
        }
        String keyword = escapeLike(trimToNull(query.getKeyword()));

        PageHelper.startPage(query.getNormalizedPage(), query.getNormalizedPageSize());
        List<SkillVO> list = skillMapper.selectPage(keyword, skillType, level);
        PageInfo<SkillVO> pageInfo = new PageInfo<>(list);
        for (SkillVO vo : list) {
            vo.setSkillTypeText(typeText(vo.getSkillType()));
        }
        return PageResult.from(pageInfo, list);
    }

    @Override
    public SkillDetailVO detail(Integer id, LoginUser current) {
        PermissionUtil.checkLoggedIn(current);
        Skill skill = skillMapper.selectById(id);
        if (skill == null || !Integer.valueOf(STATUS_ACTIVE).equals(skill.getStatus())) {
            throw new BizException(ErrorCode.INVALID_STATE, "该技能已关闭或不存在");
        }

        SkillDetailVO vo = new SkillDetailVO();
        vo.setSkillId(skill.getId());
        vo.setUserId(skill.getUserId());
        vo.setSkillName(skill.getSkillName());
        vo.setSkillType(skill.getSkillType());
        vo.setSkillTypeText(typeText(skill.getSkillType()));
        vo.setLevel(skill.getLevel());
        vo.setExpectSkill(skill.getExpectSkill());
        vo.setDescription(skill.getDescription());
        vo.setStatus(skill.getStatus());
        vo.setCreateTime(skill.getCreateTime());

        User publisher = userMapper.selectById(skill.getUserId());
        if (publisher != null) {
            vo.setPublisherName(displayName(publisher));
            vo.setPublisherCollege(publisher.getCollege());
            int score = publisher.getCreditScore() != null ? publisher.getCreditScore() : 100;
            vo.setPublisherCreditScore(score);
            vo.setPublisherCreditLevel(creditLevel(score));
        }

        boolean owner = current.getUserId().equals(skill.getUserId());
        vo.setOwner(owner);
        if (!owner) {
            fillComplementary(vo, current.getUserId(), skill.getUserId());
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SkillInviteResultVO invite(Integer id, SkillInviteDTO dto, LoginUser current) {
        PermissionUtil.checkAuthenticatedStudent(current);
        Skill skill = skillMapper.selectById(id);
        // 先查存在与状态，再判本人，避免通过错误码差异探测他人技能状态
        if (skill == null || !Integer.valueOf(STATUS_ACTIVE).equals(skill.getStatus())) {
            throw new BizException(ErrorCode.INVALID_STATE, "该技能已关闭或不存在");
        }
        if (current.getUserId().equals(skill.getUserId())) {
            throw new BizException(ErrorCode.CANNOT_INVITE_SELF);
        }

        String message = trimToNull(dto.getMessage());
        if (message == null) {
            message = "对你的技能「" + skill.getSkillName() + "」很感兴趣，想和你互换。";
        }
        try {
            Notify notify = new Notify();
            notify.setUserId(skill.getUserId());
            notify.setTitle("收到技能互换邀约");
            notify.setContent("「" + realNameOf(current) + "」对你的技能「" + skill.getSkillName()
                    + "」发起了互换邀约。留言：" + message);
            notify.setNotifyType(NOTIFY_TYPE_SYSTEM);
            notify.setIsRead(0);
            notifyMapper.insert(notify);
        } catch (RuntimeException ex) {
            // 邀约的唯一产出就是通知，通知未落库即视为邀约失败（与订单通知“可丢”策略相反）
            log.warn("Skill invite notify insert failed, skillId={}: {}", id, ex.getMessage());
            throw new BizException(ErrorCode.SYSTEM_ERROR, "站内通知写入失败，邀约未发送，请稍后重试");
        }
        return new SkillInviteResultVO(true);
    }

    /**
     * 双向互补判定：当前用户“我需要”∩ 发布者“我能提供”，以及当前用户“我能提供”∩ 发布者“我需要”。
     * 比较前先去空格、全角转半角、忽略大小写；命中的技能名取发布者侧原始写法作为展示依据。
     */
    private void fillComplementary(SkillDetailVO vo, Integer currentUserId, Integer publisherId) {
        Map<String, String> myProvides = activeSkillNames(currentUserId, TYPE_OFFER);
        Map<String, String> myNeeds = activeSkillNames(currentUserId, TYPE_NEED);
        Map<String, String> publisherProvides = activeSkillNames(publisherId, TYPE_OFFER);
        Map<String, String> publisherNeeds = activeSkillNames(publisherId, TYPE_NEED);

        ComplementaryMatch match = matchComplementary(myProvides, myNeeds, publisherProvides, publisherNeeds);
        vo.setMatchTags(match.matchTags);
        vo.setComplementary(match.complementary);
        vo.setHighlyComplementary(match.highlyComplementary);
    }

    /**
     * 互补判定的纯函数实现（包内可见，便于单测固定口径）：
     * <ul>
     *   <li>{@code complementary} = 双向命中（我需要的对方能提供 <b>且</b> 对方需要的我能提供），
     *       对齐《03-05》四（四）3，也是 [UI-11]“高度互补”角标的唯一判据；</li>
     *   <li>{@code highlyComplementary} = 任一方向命中，对齐 04-01 提示词第 3 条，仅作“有互换空间”弱提示。</li>
     * </ul>
     */
    static ComplementaryMatch matchComplementary(Map<String, String> myProvides, Map<String, String> myNeeds,
                                                 Map<String, String> publisherProvides,
                                                 Map<String, String> publisherNeeds) {
        Set<String> hitTags = new LinkedHashSet<>();
        boolean publisherProvidesWhatINeed = collectHits(myNeeds, publisherProvides, hitTags);
        boolean iProvideWhatPublisherNeeds = collectHits(publisherNeeds, myProvides, hitTags);
        return new ComplementaryMatch(
                publisherProvidesWhatINeed && iProvideWhatPublisherNeeds,
                publisherProvidesWhatINeed || iProvideWhatPublisherNeeds,
                new ArrayList<>(hitTags));
    }

    /**
     * 互补判定结果（含命中技能名，保证页面角标可解释）。
     */
    static final class ComplementaryMatch {
        private final boolean complementary;
        private final boolean highlyComplementary;
        private final List<String> matchTags;

        ComplementaryMatch(boolean complementary, boolean highlyComplementary, List<String> matchTags) {
            this.complementary = complementary;
            this.highlyComplementary = highlyComplementary;
            this.matchTags = matchTags;
        }

        boolean isComplementary() {
            return complementary;
        }

        boolean isHighlyComplementary() {
            return highlyComplementary;
        }

        List<String> getMatchTags() {
            return matchTags;
        }
    }

    /**
     * 取某用户某类型的有效技能名，返回“归一化名称 -> 原始名称”映射。
     */
    private Map<String, String> activeSkillNames(Integer userId, int skillType) {
        Map<String, String> names = new HashMap<>();
        for (Skill skill : skillMapper.selectByUserId(userId)) {
            if (!Integer.valueOf(STATUS_ACTIVE).equals(skill.getStatus())
                    || !Integer.valueOf(skillType).equals(skill.getSkillType())) {
                continue;
            }
            String normalized = normalizeSkillName(skill.getSkillName());
            if (!normalized.isEmpty()) {
                names.putIfAbsent(normalized, skill.getSkillName());
            }
        }
        return names;
    }

    private static boolean collectHits(Map<String, String> left, Map<String, String> right, Set<String> hitTags) {
        boolean hit = false;
        for (Map.Entry<String, String> entry : right.entrySet()) {
            if (left.containsKey(entry.getKey())) {
                hitTags.add(entry.getValue());
                hit = true;
            }
        }
        return hit;
    }

    /**
     * 技能名归一化：去空格（含全角空格）、全角转半角、忽略大小写。
     * 包内可见，便于单元测试直接覆盖“带空格/全角字符仍能命中互补”的验收点。
     */
    static String normalizeSkillName(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (ch >= '\uFF01' && ch <= '\uFF5E') {
                ch = (char) (ch - 0xFEE0);
            } else if (ch == '\u3000') {
                ch = ' ';
            }
            if (Character.isWhitespace(ch)) {
                continue;
            }
            sb.append(Character.toLowerCase(ch));
        }
        return sb.toString();
    }

    private void checkActiveLimit(Integer userId, Integer skillType) {
        int activeCount = skillMapper.countActiveByUserAndType(userId, skillType);
        if (activeCount >= MAX_ACTIVE_PER_TYPE) {
            throw new BizException(ErrorCode.SKILL_LIMIT_EXCEEDED,
                    "同类技能最多发布 3 条，请先关闭不再需要的技能");
        }
    }

    private void validateNewSkill(SkillSaveDTO dto) {
        if (dto.getSkillName() == null || dto.getSkillName().isBlank()) {
            throw new BizException(ErrorCode.PARAM_ERROR, "技能名称不能为空");
        }
        if (dto.getSkillType() == null || (dto.getSkillType() != TYPE_OFFER && dto.getSkillType() != TYPE_NEED)) {
            throw new BizException(ErrorCode.PARAM_ERROR, "技能类型仅支持 1 我能提供 或 2 我需要");
        }
        validateLevel(dto.getLevel());
    }

    private void validateEditableFields(SkillSaveDTO dto) {
        if (dto.getSkillName() == null || dto.getSkillName().isBlank()) {
            throw new BizException(ErrorCode.PARAM_ERROR, "技能名称不能为空");
        }
        if (dto.getSkillName().trim().length() > 50) {
            throw new BizException(ErrorCode.PARAM_ERROR, "技能名称不能超过 50 字");
        }
        validateLevel(dto.getLevel());
    }

    private void validateLevel(String level) {
        String trimmed = trimToNull(level);
        if (trimmed != null && !VALID_LEVELS.contains(trimmed)) {
            throw new BizException(ErrorCode.PARAM_ERROR, "熟练度仅支持：入门/熟练/精通");
        }
    }

    private String typeText(Integer skillType) {
        if (Integer.valueOf(TYPE_OFFER).equals(skillType)) {
            return "我能提供";
        }
        return Integer.valueOf(TYPE_NEED).equals(skillType) ? "我需要" : "未知类型";
    }

    private String displayName(User user) {
        return user.getRealName() != null && !user.getRealName().isBlank()
                ? user.getRealName() : user.getUsername();
    }

    private String realNameOf(LoginUser current) {
        return current.getRealName() != null && !current.getRealName().isBlank()
                ? current.getRealName() : current.getUsername();
    }

    private String creditLevel(int score) {
        if (score >= 95) {
            return "信用极佳";
        }
        if (score >= 80) {
            return "信用良好";
        }
        if (score >= 60) {
            return "信用正常";
        }
        return "信用受限";
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /**
     * LIKE 入参转义：用 '!' 作为显式转义符（SQL 侧 {@code ESCAPE '!'}），
     * 把 % 与 _ 转为字面量，防止用户输入通配符越权扩大匹配范围；
     * 选择 '!' 而不是反斜杠，可在开启 NO_BACKSLASH_ESCAPES 的实例上保持同样语义。
     */
    static String escapeLike(String keyword) {
        if (keyword == null) {
            return null;
        }
        return keyword.replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
    }
}