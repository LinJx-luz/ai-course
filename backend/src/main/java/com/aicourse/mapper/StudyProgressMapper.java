package com.aicourse.mapper;

import com.aicourse.entity.StudyProgress;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface StudyProgressMapper extends BaseMapper<StudyProgress> {

    @Select("SELECT SUM(study_time) FROM study_progress WHERE user_id = #{userId}")
    Integer getTotalStudyTime(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM study_progress WHERE user_id = #{userId} AND status = 2")
    Integer getCompletedCount(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM study_progress WHERE user_id = #{userId} AND small_module_id = #{smallModuleId} AND status = 2 AND knowledge_point_id IS NOT NULL")
    Integer getCompletedCountByModule(@Param("userId") Long userId, @Param("smallModuleId") Long smallModuleId);
}
