package com.eduplatform.course.service;

import com.eduplatform.common.exception.BusinessException;
import com.eduplatform.common.exception.ResultCode;
import com.eduplatform.course.entity.CourseInfo;
import com.eduplatform.course.entity.CourseOrder;
import com.eduplatform.course.mapper.CourseInfoMapper;
import com.eduplatform.course.mapper.CourseOrderMapper;
import com.eduplatform.system.service.UserBriefService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final Long COURSE_ID = 1L;
    private static final Long USER_ID = 10L;

    @Mock
    private CourseOrderMapper orderMapper;

    @Mock
    private CourseInfoMapper courseMapper;

    @Mock
    private EnrollmentService enrollmentService;

    @Mock
    private UserBriefService userBriefService;

    @InjectMocks
    private OrderService orderService;

    @Test
    void sumPaidAmountByCoursesUsesSqlAggregation() {
        when(orderMapper.selectMaps(any()))
                .thenReturn(List.of(Map.of("total", new BigDecimal("398.00"))));

        BigDecimal total = orderService.sumPaidAmount(List.of(COURSE_ID, 2L));

        assertEquals(0, total.compareTo(new BigDecimal("398.00")));
    }

    @Test
    void sumPaidAmountReturnsZeroWhenAggregateIsZero() {
        when(orderMapper.selectMaps(any())).thenReturn(List.of(Map.of("total", BigDecimal.ZERO)));

        assertEquals(0, orderService.sumPaidAmount(List.of(COURSE_ID)).compareTo(BigDecimal.ZERO));
    }

    @Test
    void sumPaidAmountSkipsQueryForEmptyCourseList() {
        assertEquals(0, orderService.sumPaidAmount(List.of()).compareTo(BigDecimal.ZERO));
    }

    @Test
    void createPaidCourseOrder() {
        when(courseMapper.selectById(COURSE_ID)).thenReturn(course(new BigDecimal("199.00")));
        when(enrollmentService.isEnrolled(USER_ID, COURSE_ID)).thenReturn(false);
        when(orderMapper.selectOne(any())).thenReturn(null);

        orderService.create(COURSE_ID, USER_ID);

        ArgumentCaptor<CourseOrder> captor = ArgumentCaptor.forClass(CourseOrder.class);
        verify(orderMapper).insert(captor.capture());
        CourseOrder saved = captor.getValue();
        assertEquals(USER_ID, saved.getUserId());
        assertEquals(COURSE_ID, saved.getCourseId());
        assertEquals(0, saved.getStatus());
        assertEquals(new BigDecimal("199.00"), saved.getAmount());
        assertNotNull(saved.getOrderNo());
    }

    @Test
    void createFreeCourseOrderIsRejected() {
        when(courseMapper.selectById(COURSE_ID)).thenReturn(course(BigDecimal.ZERO));
        when(enrollmentService.isEnrolled(USER_ID, COURSE_ID)).thenReturn(false);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> orderService.create(COURSE_ID, USER_ID));

        assertEquals(ResultCode.BAD_REQUEST.getCode(), exception.getCode());
        verify(orderMapper, never()).insert(any(CourseOrder.class));
    }

    @Test
    void createOrderWhenAlreadyEnrolledIsRejected() {
        when(courseMapper.selectById(COURSE_ID)).thenReturn(course(new BigDecimal("99.00")));
        when(enrollmentService.isEnrolled(USER_ID, COURSE_ID)).thenReturn(true);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> orderService.create(COURSE_ID, USER_ID));

        assertEquals(ResultCode.ALREADY_ENROLLED.getCode(), exception.getCode());
        verify(orderMapper, never()).insert(any(CourseOrder.class));
    }

    @Test
    void payPendingOrderMarksPaidAndEnrolls() {
        CourseOrder order = order(CourseOrder.STATUS_PENDING);
        when(orderMapper.selectById(1L)).thenReturn(order);
        when(orderMapper.update(isNull(), any())).thenReturn(1);
        when(enrollmentService.isEnrolled(USER_ID, COURSE_ID)).thenReturn(false);
        when(courseMapper.selectById(COURSE_ID)).thenReturn(course(new BigDecimal("199.00")));

        orderService.pay(1L, USER_ID);

        verify(orderMapper).update(isNull(), any());
        verify(enrollmentService).enroll(COURSE_ID, USER_ID);
    }

    @Test
    void payNonPendingOrderThrows() {
        when(orderMapper.selectById(1L)).thenReturn(order(CourseOrder.STATUS_PAID));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> orderService.pay(1L, USER_ID));

        assertEquals(ResultCode.ORDER_STATUS_INVALID.getCode(), exception.getCode());
        verify(enrollmentService, never()).enroll(any(), any());
    }

    @Test
    void cancelPendingOrder() {
        when(orderMapper.selectById(1L)).thenReturn(order(CourseOrder.STATUS_PENDING));
        when(orderMapper.update(isNull(), any())).thenReturn(1);

        orderService.cancel(1L, USER_ID);

        verify(orderMapper).update(isNull(), any());
    }

    @Test
    void orderOfAnotherUserIsInvisible() {
        CourseOrder order = order(CourseOrder.STATUS_PENDING);
        order.setUserId(999L);
        when(orderMapper.selectById(1L)).thenReturn(order);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> orderService.pay(1L, USER_ID));

        assertEquals(ResultCode.ORDER_NOT_FOUND.getCode(), exception.getCode());
    }

    private CourseInfo course(BigDecimal price) {
        CourseInfo course = new CourseInfo();
        course.setId(COURSE_ID);
        course.setName("Java 从入门到精通");
        course.setTeacherId(2L);
        course.setStatus(1);
        course.setPrice(price);
        return course;
    }

    private CourseOrder order(int status) {
        CourseOrder order = new CourseOrder();
        order.setId(1L);
        order.setUserId(USER_ID);
        order.setCourseId(COURSE_ID);
        order.setCourseName("Java 从入门到精通");
        order.setTeacherId(2L);
        order.setAmount(new BigDecimal("199.00"));
        order.setStatus(status);
        return order;
    }
}