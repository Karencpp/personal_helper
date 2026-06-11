package com.personalhelper.health.service.impl;

import com.personalhelper.common.BusinessException;
import com.personalhelper.health.entity.HealthRecord;
import com.personalhelper.health.mapper.HealthMapper;
import com.personalhelper.health.service.HealthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 健康档案 Service 实现类
 * <p>
 * 校验规则：步数不能为负、睡眠时长在 0-24 小时之间、心情备注不能过长。
 * </p>
 */
@Service
public class HealthServiceImpl implements HealthService {

    private static final Logger log = LoggerFactory.getLogger(HealthServiceImpl.class);

    private final HealthMapper healthMapper;

    public HealthServiceImpl(HealthMapper healthMapper) {
        this.healthMapper = healthMapper;
    }

    @Override
    public HealthRecord create(HealthRecord record) {
        // 步数不能为 null 且不能为负数 — 步数是健康指标，负数无意义
        if (record.getSteps() == null) {
            throw new BusinessException("HEALTH_STEPS_NULL", "步数不能为空");
        }
        if (record.getSteps() < 0) {
            throw new BusinessException("HEALTH_STEPS_NEGATIVE", "步数不能为负数，当前值: " + record.getSteps());
        }
        // 睡眠时长校验: 0 ~ 24 小时
        if (record.getSleepHours() == null) {
            throw new BusinessException("HEALTH_SLEEP_NULL", "睡眠时长不能为空");
        }
        if (record.getSleepHours().compareTo(BigDecimal.ZERO) < 0
                || record.getSleepHours().compareTo(new BigDecimal("24")) > 0) {
            throw new BusinessException("HEALTH_SLEEP_RANGE",
                    "睡眠时长必须在 0-24 小时之间，当前值: " + record.getSleepHours());
        }
        // 心情备注长度限制
        if (record.getMoodNote() != null && record.getMoodNote().length() > 500) {
            throw new BusinessException("HEALTH_MOOD_TOO_LONG", "心情备注不能超过500个字符");
        }
        // 记录日期默认为当天
        if (record.getRecordDate() == null) {
            record.setRecordDate(LocalDate.now());
        }

        healthMapper.insert(record);
        log.info("新增健康记录成功: id={}, date={}", record.getId(), record.getRecordDate());
        return record;
    }

    @Override
    public HealthRecord getById(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException("HEALTH_INVALID_ID", "记录ID无效: " + id);
        }
        HealthRecord record = healthMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("HEALTH_NOT_FOUND", "健康记录不存在，id=" + id);
        }
        return record;
    }

    @Override
    public HealthRecord getByDate(LocalDate date) {
        if (date == null) {
            throw new BusinessException("HEALTH_DATE_NULL", "查询日期不能为空");
        }
        return healthMapper.selectByDate(date);
    }

    @Override
    public List<HealthRecord> listAll() {
        return healthMapper.selectAll();
    }

    @Override
    public HealthRecord update(HealthRecord record) {
        getById(record.getId());
        if (record.getSteps() != null && record.getSteps() < 0) {
            throw new BusinessException("HEALTH_STEPS_NEGATIVE", "步数不能为负数");
        }
        if (record.getSleepHours() != null
                && (record.getSleepHours().compareTo(BigDecimal.ZERO) < 0
                    || record.getSleepHours().compareTo(new BigDecimal("24")) > 0)) {
            throw new BusinessException("HEALTH_SLEEP_RANGE", "睡眠时长必须在 0-24 小时之间");
        }
        healthMapper.update(record);
        return getById(record.getId());
    }

    @Override
    public void deleteById(Long id) {
        getById(id);
        healthMapper.deleteById(id);
    }
}
