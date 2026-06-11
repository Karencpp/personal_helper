package com.personalhelper.todo.service;

import com.personalhelper.todo.entity.Todo;

import java.util.List;

/**
 * 待办日程 Service 接口
 * <p>
 * 面向接口编程：在白盒测试中仅需 mock 此接口即可隔离整个 Service 层；
 * 而在 Service 内部的白盒测试中，通过 mock TodoMapper 来隔离数据库。
 * </p>
 */
public interface TodoService {

    /**
     * 新增一条待办任务
     *
     * @param todo 待办实体（id 可空，由数据库生成）
     * @return 插入后的实体（含自增ID）
     * @throws com.personalhelper.common.BusinessException 当业务校验不通过时抛出
     */
    Todo create(Todo todo);

    /**
     * 根据ID查询（不存在时抛异常）
     *
     * @param id 主键
     * @return 待办实体
     * @throws com.personalhelper.common.BusinessException 当记录不存在时抛出
     */
    Todo getById(Long id);

    /** 查询全部 */
    List<Todo> listAll();

    /** 按完成状态筛选 */
    List<Todo> listByCompleted(Boolean completed);

    /** 更新任务 */
    Todo update(Todo todo);

    /** 删除任务 */
    void deleteById(Long id);
}
