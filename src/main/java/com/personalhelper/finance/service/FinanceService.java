package com.personalhelper.finance.service;

import com.personalhelper.finance.entity.FinanceRecord;

import java.util.List;

/**
 * 财务收支 Service 接口
 */
public interface FinanceService {

    FinanceRecord create(FinanceRecord record);
    FinanceRecord getById(Long id);
    List<FinanceRecord> listAll();
    List<FinanceRecord> listByType(String type);
    List<FinanceRecord> listByCategory(String category);
    FinanceRecord update(FinanceRecord record);
    void deleteById(Long id);
}
