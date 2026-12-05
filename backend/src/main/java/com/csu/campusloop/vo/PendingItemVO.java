package com.csu.campusloop.vo;

import com.csu.campusloop.entity.Item;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PendingItemVO(Integer itemId, Integer ownerId, String title, Integer categoryId,
                            String campus, String tradeMode, BigDecimal price, String description,
                            String coverUrl, Integer status, LocalDateTime createTime) {
    public static PendingItemVO from(Item item) {
        return new PendingItemVO(item.getId(), item.getOwnerId(), item.getTitle(), item.getCategoryId(),
                item.getCampus(), item.getTradeMode(), item.getPrice(), item.getDescription(),
                item.getCoverUrl(), item.getStatus(), item.getCreateTime());
    }
}
