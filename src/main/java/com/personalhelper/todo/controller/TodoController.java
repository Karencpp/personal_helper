package com.personalhelper.todo.controller;

import com.personalhelper.common.Result;
import com.personalhelper.todo.entity.Todo;
import com.personalhelper.todo.service.TodoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 待办日程 REST 控制器
 */
@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @PostMapping
    public Result<Todo> create(@RequestBody Todo todo) {
        return Result.ok(todoService.create(todo));
    }

    @GetMapping("/{id}")
    public Result<Todo> getById(@PathVariable Long id) {
        return Result.ok(todoService.getById(id));
    }

    @GetMapping
    public Result<List<Todo>> listAll() {
        return Result.ok(todoService.listAll());
    }

    @GetMapping("/completed/{completed}")
    public Result<List<Todo>> listByCompleted(@PathVariable Boolean completed) {
        return Result.ok(todoService.listByCompleted(completed));
    }

    @PutMapping("/{id}")
    public Result<Todo> update(@PathVariable Long id, @RequestBody Todo todo) {
        todo.setId(id);
        return Result.ok(todoService.update(todo));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Long id) {
        todoService.deleteById(id);
        return Result.ok();
    }
}
