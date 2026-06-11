package com.personalhelper.finance.service.impl;

import com.personalhelper.common.BusinessException;
import com.personalhelper.finance.entity.FinanceRecord;
import com.personalhelper.finance.mapper.FinanceMapper;
import com.personalhelper.finance.service.FinanceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * 财务收支 Service 实现类
 * <p>
 * 核心校验：金额不能为负数、收支类型必须合法、分类必须为预定义值。
 * </p>
 */
@Service
public class FinanceServiceImpl implements FinanceService {

    private static final Logger log = LoggerFactory.getLogger(FinanceServiceImpl.class);

    private static final Set<String> VALID_TYPES = Set.of("INCOME", "EXPENSE");
    private static final Set<String> VALID_CATEGORIES =
            Set.of("餐饮", "交通", "购物", "工资", "理财", "其他");

    private final FinanceMapper financeMapper;

    public FinanceServiceImpl(FinanceMapper financeMapper) {
        this.financeMapper = financeMapper;
    }

    @Override
    public FinanceRecord create(FinanceRecord record) {
        // 金额不能为 null
        if (record.getAmount() == null) {
            throw new BusinessException("FINANCE_AMOUNT_NULL", "金额不能为空");
        }
        // 金额不能为负数 — 财务系统中负金额没有业务语义
        if (record.getAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("FINANCE_AMOUNT_NEGATIVE",
                    "金额不能为负数，当前值: " + record.getAmount());
        }
        // 收支类型校验
        if (record.getType() == null || !VALID_TYPES.contains(record.getType().toUpperCase())) {
            throw new BusinessException("FINANCE_INVALID_TYPE",
                    "收支类型必须为 INCOME(收入) / EXPENSE(支出)");
        }
        record.setType(record.getType().toUpperCase());
        // 分类校验
        if (record.getCategory() == null || !VALID_CATEGORIES.contains(record.getCategory())) {
            throw new BusinessException("FINANCE_INVALID_CATEGORY",
                    "分类无效，合法值: " + String.join(", ", VALID_CATEGORIES));
        }
        // 日期校验
        if (record.getRecordDate() == null) {
            throw new BusinessException("FINANCE_DATE_NULL", "收支日期不能为空");
        }

        financeMapper.insert(record);
        log.info("新增财务记录成功: id={}, amount={}, type={}", record.getId(), record.getAmount(), record.getType());
        return record;
    }

    @Override
    public FinanceRecord getById(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException("FINANCE_INVALID_ID", "记录ID无效: " + id);
        }
        FinanceRecord record = financeMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("FINANCE_NOT_FOUND", "财务记录不存在，id=" + id);
        }
        return record;
    }

    @Override
    public List<FinanceRecord> listAll() {
        return financeMapper.selectAll();
    }

    @Override
    public List<FinanceRecord> listByType(String type) {
        if (type == null || !VALID_TYPES.contains(type.toUpperCase())) {
            throw new BusinessException("FINANCE_INVALID_TYPE", "查询类型无效: " + type);
        }
        return financeMapper.selectByType(type.toUpperCase());
    }

    @Override
    public List<FinanceRecord> listByCategory(String category) {
        return financeMapper.selectByCategory(category);
    }

    @Override
    public FinanceRecord update(FinanceRecord record) {
        getById(record.getId());
        if (record.getAmount() != null && record.getAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("FINANCE_AMOUNT_NEGATIVE", "金额不能为负数");
        }
        if (record.getType() != null) {
            if (!VALID_TYPES.contains(record.getType().toUpperCase())) {
                throw new BusinessException("FINANCE_INVALID_TYPE", "类型无效");
            }
            record.setType(record.getType().toUpperCase());
        }
        financeMapper.update(record);
        return getById(record.getId());
    }

    @Override
    public void deleteById(Long id) {
        getById(id);
        financeMapper.deleteById(id);
    }
}
