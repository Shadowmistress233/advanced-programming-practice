package com.csu.campusloop.controller;

import com.csu.campusloop.service.ItemSearchService;
import org.springframework.web.bind.annotation.RestController;

/** 物品检索控制器（模块 08）。 */
@RestController
public class ItemSearchController {

    private final ItemSearchService itemSearchService;

    public ItemSearchController(ItemSearchService itemSearchService) {
        this.itemSearchService = itemSearchService;
    }










}
