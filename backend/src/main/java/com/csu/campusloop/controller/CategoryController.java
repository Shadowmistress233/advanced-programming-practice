package com.csu.campusloop.controller;

import com.csu.campusloop.entity.Category;
import com.csu.campusloop.mapper.CategoryMapper;
import com.csu.campusloop.vo.Result;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
    public Result<List<Map<String, Object>>> tree() {
        List<Category> roots = new ArrayList<>();
        Map<Integer, List<Map<String, Object>>> childrenByParent = new HashMap<>();
        for (Category category : categoryMapper.selectAllVisible()) {
            if (Integer.valueOf(0).equals(category.getParentId())) {
                roots.add(category);
            } else {
                childrenByParent.computeIfAbsent(category.getParentId(), parentId -> new ArrayList<>())
                        .add(toNode(category, List.of()));
            }
        }
        return Result.ok(roots.stream()
                .map(root -> toNode(root, childrenByParent.getOrDefault(root.getId(), List.of())))
                .toList());
    }

    private Map<String, Object> toNode(Category category, List<Map<String, Object>> children) {
        Map<String, Object> node = new LinkedHashMap<>();
        node.put("id", category.getId());
        node.put("categoryName", category.getCategoryName());
        node.put("parentId", category.getParentId());
        node.put("sortNo", category.getSortNo());
        node.put("isShow", category.getIsShow());
        node.put("children", children);
        return node;
    }
}
