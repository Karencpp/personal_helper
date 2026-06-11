package com.personalhelper.health.mapper;

import com.personalhelper.health.entity.HealthRecord;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 健康档案 Mapper 接口
 */
@Mapper
public interface HealthMapper {

    @Insert("INSERT INTO health_record (record_date, steps, sleep_hours, mood_note) "
            + "VALUES (#{recordDate}, #{steps}, #{sleepHours}, #{moodNote})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(HealthRecord record);

    @Select("SELECT * FROM health_record WHERE id = #{id}")
    HealthRecord selectById(Long id);

    @Select("SELECT * FROM health_record WHERE record_date = #{recordDate}")
    HealthRecord selectByDate(LocalDate recordDate);

    @Select("SELECT * FROM health_record ORDER BY record_date DESC")
    List<HealthRecord> selectAll();

    @Update("UPDATE health_record SET steps = #{steps}, sleep_hours = #{sleepHours}, "
            + "mood_note = #{moodNote} WHERE id = #{id}")
    int update(HealthRecord record);

    @Delete("DELETE FROM health_record WHERE id = #{id}")
    int deleteById(Long id);
}
