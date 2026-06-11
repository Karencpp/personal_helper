package com.personalhelper.finance.mapper;

import com.personalhelper.finance.entity.FinanceRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 财务收支 Mapper 接口
 */
@Mapper
public interface FinanceMapper {

    @Insert("INSERT INTO finance_record (amount, type, category, record_date, note) "
            + "VALUES (#{amount}, #{type}, #{category}, #{recordDate}, #{note})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FinanceRecord record);

    @Select("SELECT * FROM finance_record WHERE id = #{id}")
    FinanceRecord selectById(Long id);

    @Select("SELECT * FROM finance_record ORDER BY record_date DESC")
    List<FinanceRecord> selectAll();

    @Select("SELECT * FROM finance_record WHERE type = #{type} ORDER BY record_date DESC")
    List<FinanceRecord> selectByType(String type);

    @Select("SELECT * FROM finance_record WHERE category = #{category} ORDER BY record_date DESC")
    List<FinanceRecord> selectByCategory(String category);

    @Update("UPDATE finance_record SET amount = #{amount}, type = #{type}, "
            + "category = #{category}, record_date = #{recordDate}, note = #{note} WHERE id = #{id}")
    int update(FinanceRecord record);

    @Delete("DELETE FROM finance_record WHERE id = #{id}")
    int deleteById(Long id);
}
