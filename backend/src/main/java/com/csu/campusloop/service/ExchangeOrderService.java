package com.csu.campusloop.service;

import com.csu.campusloop.dto.ExchangeOrderCancelDTO;
import com.csu.campusloop.dto.ExchangeOrderCreateDTO;
import com.csu.campusloop.dto.ExchangeOrderQuery;
import com.csu.campusloop.vo.ExchangeOrderCancelVO;
import com.csu.campusloop.vo.ExchangeOrderCreateVO;
import com.csu.campusloop.vo.ExchangeOrderDetailVO;
import com.csu.campusloop.vo.ExchangeOrderStatusVO;
import com.csu.campusloop.vo.ExchangeOrderVO;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.PageResult;
import java.time.LocalDateTime;

/**
 * 双模式流转服务（模块 03）：接口 #07 ~ #11 与两段超时巡检。
 *
 * <p>事务边界全部收敛在实现类：锁单、接单、取消、超时关单均为“单据 + 物品”跨表写，
 * 统一标注 {@code @Transactional(rollbackFor = Exception.class)}。
 */
public interface ExchangeOrderService {

    /**
     * 发起流转单：交换模式成对锁单，寄售模式仅锁目标物品。
     */
    ExchangeOrderCreateVO create(ExchangeOrderCreateDTO dto, LoginUser current);

    /**
     * 物品所有者确认接单：0 -> 1。
     */
    ExchangeOrderStatusVO confirm(Integer orderId, LoginUser current);

    /**
     * 双方取消：0/1/2 -> 4，成对解锁物品。
     */
    ExchangeOrderCancelVO cancel(ExchangeOrderCancelDTO dto, LoginUser current);

    /**
     * 我的流转：按 roleType（from/to）与状态分页。
     */
    PageResult<ExchangeOrderVO> pageMine(ExchangeOrderQuery query, LoginUser current);

    /**
     * 详情：仅参与双方可见，出参不含核销码。
     */
    ExchangeOrderDetailVO detail(Integer orderId, LoginUser current);

    /**
     * 两段超时关单（0 待确认超 24 小时、1 已确认超 48 小时未预约），按单独立事务、单笔失败不影响其他单据。
     *
     * @return 本次实际关闭的单据数
     */
    int closeTimeoutOrders(LocalDateTime now);
}