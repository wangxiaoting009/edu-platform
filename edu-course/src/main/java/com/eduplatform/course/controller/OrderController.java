package com.eduplatform.course.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduplatform.common.core.R;
import com.eduplatform.course.dto.OrderCreateRequest;
import com.eduplatform.course.dto.OrderVO;
import com.eduplatform.course.service.OrderService;
import com.eduplatform.system.security.LoginUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 课程订单（模拟支付）
 */
@RestController
@RequestMapping("/api/v1/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public R<OrderVO> create(@Valid @RequestBody OrderCreateRequest request,
                             @AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(orderService.create(request.getCourseId(), loginUser.getUserId()));
    }

    @PostMapping("/{id}/pay")
    public R<OrderVO> pay(@PathVariable Long id,
                          @AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(orderService.pay(id, loginUser.getUserId()));
    }

    @PostMapping("/{id}/cancel")
    public R<Void> cancel(@PathVariable Long id,
                          @AuthenticationPrincipal LoginUser loginUser) {
        orderService.cancel(id, loginUser.getUserId());
        return R.ok();
    }

    @GetMapping("/my")
    public R<Page<OrderVO>> myOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(orderService.myOrders(loginUser.getUserId(), page, size, status));
    }
}