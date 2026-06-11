package com.personalhelper.todo.mapper;

import com.personalhelper.todo.entity.Todo;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 待办日程 Mapper 接口
 * <p>
 * 使用 MyBatis 注解方式操作数据库，无需 XML 映射文件。
 * 在白盒测试中，此接口会被 Mockito 打桩以隔离 MySQL。
 * </p>
 */
@Mapper
public interface TodoMapper {

    /** 新增一条待办任务，自动回写主键 */
    @Insert("INSERT INTO todo_item (title, priority, deadline, completed) "
            + "VALUES (#{title}, #{priority}, #{deadline}, #{completed})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Todo todo);

    /** 根据ID查询单条任务 */
    @Select("SELECT * FROM todo_item WHERE id = #{id}")
    Todo selectById(Long id);

    /** 查询全部任务（按截止时间升序） */
    @Select("SELECT * FROM todo_item ORDER BY deadline ASC")
    List<Todo> selectAll();

    /** 按完成状态筛选 */
    @Select("SELECT * FROM todo_item WHERE completed = #{completed} ORDER BY deadline ASC")
    List<Todo> selectByCompleted(Boolean completed);

    /** 更新任务（动态更新非空字段） */
    @Update("UPDATE todo_item SET title = #{title}, priority = #{priority}, "
            + "deadline = #{deadline}, completed = #{completed} WHERE id = #{id}")
    int update(Todo todo);

    /** 根据ID删除任务 */
    @Delete("DELETE FROM todo_item WHERE id = #{id}")
    int deleteById(Long id);
}
