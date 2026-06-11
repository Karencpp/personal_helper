package com.personalhelper.todo.service.impl;

import com.personalhelper.common.BusinessException;
import com.personalhelper.todo.entity.Todo;
import com.personalhelper.todo.mapper.TodoMapper;
import com.personalhelper.todo.service.TodoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * 待办日程 Service 实现类
 * <p>
 * 在 Service 层集中编写业务校验逻辑，确保所有业务规则在校验通过后才落库。
 * 这种设计使得单元测试可以在不启动数据库的情况下通过 mock TodoMapper 进行全面的白盒覆盖。
 * </p>
 */
@Service
public class TodoServiceImpl implements TodoService {

    private static final Logger log = LoggerFactory.getLogger(TodoServiceImpl.class);

    /** 合法的优先级值集合 — 用 Set 而非硬编码 if-else 便于以后扩展 */
    private static final Set<String> VALID_PRIORITIES = Set.of("HIGH", "MEDIUM", "LOW");

    private final TodoMapper todoMapper;

    /**
     * 构造器注入（优于 @Autowired 字段注入）：
     * 使得在单元测试中可以直接传入 mock 对象，无需启动 Spring 容器。
     */
    public TodoServiceImpl(TodoMapper todoMapper) {
        this.todoMapper = todoMapper;
    }

    @Override
    public Todo create(Todo todo) {
        // ===== 业务校验 =====

        // 1. 标题不能为空 — 否则任务没有语义
        if (todo.getTitle() == null || todo.getTitle().isBlank()) {
            throw new BusinessException("TODO_TITLE_EMPTY", "任务标题不能为空");
        }

        // 2. 标题长度限制 — 数据库字段为 VARCHAR(200)，防止溢出
        if (todo.getTitle().length() > 200) {
            throw new BusinessException("TODO_TITLE_TOO_LONG", "任务标题长度不能超过200个字符");
        }

        // 3. 优先级必须为合法枚举值 — 防止脏数据写入
        if (todo.getPriority() == null || !VALID_PRIORITIES.contains(todo.getPriority().toUpperCase())) {
            throw new BusinessException("TODO_INVALID_PRIORITY",
                    "优先级必须为 HIGH / MEDIUM / LOW 之一，当前值: " + todo.getPriority());
        }
        // 统一转大写存储，保证数据一致性
        todo.setPriority(todo.getPriority().toUpperCase());

        // 4. 截止日期不能为空
        if (todo.getDeadline() == null) {
            throw new BusinessException("TODO_DEADLINE_NULL", "截止日期不能为空");
        }

        // 5. 截止日期不能早于当前时间 — 不允许创建已过期的任务
        //    这是核心业务规则：过期的待办没有意义，应在创建阶段就拦截
        if (todo.getDeadline().isBefore(LocalDateTime.now())) {
            throw new BusinessException("TODO_DEADLINE_PAST",
                    "截止日期不能早于当前时间，当前时间: " + LocalDateTime.now());
        }

        // 6. 初始化 completed 为 false（新建任务默认未完成）
        if (todo.getCompleted() == null) {
            todo.setCompleted(false);
        }

        // ===== 持久化 =====
        todoMapper.insert(todo);
        log.info("创建待办任务成功: id={}, title={}", todo.getId(), todo.getTitle());
        return todo;
    }

    @Override
    public Todo getById(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException("TODO_INVALID_ID", "任务ID无效: " + id);
        }
        Todo todo = todoMapper.selectById(id);
        // 查询结果为空时主动抛出异常 — 让调用方明确感知"资源不存在"
        // 而不是返回 null，避免上层出现 NPE
        if (todo == null) {
            throw new BusinessException("TODO_NOT_FOUND", "待办任务不存在，id=" + id);
        }
        return todo;
    }

    @Override
    public List<Todo> listAll() {
        return todoMapper.selectAll();
    }

    @Override
    public List<Todo> listByCompleted(Boolean completed) {
        return todoMapper.selectByCompleted(completed);
    }

    @Override
    public Todo update(Todo todo) {
        // 先确认记录存在 — 防止更新不存在的记录时静默失败
        getById(todo.getId());

        // 复用 create 中的校验逻辑
        validateUpdateFields(todo);

        todoMapper.update(todo);
        log.info("更新待办任务成功: id={}", todo.getId());
        return getById(todo.getId());
    }

    @Override
    public void deleteById(Long id) {
        // 先确认记录存在
        getById(id);
        todoMapper.deleteById(id);
        log.info("删除待办任务成功: id={}", id);
    }

    /**
     * 更新时的字段校验（逻辑与创建类似，但允许部分字段不更新）
     */
    private void validateUpdateFields(Todo todo) {
        if (todo.getTitle() != null && todo.getTitle().isBlank()) {
            throw new BusinessException("TODO_TITLE_EMPTY", "任务标题不能为空");
        }
        if (todo.getTitle() != null && todo.getTitle().length() > 200) {
            throw new BusinessException("TODO_TITLE_TOO_LONG", "任务标题长度不能超过200个字符");
        }
        if (todo.getPriority() != null && !VALID_PRIORITIES.contains(todo.getPriority().toUpperCase())) {
            throw new BusinessException("TODO_INVALID_PRIORITY",
                    "优先级必须为 HIGH / MEDIUM / LOW 之一");
        }
        if (todo.getPriority() != null) {
            todo.setPriority(todo.getPriority().toUpperCase());
        }
        if (todo.getDeadline() != null && todo.getDeadline().isBefore(LocalDateTime.now())) {
            throw new BusinessException("TODO_DEADLINE_PAST",
                    "截止日期不能早于当前时间");
        }
    }
}
