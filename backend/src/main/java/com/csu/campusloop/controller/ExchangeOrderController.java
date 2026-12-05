package com.csu.campusloop.controller;

import com.csu.campusloop.aspect.OperLog;
import com.csu.campusloop.dto.ExchangeOrderCancelDTO;
import com.csu.campusloop.dto.ExchangeOrderCreateDTO;
import com.csu.campusloop.dto.ExchangeOrderQuery;
import com.csu.campusloop.service.ExchangeOrderService;
import com.csu.campusloop.vo.ExchangeOrderCancelVO;
import com.csu.campusloop.vo.ExchangeOrderCreateVO;
import com.csu.campusloop.vo.ExchangeOrderDetailVO;
import com.csu.campusloop.vo.ExchangeOrderStatusVO;
import com.csu.campusloop.vo.ExchangeOrderVO;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.PageResult;
import com.csu.campusloop.vo.Result;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 双模式流转接口控制器（模块 03：#07 发起、#08 确认、#09 取消、#10 我的流转、#11 详情）。
 *
 * <p>仅负责 Session 取登录态、路径参数回填、参数校验与 {@code Result} 封装；
 * 锁单、状态机迁移、权限归属校验全部下沉 {@link ExchangeOrderService}。
 */
@RestController
@RequestMapping("/api/orders")
public class ExchangeOrderController {

    private final ExchangeOrderService exchangeOrderService;

    public ExchangeOrderController(ExchangeOrderService exchangeOrderService) {
        this.exchangeOrderService = exchangeOrderService;
    }

    @OperLog(type = "ORDER_CREATE", desc = "发起流转单")
    @PostMapping
    public Result<ExchangeOrderCreateVO> create(@Valid @RequestBody ExchangeOrderCreateDTO dto,
                                                HttpSession session) {
        LoginUser current = (LoginUser) session.getAttribute(LoginUser.SESSION_KEY);
        return Result.ok(exchangeOrderService.create(dto, current));
    }

    @OperLog(type = "ORDER_CONFIRM", desc = "确认接单")
    @PostMapping("/{id}/confirm")
    public Result<ExchangeOrderStatusVO> confirm(@PathVariable("id") Integer id, HttpSession session) {
        LoginUser current = (LoginUser) session.getAttribute(LoginUser.SESSION_KEY);
        return Result.ok(exchangeOrderService.confirm(id, current));
    }

    @OperLog(type = "ORDER_CANCEL", desc = "取消流转单并解锁")
    @PostMapping("/{id}/cancel")
    public Result<ExchangeOrderCancelVO> cancel(@PathVariable("id") Integer id,
                                                @Valid @RequestBody ExchangeOrderCancelDTO dto,
                                                HttpSession session) {
        LoginUser current = (LoginUser) session.getAttribute(LoginUser.SESSION_KEY);
        dto.setId(id);
        return Result.ok(exchangeOrderService.cancel(dto, current));
    }

    @GetMapping("/mine")
    public Result<PageResult<ExchangeOrderVO>> mine(ExchangeOrderQuery query, HttpSession session) {
        LoginUser current = (LoginUser) session.getAttribute(LoginUser.SESSION_KEY);
        return Result.ok(exchangeOrderService.pageMine(query, current));
    }

    @GetMapping("/{id}")
    public Result<ExchangeOrderDetailVO> detail(@PathVariable("id") Integer id, HttpSession session) {
        LoginUser current = (LoginUser) session.getAttribute(LoginUser.SESSION_KEY);
        return Result.ok(exchangeOrderService.detail(id, current));
    }
}