package com.csu.campusloop.service.impl;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.dto.ItemSearchQuery;
import com.csu.campusloop.mapper.ItemSearchMapper;
import com.csu.campusloop.service.ItemSearchService;
import com.csu.campusloop.util.RedisHelper;
import com.csu.campusloop.vo.ItemCardVO;
import com.csu.campusloop.vo.ItemSearchResultVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

/** 物品检索与分类查询服务（模块 08）。 */
@Service
public class ItemSearchServiceImpl implements ItemSearchService {

    private final ItemSearchMapper itemSearchMapper;
    private final RedisHelper redisHelper;

    /** Mapper 查物品，RedisHelper 负责统计热搜词并处理 Redis 故障。 */
    public ItemSearchServiceImpl(ItemSearchMapper itemSearchMapper, RedisHelper redisHelper) {
        this.redisHelper = redisHelper;
        this.itemSearchMapper = itemSearchMapper;
    }

    /** 按筛选条件查一页在售商品，并返回总条数和总页数。 */
    @Override
    public ItemSearchResultVO search(ItemSearchQuery query) {
        // 先整理价格、分类和关键词，下面的 SQL 会用到这些值。
        if (query.getPage() == null || query.getPage() < 1
                || query.getPageSize() == null || query.getPageSize() < 1) {
            throw new BizException(ErrorCode.PARAM_ERROR, "页码和每页条数必须为正数");
        }
        normalizePriceRange(query);
        List<Integer> categoryIds = resolveCategoryIds(query.getCategoryId());
        String keywordPattern = toKeywordPattern(query.getKeyword());

        // PageHelper 会给接下来的商品查询分页。查子分类的 SQL 必须在这之前执行。
        PageHelper.startPage(query.getNormalizedPage(), query.getNormalizedPageSize());
        List<ItemCardVO> items = itemSearchMapper.selectOnSaleList(query, categoryIds, keywordPattern);
        // items 是当前页的商品，PageInfo 还可以拿到符合筛选条件的总条数。
        PageInfo<ItemCardVO> pageInfo = new PageInfo<>(items);

        ItemSearchResultVO result = new ItemSearchResultVO();
        result.setList(pageInfo.getList());
        result.setTotal(pageInfo.getTotal());
        result.setPages(pageInfo.getPages());
        result.setPageNum(pageInfo.getPageNum());
        result.setPageSize(pageInfo.getPageSize());

        // 只记录真正查到商品的关键词。用原词计数，不能把 SQL 的转义符存进去。
        if (result.getTotal() > 0 && keywordPattern != null) {
            redisHelper.zincrbyWithExpire("cl:search:hot", 1, query.getKeyword().trim(), 7 * 86400L);
        } else if (result.getTotal() == 0 && !categoryIds.isEmpty()) {
            // 主列表仍为空。去掉价格等限制，只按分类另查四件热门物品，不重复算总数。
            ItemSearchQuery hot = new ItemSearchQuery();
            hot.setSort("hot");
            PageHelper.startPage(1, 4, false);
            result.setFallbackList(itemSearchMapper.selectOnSaleList(hot, categoryIds, null));
        }
        return result;
    }

    /**
     * 找出这次要查的分类编号。
     * 选了一级分类时，把它自己和可见的子分类一起放进列表，供 SQL 的 IN 条件使用。
     * 没选分类时返回空列表，SQL 会跳过分类筛选。
     */
    private List<Integer> resolveCategoryIds(Integer categoryId) {
        if (categoryId == null) {
            return List.of();
        }
        List<Integer> categoryIds = new ArrayList<>();
        categoryIds.add(categoryId);
        categoryIds.addAll(itemSearchMapper.selectVisibleChildCategoryIds(categoryId));
        return categoryIds;
    }

    /**
     * 检查价格上下限。负数按参数错误处理。
     * 如果把 80 元填成下限、20 元填成上限，就交换成 20 到 80 元再查。
     */
    private static void normalizePriceRange(ItemSearchQuery query) {
        BigDecimal minPrice = query.getMinPrice();
        BigDecimal maxPrice = query.getMaxPrice();
        if ((minPrice != null && minPrice.signum() < 0) || (maxPrice != null && maxPrice.signum() < 0)) {
            throw new BizException(ErrorCode.PARAM_ERROR, "价格区间不能为负数");
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            query.setMinPrice(maxPrice);
            query.setMaxPrice(minPrice);
        }
    }

    /**
     * 把关键词整理成 SQL 的 LIKE 模式。去掉首尾空格后，少于两个字符就跳过关键词筛选。
     * 首尾加百分号表示查找含有该词的文本。用户输入里的百分号、下划线和感叹号按原字符匹配。
     */
    private static String toKeywordPattern(String keyword) {
        if (keyword == null) {
            return null;
        }
        String trimmed = keyword.trim();
        if (trimmed.length() < 2) {
            return null;
        }
        return "%" + trimmed.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }
}
