package com.eduplatform.course.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

/**
 * 管理端看板的一次性汇总：把用户、课程、报名、评价、收入的统计合并成一条 SQL。
 * 注意 sys_user 与 course_info 有逻辑删除列，需要显式过滤 deleted = 0。
 */
public interface DashboardStatMapper {

    @Select("""
            SELECT
                (SELECT COUNT(*) FROM sys_user WHERE deleted = 0) AS userCount,
                (SELECT COUNT(*) FROM sys_user WHERE deleted = 0 AND role = #{studentRole}) AS studentCount,
                (SELECT COUNT(*) FROM sys_user WHERE deleted = 0 AND role = #{teacherRole}) AS teacherCount,
                (SELECT COUNT(*) FROM course_info WHERE deleted = 0) AS courseCount,
                (SELECT COUNT(*) FROM course_info WHERE deleted = 0 AND status = #{publishedStatus}) AS publishedCount,
                (SELECT COUNT(*) FROM course_info WHERE deleted = 0 AND status = #{pendingStatus}) AS pendingCount,
                (SELECT COUNT(*) FROM course_info WHERE deleted = 0 AND status = #{draftStatus}) AS draftCount,
                (SELECT COUNT(*) FROM course_enrollment) AS enrollmentCount,
                (SELECT COUNT(*) FROM course_review) AS reviewCount,
                (SELECT COALESCE(SUM(amount), 0) FROM course_order WHERE status = #{paidStatus}) AS revenue
            """)
    Map<String, Object> adminSummary(@Param("studentRole") String studentRole,
                                     @Param("teacherRole") String teacherRole,
                                     @Param("publishedStatus") int publishedStatus,
                                     @Param("pendingStatus") int pendingStatus,
                                     @Param("draftStatus") int draftStatus,
                                     @Param("paidStatus") int paidStatus);
}
