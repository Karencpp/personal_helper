package com.personalhelper.health.service;

import com.personalhelper.health.entity.HealthRecord;

import java.util.List;

/**
 * 健康档案 Service 接口
 */
public interface HealthService {

    HealthRecord create(HealthRecord record);
    HealthRecord getById(Long id);
    HealthRecord getByDate(java.time.LocalDate date);
    List<HealthRecord> listAll();
    HealthRecord update(HealthRecord record);
    void deleteById(Long id);
}
