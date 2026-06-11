package com.personalhelper.diary.entity;

import java.time.LocalDateTime;

/**
 * 备忘日记实体类 — 对应 diary_entry 表
 */
public class Diary {

    private Long id;
    private String title;          // 标题
    private String content;        // 正文内容
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // ====== Getters & Setters ======
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
