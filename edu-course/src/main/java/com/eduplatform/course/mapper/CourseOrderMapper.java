package com.eduplatform.course.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eduplatform.course.entity.CourseOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CourseOrderMapper extends BaseMapper<CourseOrder> {
}