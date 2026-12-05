package com.eduplatform.course.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduplatform.common.exception.BusinessException;
import com.eduplatform.common.exception.ResultCode;
import com.eduplatform.course.dto.OrderVO;
import com.eduplatform.course.entity.CourseInfo;
import com.eduplatform.course.entity.CourseOrder;
import com.eduplatform.course.mapper.CourseInfoMapper;
import com.eduplatform.course.mapper.CourseOrderMapper;
import com.eduplatform.system.dto.UserBriefVO;
import com.eduplatform.system.service.UserBriefService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 课程订单：创建、模拟支付、取消、查询
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private static final int COURSE_PUBLISHED = 1;
    private static final DateTimeFormatter ORDER_NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final CourseOrderMapper orderMapper;
    private final CourseInfoMapper courseMapper;
    private final EnrollmentService enrollmentService;
    private final UserBriefService userBriefService;

    /**
     * 创建订单（付费课程）。已存在待支付订单时直接复用。
     */
    @Transactional
    public OrderVO create(Long courseId, Long userId) {
        CourseInfo course = courseMapper.selectById(courseId);
        if (course == null || !Integer.valueOf(COURSE_PUBLISHED).equals(course.getStatus())) {
            throw new BusinessException(ResultCode.COURSE_NOT_FOUND);
        }
        if (enrollmentService.isEnrolled(userId, courseId)) {
            throw new BusinessException(ResultCode.ALREADY_ENROLLED);
        }
        BigDecimal price = course.getPrice() != null ? course.getPrice() : BigDecimal.ZERO;
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "免费课程无需下单，请直接报名");
        }

        CourseOrder pending = orderMapper.selectOne(new LambdaQueryWrapper<CourseOrder>()
                .eq(CourseOrder::getUserId, userId)
                .eq(CourseOrder::getCourseId, courseId)
                .eq(CourseOrder::getStatus, CourseOrder.STATUS_PENDING)
                .orderByDesc(CourseOrder::getId)
                .last("LIMIT 1"));
        if (pending != null) {
            return toVO(pending, course, null);
        }

        CourseOrder order = new CourseOrder();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setCourseId(courseId);
        order.setCourseName(course.getName());
        order.setTeacherId(course.getTeacherId());
        order.setAmount(price);
        order.setStatus(CourseOrder.STATUS_PENDING);
        orderMapper.insert(order);
        return toVO(order, course, null);
    }

    /**
     * 模拟支付：把订单置为已支付并完成报名。
     */
    @Transactional
    public OrderVO pay(Long orderId, Long userId) {
        CourseOrder order = requireOwnedOrder(orderId, userId);
        if (!Integer.valueOf(CourseOrder.STATUS_PENDING).equals(order.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_STATUS_INVALID);
        }
        LocalDateTime now = LocalDateTime.now();
        int updated = orderMapper.update(null, new UpdateWrapper<CourseOrder>()
                .eq("id", orderId)
                .eq("status", CourseOrder.STATUS_PENDING)
                .set("status", CourseOrder.STATUS_PAID)
                .set("pay_method", "MOCK")
                .set("pay_time", now));
        if (updated == 0) {
            throw new BusinessException(ResultCode.ORDER_STATUS_INVALID);
        }
        if (!enrollmentService.isEnrolled(userId, order.getCourseId())) {
            enrollmentService.enroll(order.getCourseId(), userId);
        }
        order.setStatus(CourseOrder.STATUS_PAID);
        order.setPayMethod("MOCK");
        order.setPayTime(now);
        return toVO(order, courseMapper.selectById(order.getCourseId()), null);
    }

    @Transactional
    public void cancel(Long orderId, Long userId) {
        CourseOrder order = requireOwnedOrder(orderId, userId);
        if (!Integer.valueOf(CourseOrder.STATUS_PENDING).equals(order.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_STATUS_INVALID);
        }
        int updated = orderMapper.update(null, new UpdateWrapper<CourseOrder>()
                .eq("id", orderId)
                .eq("status", CourseOrder.STATUS_PENDING)
                .set("status", CourseOrder.STATUS_CANCELLED)
                .set("cancel_time", LocalDateTime.now()));
        if (updated == 0) {
            throw new BusinessException(ResultCode.ORDER_STATUS_INVALID);
        }
    }

    public Page<OrderVO> myOrders(Long userId, int page, int size, Integer status) {
        Page<CourseOrder> result = selectPage(page, size,
                new LambdaQueryWrapper<CourseOrder>()
                        .eq(CourseOrder::getUserId, userId)
                        .eq(status != null, CourseOrder::getStatus, status));
        return toVOPage(result, false);
    }

    public Page<OrderVO> adminList(int page, int size, Integer status, String keyword) {
        LambdaQueryWrapper<CourseOrder> wrapper = new LambdaQueryWrapper<CourseOrder>()
                .eq(status != null, CourseOrder::getStatus, status);
        if (StringUtils.hasText(keyword)) {
            String trimmed = keyword.trim();
            wrapper.and(query -> query
                    .like(CourseOrder::getOrderNo, trimmed)
                    .or()
                    .like(CourseOrder::getCourseName, trimmed));
        }
        return toVOPage(selectPage(page, size, wrapper), true);
    }

    public BigDecimal sumPaidAmount(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) {
            return BigDecimal.ZERO;
        }
        QueryWrapper<CourseOrder> wrapper = new QueryWrapper<>();
        wrapper.eq("status", CourseOrder.STATUS_PAID)
                .in("course_id", courseIds);
        return sumAmount(wrapper);
    }

    public BigDecimal sumPaidAmount() {
        QueryWrapper<CourseOrder> wrapper = new QueryWrapper<>();
        wrapper.eq("status", CourseOrder.STATUS_PAID);
        return sumAmount(wrapper);
    }

    /**
     * 交给数据库做 SUM，避免把全部已支付订单查回内存。
     */
    private BigDecimal sumAmount(QueryWrapper<CourseOrder> wrapper) {
        wrapper.select("COALESCE(SUM(amount), 0) AS `total`");
        List<Map<String, Object>> rows = orderMapper.selectMaps(wrapper);
        if (rows.isEmpty() || rows.get(0).get("total") == null) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(rows.get(0).get("total").toString());
    }

    private Page<CourseOrder> selectPage(int page, int size, LambdaQueryWrapper<CourseOrder> wrapper) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        wrapper.orderByDesc(CourseOrder::getCreateTime).orderByDesc(CourseOrder::getId);
        return orderMapper.selectPage(new Page<>(safePage, safeSize), wrapper);
    }

    private CourseOrder requireOwnedOrder(Long orderId, Long userId) {
        CourseOrder order = orderMapper.selectById(orderId);
        if (order == null || !Objects.equals(order.getUserId(), userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        return order;
    }

    private Page<OrderVO> toVOPage(Page<CourseOrder> page, boolean withUser) {
        List<CourseOrder> orders = page.getRecords();
        Page<OrderVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        if (orders.isEmpty()) {
            voPage.setRecords(Collections.emptyList());
            return voPage;
        }
        List<Long> courseIds = orders.stream().map(CourseOrder::getCourseId).distinct().toList();
        Map<Long, CourseInfo> courses = courseMapper.selectByIds(courseIds).stream()
                .collect(Collectors.toMap(CourseInfo::getId, Function.identity(), (left, right) -> left));
        Map<Long, UserBriefVO> users = withUser
                ? userBriefService.getBriefs(orders.stream().map(CourseOrder::getUserId).distinct().toList())
                : Map.of();
        List<OrderVO> records = orders.stream()
                .map(order -> toVO(order, courses.get(order.getCourseId()),
                        users.get(order.getUserId())))
                .toList();
        voPage.setRecords(records);
        return voPage;
    }

    private OrderVO toVO(CourseOrder order, CourseInfo course, UserBriefVO user) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setUserId(order.getUserId());
        vo.setCourseId(order.getCourseId());
        vo.setCourseName(order.getCourseName());
        vo.setTeacherId(order.getTeacherId());
        vo.setAmount(order.getAmount());
        vo.setStatus(order.getStatus());
        vo.setPayMethod(order.getPayMethod());
        vo.setPayTime(order.getPayTime());
        vo.setCreateTime(order.getCreateTime());
        if (course != null) {
            vo.setCoverImage(course.getCoverImage());
        }
        if (user != null) {
            vo.setUserNickname(user.getNickname() != null ? user.getNickname() : user.getUsername());
        }
        return vo;
    }

    private String generateOrderNo() {
        int suffix = ThreadLocalRandom.current().nextInt(100000, 1000000);
        return "EDU" + LocalDateTime.now().format(ORDER_NO_FORMAT) + suffix;
    }
}