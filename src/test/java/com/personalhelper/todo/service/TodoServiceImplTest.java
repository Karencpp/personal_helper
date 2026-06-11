package com.personalhelper.todo.service;

import com.personalhelper.common.BusinessException;
import com.personalhelper.todo.entity.Todo;
import com.personalhelper.todo.mapper.TodoMapper;
import com.personalhelper.todo.service.impl.TodoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * TodoServiceImpl 白盒单元测试
 *
 * <p>使用 Mockito 对 TodoMapper 进行打桩，彻底隔离 MySQL 数据库，
 * 在纯内存环境中测试 Service 层的全部业务逻辑分支。</p>
 *
 * <p>测试结构：Given → When → Then，每个用例使用 @DisplayName 标注测试目的。</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("待办日程 Service 层单元测试")
class TodoServiceImplTest {

    @Mock
    private TodoMapper todoMapper;          // 打桩对象，模拟数据库操作

    @InjectMocks
    private TodoServiceImpl todoService;     // 被测对象，mockMapper 自动注入

    // ====== 测试用的公共数据 ======
    private Todo validTodo;

    @BeforeEach
    void setUp() {
        // 构造一个合法的待办任务，作为各测试的基线数据
        validTodo = new Todo();
        validTodo.setTitle("完成软件测试实验报告");
        validTodo.setPriority("HIGH");
        validTodo.setDeadline(LocalDateTime.now().plusDays(3)); // 3天后截止
        validTodo.setCompleted(false);
    }

    // ==================================================================
    // 一、create() — 新增待办任务
    // ==================================================================

    @Nested
    @DisplayName("create 方法 - 新增待办任务")
    class CreateTests {

        @Test
        @DisplayName("【正常分支】新增一个合法的待办任务")
        void shouldCreateTodoSuccessfully_WhenDataIsValid() {
            // ===== Given: 准备合法数据并打桩 =====
            // 模拟 Mapper 插入操作：给返回的实体设置自增ID
            doAnswer(invocation -> {
                Todo todo = invocation.getArgument(0);
                todo.setId(1L);   // 模拟数据库返回的自增 ID
                return 1;
            }).when(todoMapper).insert(any(Todo.class));

            // ===== When: 调用 create 方法 =====
            Todo created = todoService.create(validTodo);

            // ===== Then: 验证结果 =====
            assertThat(created).isNotNull();
            assertThat(created.getId()).isEqualTo(1L);     // ID 被回写
            assertThat(created.getTitle()).isEqualTo("完成软件测试实验报告");
            assertThat(created.getPriority()).isEqualTo("HIGH");
            assertThat(created.getCompleted()).isFalse();   // 默认未完成
            // 验证 Mapper.insert 确实被调用了一次
            verify(todoMapper, times(1)).insert(any(Todo.class));
        }

        @Test
        @DisplayName("【校验分支】标题为空时抛出 BusinessException")
        void shouldThrowException_WhenTitleIsEmpty() {
            // ===== Given: 标题为空字符串 =====
            validTodo.setTitle("   "); // 空白字符串

            // ===== When & Then: 断言抛出业务异常 =====
            assertThatThrownBy(() -> todoService.create(validTodo))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("任务标题不能为空");
            // 验证校验失败后不会调用 Mapper
            verify(todoMapper, never()).insert(any());
        }

        @Test
        @DisplayName("【校验分支】标题超过200字符时抛出 BusinessException")
        void shouldThrowException_WhenTitleExceedsMaxLength() {
            // ===== Given: 标题超过200字符 =====
            validTodo.setTitle("A".repeat(201));

            // ===== When & Then =====
            assertThatThrownBy(() -> todoService.create(validTodo))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("任务标题长度不能超过200个字符");
            verify(todoMapper, never()).insert(any());
        }

        @Test
        @DisplayName("【校验分支】优先级为非法值时抛出 BusinessException")
        void shouldThrowException_WhenPriorityIsInvalid() {
            // ===== Given: 优先级为非法值 =====
            validTodo.setPriority("CRITICAL"); // 不是 HIGH/MEDIUM/LOW

            // ===== When & Then =====
            assertThatThrownBy(() -> todoService.create(validTodo))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("优先级必须为 HIGH / MEDIUM / LOW");
            verify(todoMapper, never()).insert(any());
        }

        @Test
        @DisplayName("【校验分支】优先级为 null 时抛出 BusinessException")
        void shouldThrowException_WhenPriorityIsNull() {
            validTodo.setPriority(null);

            assertThatThrownBy(() -> todoService.create(validTodo))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("优先级必须为 HIGH / MEDIUM / LOW");
        }

        @Test
        @DisplayName("【校验分支】优先级大小写不敏感 — 'high' 应转为 'HIGH'")
        void shouldNormalizePriorityToUpperCase() {
            // ===== Given: 小写优先级 =====
            validTodo.setPriority("high");
            doAnswer(inv -> {
                Todo t = inv.getArgument(0);
                t.setId(1L);
                return 1;
            }).when(todoMapper).insert(any(Todo.class));

            // ===== When =====
            Todo created = todoService.create(validTodo);

            // ===== Then: 优先级被统一转大写存储 =====
            assertThat(created.getPriority()).isEqualTo("HIGH");
        }

        @Test
        @DisplayName("【校验分支】截止日期为 null 时抛出 BusinessException")
        void shouldThrowException_WhenDeadlineIsNull() {
            // ===== Given: 截止日期为 null =====
            validTodo.setDeadline(null);

            // ===== When & Then =====
            assertThatThrownBy(() -> todoService.create(validTodo))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("截止日期不能为空");
            verify(todoMapper, never()).insert(any());
        }

        @Test
        @DisplayName("【校验分支 - 核心】截止日期早于当前时间时抛出 BusinessException")
        void shouldThrowException_WhenDeadlineIsInThePast() {
            // ===== Given: 截止日期设为过去的时间 =====
            // 这是核心业务规则：不允许创建已过期的待办任务
            validTodo.setDeadline(LocalDateTime.now().minusDays(1)); // 昨天

            // ===== When & Then =====
            assertThatThrownBy(() -> todoService.create(validTodo))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("截止日期不能早于当前时间");
            // 校验失败，Mapper 不应该被调用
            verify(todoMapper, never()).insert(any());
        }

        @Test
        @DisplayName("【边界值】completed 为 null 时默认设为 false")
        void shouldDefaultCompletedToFalse_WhenNull() {
            // ===== Given: completed 为 null =====
            validTodo.setCompleted(null);
            doAnswer(inv -> {
                Todo t = inv.getArgument(0);
                t.setId(2L);
                return 1;
            }).when(todoMapper).insert(any(Todo.class));

            // ===== When =====
            Todo created = todoService.create(validTodo);

            // ===== Then: 默认值为 false =====
            assertThat(created.getCompleted()).isFalse();
        }
    }

    // ==================================================================
    // 二、getById() — 按ID查询
    // ==================================================================

    @Nested
    @DisplayName("getById 方法 - 按ID查询")
    class GetByIdTests {

        @Test
        @DisplayName("【正常分支】查询已存在的任务")
        void shouldReturnTodo_WhenIdExists() {
            // ===== Given: Mapper 返回一个已存在的任务 =====
            Todo existing = new Todo();
            existing.setId(1L);
            existing.setTitle("复习软件测试");
            existing.setPriority("MEDIUM");
            existing.setDeadline(LocalDateTime.now().plusDays(1));
            existing.setCompleted(false);
            when(todoMapper.selectById(1L)).thenReturn(existing);

            // ===== When =====
            Todo found = todoService.getById(1L);

            // ===== Then =====
            assertThat(found).isNotNull();
            assertThat(found.getId()).isEqualTo(1L);
            assertThat(found.getTitle()).isEqualTo("复习软件测试");
        }

        @Test
        @DisplayName("【异常分支 - 核心】查询不存在的任务时抛出 BusinessException")
        void shouldThrowException_WhenIdNotFound() {
            // ===== Given: Mapper 查询返回 null（记录不存在） =====
            when(todoMapper.selectById(999L)).thenReturn(null);

            // ===== When & Then: 应抛出业务异常而非返回 null =====
            // 这样做的原因：要求上层调用方明确感知"资源不存在"，
            // 而不是收到 null 后产生难以排查的 NPE
            assertThatThrownBy(() -> todoService.getById(999L))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("待办任务不存在")
                    .hasMessageContaining("999");
            // 确认 Mapper 确实被调用了一次
            verify(todoMapper, times(1)).selectById(999L);
        }

        @Test
        @DisplayName("【校验分支】id 为 null 或 <= 0 时抛出异常")
        void shouldThrowException_WhenIdIsInvalid() {
            assertThatThrownBy(() -> todoService.getById(null))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("任务ID无效");
            assertThatThrownBy(() -> todoService.getById(0L))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("任务ID无效");
            assertThatThrownBy(() -> todoService.getById(-1L))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("任务ID无效");
            // 无效 ID 直接拦截，不应调用 Mapper
            verify(todoMapper, never()).selectById(any());
        }
    }

    // ==================================================================
    // 三、listAll() & listByCompleted()
    // ==================================================================

    @Nested
    @DisplayName("查询列表方法")
    class ListTests {

        @Test
        @DisplayName("【正常分支】查询全部任务列表")
        void shouldReturnAllTodos() {
            when(todoMapper.selectAll()).thenReturn(java.util.List.of(validTodo));

            var result = todoService.listAll();

            assertThat(result).hasSize(1);
        }

        @Test
        @DisplayName("【正常分支】按完成状态筛选")
        void shouldReturnByCompletedStatus() {
            when(todoMapper.selectByCompleted(false)).thenReturn(java.util.List.of(validTodo));

            var result = todoService.listByCompleted(false);

            assertThat(result).hasSize(1);
        }
    }

    // ==================================================================
    // 四、update() — 更新任务
    // ==================================================================

    @Nested
    @DisplayName("update 方法 - 更新任务")
    class UpdateTests {

        @Test
        @DisplayName("【正常分支】更新已存在的任务")
        void shouldUpdateSuccessfully() {
            // ===== Given: 已有任务存在 =====
            Todo existing = new Todo();
            existing.setId(1L);
            existing.setTitle("旧标题");
            existing.setPriority("LOW");
            existing.setDeadline(LocalDateTime.now().plusDays(2));
            existing.setCompleted(false);

            // 更新后的数据
            Todo updated = new Todo();
            updated.setId(1L);
            updated.setTitle("新标题");
            updated.setPriority("HIGH");
            updated.setDeadline(LocalDateTime.now().plusDays(5));
            updated.setCompleted(true);

            // selectById 先返回旧数据（getById 校验存在性），再返回更新后的数据
            when(todoMapper.selectById(1L)).thenReturn(existing).thenReturn(updated);
            // update 返回 int，不能用 doNothing()
            when(todoMapper.update(any(Todo.class))).thenReturn(1);

            Todo updateData = new Todo();
            updateData.setId(1L);
            updateData.setTitle("新标题");
            updateData.setPriority("HIGH");
            updateData.setDeadline(LocalDateTime.now().plusDays(5));
            updateData.setCompleted(true);

            // ===== When =====
            Todo result = todoService.update(updateData);

            // ===== Then =====
            assertThat(result.getTitle()).isEqualTo("新标题");
            assertThat(result.getPriority()).isEqualTo("HIGH");
            verify(todoMapper).update(any(Todo.class));
        }

        @Test
        @DisplayName("【异常分支】更新不存在的任务时抛出 BusinessException")
        void shouldThrowException_WhenUpdatingNonExistentTodo() {
            when(todoMapper.selectById(99L)).thenReturn(null);

            Todo updateData = new Todo();
            updateData.setId(99L);
            updateData.setTitle("不存在");

            assertThatThrownBy(() -> todoService.update(updateData))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("待办任务不存在");
            verify(todoMapper, never()).update(any());
        }
    }

    // ==================================================================
    // 五、deleteById() — 删除任务
    // ==================================================================

    @Nested
    @DisplayName("deleteById 方法 - 删除任务")
    class DeleteTests {

        @Test
        @DisplayName("【正常分支】删除已存在的任务")
        void shouldDeleteSuccessfully_WhenIdExists() {
            when(todoMapper.selectById(1L)).thenReturn(validTodo);
            when(todoMapper.deleteById(1L)).thenReturn(1); // deleteById 返回 int

            todoService.deleteById(1L);

            verify(todoMapper).deleteById(1L);
        }

        @Test
        @DisplayName("【异常分支】删除不存在的任务时抛出 BusinessException")
        void shouldThrowException_WhenDeletingNonExistentTodo() {
            when(todoMapper.selectById(99L)).thenReturn(null);

            assertThatThrownBy(() -> todoService.deleteById(99L))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("待办任务不存在");
            // 记录不存在时应提前终止，不执行删除操作
            verify(todoMapper, never()).deleteById(any());
        }
    }
}
