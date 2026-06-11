package com.personalhelper.finance.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 财务收支实体类 — 对应 finance_record 表
 * <p>金额使用 BigDecimal 而非 double，避免浮点精度问题。</p>
 */
public class FinanceRecord {

    private Long id;
    private BigDecimal amount;       // 金额（必须 >= 0）
    private String type;             // INCOME / EXPENSE
    private String category;         // 餐饮/交通/购物/工资/理财/其他
    private LocalDate recordDate;    // 收支日期
    private String note;             // 备注
    private LocalDateTime createTime;

    // ====== Getters & Setters ======
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public LocalDate getRecordDate() { return recordDate; }
    public void setRecordDate(LocalDate recordDate) { this.recordDate = recordDate; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
