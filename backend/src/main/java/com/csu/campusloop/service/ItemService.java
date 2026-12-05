package com.csu.campusloop.service;

import com.csu.campusloop.dto.ItemMineQuery;
import com.csu.campusloop.dto.ItemSaveDTO;
import com.csu.campusloop.vo.ItemDetailVO;
import com.csu.campusloop.vo.ItemSaveVO;
import com.csu.campusloop.vo.ItemStateVO;
import com.csu.campusloop.vo.ItemVO;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.PageResult;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

/**
 * 闲置物品发布与管理服务（模块 02）。
 */
public interface ItemService {

    ItemSaveVO save(ItemSaveDTO dto, List<MultipartFile> images, LoginUser current);

    ItemStateVO changeState(Integer itemId, String action, LoginUser current);

    PageResult<ItemVO> pageMine(ItemMineQuery query, LoginUser current);

    PageResult<ItemVO> pageOnSale(Integer categoryId, String campus, String tradeMode, String keyword, int page, int pageSize);

    ItemDetailVO detail(Integer itemId, LoginUser current);

    /**
     * 状态机条件更新唯一收敛入口（供模块 03/05/06/12 单向调用，由调用方事务托管）。
     */
    int changeStatus(Integer itemId, Integer expectStatus, Integer targetStatus);
}
