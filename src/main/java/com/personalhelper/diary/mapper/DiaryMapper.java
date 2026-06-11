package com.personalhelper.diary.mapper;

import com.personalhelper.diary.entity.Diary;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 备忘日记 Mapper 接口
 */
@Mapper
public interface DiaryMapper {

    @Insert("INSERT INTO diary_entry (title, content) VALUES (#{title}, #{content})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Diary diary);

    @Select("SELECT * FROM diary_entry WHERE id = #{id}")
    Diary selectById(Long id);

    @Select("SELECT * FROM diary_entry ORDER BY update_time DESC")
    List<Diary> selectAll();

    @Select("SELECT * FROM diary_entry WHERE title LIKE CONCAT('%', #{keyword}, '%') "
            + "OR content LIKE CONCAT('%', #{keyword}, '%') ORDER BY update_time DESC")
    List<Diary> searchByKeyword(String keyword);

    @Update("UPDATE diary_entry SET title = #{title}, content = #{content} WHERE id = #{id}")
    int update(Diary diary);

    @Delete("DELETE FROM diary_entry WHERE id = #{id}")
    int deleteById(Long id);
}
