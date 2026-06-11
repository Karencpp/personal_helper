package com.personalhelper.health.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 健康档案实体类 — 对应 health_record 表
 * <p>步数、睡眠时长、心情备注构成每日健康快照。</p>
 */
public class HealthRecord {

    private Long id;
    private LocalDate recordDate;     // 记录日期（唯一约束）
    private Integer steps;            // 步数（>= 0）
    private BigDecimal sleepHours;    // 睡眠时长（小时，0-24）
    private String moodNote;          // 心情备注
    private LocalDateTime createTime;

    // ====== Getters & Setters ======
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getRecordDate() { return recordDate; }
    public void setRecordDate(LocalDate recordDate) { this.recordDate = recordDate; }

    public Integer getSteps() { return steps; }
    public void setSteps(Integer steps) { this.steps = steps; }

    public BigDecimal getSleepHours() { return sleepHours; }
    public void setSleepHours(BigDecimal sleepHours) { this.sleepHours = sleepHours; }

    public String getMoodNote() { return moodNote; }
    public void setMoodNote(String moodNote) { this.moodNote = moodNote; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
