package com.csu.campusloop.service.impl;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.entity.Item;
import com.csu.campusloop.mapper.ItemMapper;
import com.csu.campusloop.mapper.RecommendMapper;
import com.csu.campusloop.service.AuthService;
import com.csu.campusloop.service.RecommendService;
import com.csu.campusloop.service.TagService;
import com.csu.campusloop.service.impl.RecommendStore.Selection;
import com.csu.campusloop.util.PermissionUtil;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.RecommendItemVO;
import com.csu.campusloop.vo.UserAuthStateVO;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class RecommendServiceImpl implements RecommendService {
    private static final Logger log = LoggerFactory.getLogger(RecommendServiceImpl.class);
    private final RecommendMapper mapper;
    private final ItemMapper items;
    private final AuthService auth;
    private final RecommendStore store;
    private final TagService tags;

    public RecommendServiceImpl(RecommendMapper mapper, ItemMapper items, AuthService auth,
                                RecommendStore store, TagService tags) {
        this.mapper = mapper;
        this.items = items;
        this.auth = auth;
        this.store = store;
        this.tags = tags;
    }

    /** 公开接口跳过登录拦截器，因此在读取个人兴趣前复核账号是否仍然有效。 */
    @Override
    public List<RecommendItemVO> recommend(String campus, LoginUser current) {
        String scope = campus == null || campus.isBlank() ? null : campus.trim();
        if (current != null && current.getUserId() != null) {
            UserAuthStateVO state = auth.getAuthState(current.getUserId());
            if (state != null && Integer.valueOf(1).equals(state.getStatus())) {
                List<RecommendItemVO> personal = personalized(current.getUserId(), scope);
                if (!personal.isEmpty()) {
                    return personal;
                }
            }
        }

        // 榜单条目可能已下架。用数据库补足空位，同时排除重复的卡片。
        List<Integer> hot = store.hotIds(scope);
        List<RecommendItemVO> result = new ArrayList<>();
        if (!hot.isEmpty()) {
            result.addAll(mapper.selectCandidates(scope, List.of(), hot));
        }
        if (result.size() < 12) {
            List<RecommendItemVO> popular = mapper.selectCandidates(scope, List.of(), List.of());
            if (hot.isEmpty()) {
                store.seedHot(scope, popular);
            }
            for (RecommendItemVO card : popular) {
                if (!hot.contains(card.getId())) {
                    result.add(card);
                }
                if (result.size() == 12) {
                    break;
                }
            }
        }
        result.forEach(card -> card.setReason(scope == null ? "全校热门" : "同校区热门"));
        return result;
    }

    /** 缓存保留上次排序。物品已下架或改了分类时，用前五个兴趣分类重新挑选。 */
    private List<RecommendItemVO> personalized(Integer userId, String campus) {
        Selection selection = store.load(userId, campus);
        if (selection == null || selection.categories().isEmpty()) {
            return List.of();
        }
        List<Integer> categories = selection.categories();
        List<Integer> ids = selection.items().stream().map(RecommendItemVO::getId).toList();
        List<RecommendItemVO> cards = mapper.selectCandidates(campus, categories, ids);
        boolean refresh = ids.isEmpty() || cards.size() != ids.size()
                || cards.stream().anyMatch(card -> !categories.contains(card.getCategoryId()));
        if (refresh && !ids.isEmpty()) {
            cards = mapper.selectCandidates(campus, categories, List.of());
        }
        for (RecommendItemVO card : cards) {
            String prefix = categories.get(0).equals(card.getCategoryId()) ? "你最近关注" : "因为你常看";
            card.setReason(prefix + "「" + card.getCategoryName() + "」");
        }
        if (refresh && !cards.isEmpty()) {
            store.save(userId, new Selection(campus, categories, cards));
        }
        return cards;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleFavorite(Integer itemId, LoginUser current) {
        PermissionUtil.checkLoggedIn(current);
        if (itemId == null || itemId <= 0) {
            throw new BizException(ErrorCode.PARAM_ERROR);
        }
        Item item = items.selectById(itemId);
        if (item == null || Integer.valueOf(1).equals(item.getIsDeleted())) {
            throw new BizException(ErrorCode.PARAM_ERROR, "物品不存在或已删除");
        }
        if (!Integer.valueOf(1).equals(item.getStatus())) {
            throw new BizException(ErrorCode.INVALID_STATE, "只能收藏在售物品");
        }
        Integer userId = current.getUserId();
        boolean added = store.toggle(userId, itemId);
        if (added) {
            // 取消收藏不扣分。异步打标失败也不能把已成功的收藏报成失败。
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    try {
                        tags.addTagWeight(userId, item.getCategoryId(), TagService.FAVORITE);
                    } catch (RuntimeException ex) {
                        log.warn("收藏成功，兴趣标签任务提交失败", ex);
                    }
                }
            });
        }
        return added;
    }

    @Override
    public boolean isFavorited(Integer itemId, LoginUser current) {
        return current != null && current.getUserId() != null && itemId != null
                && store.contains(current.getUserId(), itemId);
    }
}
