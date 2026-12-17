package com.csu.campusloop.controller;

import com.csu.campusloop.aspect.OperLog;
import com.csu.campusloop.dto.ItemMineQuery;
import com.csu.campusloop.dto.ItemSaveDTO;
import com.csu.campusloop.dto.ItemStateDTO;
import com.csu.campusloop.dto.PageQuery;
import com.csu.campusloop.service.ItemService;
import com.csu.campusloop.vo.ItemDetailVO;
import com.csu.campusloop.vo.ItemSaveVO;
import com.csu.campusloop.vo.ItemStateVO;
import com.csu.campusloop.vo.ItemVO;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.PageResult;
import com.csu.campusloop.vo.Result;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 闲置物品发布与管理接口控制器（模块 02：#03/#04/#05/#06，兼提供公开广场基础列表 #28）。
 */
@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @OperLog(type = "ITEM_SAVE", desc = "发布或编辑闲置物品")
    @PostMapping
    public Result<ItemSaveVO> save(@Valid ItemSaveDTO dto,
                                   @RequestPart(value = "images", required = false) List<MultipartFile> images,
                                   HttpSession session) {
        LoginUser current = (LoginUser) session.getAttribute(LoginUser.SESSION_KEY);
        return Result.ok(itemService.save(dto, images, current));
    }

    @OperLog(type = "ITEM_STATE", desc = "下架或逻辑删除闲置物品")
    @PostMapping("/{id}/state")
    public Result<ItemStateVO> changeState(@PathVariable("id") Integer id,
                                           @Valid @RequestBody ItemStateDTO dto,
                                           HttpSession session) {
        LoginUser current = (LoginUser) session.getAttribute(LoginUser.SESSION_KEY);
        return Result.ok(itemService.changeState(id, dto.getAction(), current));
    }

    @GetMapping("/mine")
    public Result<PageResult<ItemVO>> mine(ItemMineQuery query, HttpSession session) {
        LoginUser current = (LoginUser) session.getAttribute(LoginUser.SESSION_KEY);
        return Result.ok(itemService.pageMine(query, current));
    }


    /**
     * 公开广场分页查询（按分类、校区、交易模式、关键字筛选）。
     */
    @GetMapping
    public Result<PageResult<ItemVO>> listOnSale(@RequestParam(required = false) Integer categoryId,
                                                 @RequestParam(required = false) String campus,
                                                 @RequestParam(required = false) String tradeMode,
                                                 @RequestParam(required = false) String keyword,
                                                 PageQuery pageQuery) {
        return Result.ok(itemService.pageOnSale(
                categoryId, campus, tradeMode, keyword,
                pageQuery.getNormalizedPage(), pageQuery.getNormalizedPageSize()));
    }

    @GetMapping("/{id}")
    public Result<ItemDetailVO> detail(@PathVariable("id") Integer id, HttpSession session) {
        LoginUser current = session != null ? (LoginUser) session.getAttribute(LoginUser.SESSION_KEY) : null;
        return Result.ok(itemService.detail(id, current));
    }
}
