package com.csu.campusloop.controller;

import com.csu.campusloop.entity.Category;
import com.csu.campusloop.mapper.CategoryMapper;
import com.csu.campusloop.vo.Result;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 物品分类树接口控制器（#29，供首页筛选与发布表单共用）。
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryMapper categoryMapper;

    public CategoryController(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @GetMapping("/tree")
    public Result<List<Category>> tree() {
        return Result.ok(categoryMapper.selectAllVisible());
    }
}
