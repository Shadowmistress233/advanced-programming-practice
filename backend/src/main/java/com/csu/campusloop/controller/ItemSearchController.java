package com.csu.campusloop.controller;

import com.csu.campusloop.dto.ItemSearchQuery;
import com.csu.campusloop.service.ItemSearchService;
import com.csu.campusloop.vo.ItemSearchResultVO;
import com.csu.campusloop.vo.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RestController;

/** 物品检索控制器（模块 08）。 */
@RestController
public class ItemSearchController {

    private final ItemSearchService itemSearchService;

    /** Spring 把检索 Service 传进来，供 Controller 调用。 */
    public ItemSearchController(ItemSearchService itemSearchService) {
        this.itemSearchService = itemSearchService;
    }

    /**
     * 检索页始终传 sort，Spring 会优先匹配这个更具体的入口。
     * 省略 sort 的旧请求仍由 ItemController 接收，两个入口不会重复注册。
     */
    @GetMapping(value = "/api/items", params = "sort")
    public Result<ItemSearchResultVO> listOnSale(@ModelAttribute ItemSearchQuery query) {
        return Result.ok(itemSearchService.search(query));
    }
}
