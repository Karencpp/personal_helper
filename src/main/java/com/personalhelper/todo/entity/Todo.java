package com.personalhelper.todo.entity;

import java.time.LocalDateTime;

/**
 * 待办日程实体类
 * <p>
 * 对应数据库表 todo_item，每个字段通过 MyBatis 的
 * map-underscore-to-camel-case 自动映射。
 * </p>
 */
public class Todo {

    private Long id;
    private String title;
    private String priority;   // HIGH / MEDIUM / LOW
    private LocalDateTime deadline;
    private Boolean completed; // false=未完成, true=已完成
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // ====== Getters & Setters ======

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public LocalDateTime getDeadline() { return deadline; }
    public void setDeadline(LocalDateTime deadline) { this.deadline = deadline; }

    public Boolean getCompleted() { return completed; }
    public void setCompleted(Boolean completed) { this.completed = completed; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    @Override
    public String toString() {
        return "Todo{id=" + id + ", title='" + title + "', priority=" + priority
                + ", deadline=" + deadline + ", completed=" + completed + '}';
    }
}
