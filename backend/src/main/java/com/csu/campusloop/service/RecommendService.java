package com.csu.campusloop.service;

import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.RecommendItemVO;
import java.util.List;

public interface RecommendService {
    /** 首页一次取最多 12 条，换一批由页面本地切换。 */
    List<RecommendItemVO> recommend(String campus, LoginUser current);

    /** 返回切换后的状态，true 表示已收藏。 */
    boolean toggleFavorite(Integer itemId, LoginUser current);

    /** 供物品详情用已复核的登录用户回显收藏状态。 */
    boolean isFavorited(Integer itemId, LoginUser current);
}
