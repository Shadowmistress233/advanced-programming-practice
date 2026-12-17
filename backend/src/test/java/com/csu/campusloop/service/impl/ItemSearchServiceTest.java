package com.csu.campusloop.service.impl;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.dto.ItemSearchQuery;
import com.csu.campusloop.mapper.ItemSearchMapper;
import com.csu.campusloop.vo.ItemCardVO;
import com.csu.campusloop.vo.ItemSearchResultVO;
import com.github.pagehelper.PageHelper;
import java.math.BigDecimal;
import java.util.List;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;

public class ItemSearchServiceTest {
    @After
    public void clearPage() {
        PageHelper.clearPage();
    }

    @Test
    public void rejectsNegativePriceAndInvalidPageBeforeSql() {
        ItemSearchServiceImpl service = new ItemSearchServiceImpl(null, null);
        ItemSearchQuery query = new ItemSearchQuery();
        query.setMinPrice(BigDecimal.ONE.negate());
        assertThrows(BizException.class, () -> service.search(query));
        query.setMinPrice(null);
        query.setPage(0);
        assertThrows(BizException.class, () -> service.search(query));
    }

    @Test
    public void emptyCategorySearchKeepsSuggestionsSeparate() {
        ItemSearchQuery query = new ItemSearchQuery();
        query.setCategoryId(1);
        query.setMinPrice(BigDecimal.TEN);
        query.setMaxPrice(BigDecimal.ONE);
        query.setKeyword("  %_!  ");
        ItemSearchMapper mapper = new ItemSearchMapper() {
            public List<Integer> selectVisibleChildCategoryIds(Integer id) {
                return List.of(2);
            }

            public List<ItemCardVO> selectOnSaleList(ItemSearchQuery q, List<Integer> ids, String pattern) {
                assertEquals(List.of(1, 2), ids);
                if (q == query) {
                    assertEquals("%!%!_!!%", pattern);
                    assertEquals(BigDecimal.ONE, q.getMinPrice());
                    assertEquals(BigDecimal.TEN, q.getMaxPrice());
                    return List.of();
                }
                assertNull(pattern);
                assertNull(q.getMaxPrice());
                assertEquals("hot", q.getSort());
                assertEquals(4, PageHelper.getLocalPage().getPageSize());
                return List.of(new ItemCardVO());
            }
        };
        ItemSearchResultVO result = new ItemSearchServiceImpl(mapper, null).search(query);
        assertEquals(0, result.getTotal());
        assertTrue(result.getList().isEmpty());
        assertEquals(1, result.getFallbackList().size());
    }
}
