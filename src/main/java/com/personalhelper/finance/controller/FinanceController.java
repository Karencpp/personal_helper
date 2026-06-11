package com.personalhelper.finance.controller;

import com.personalhelper.common.Result;
import com.personalhelper.finance.entity.FinanceRecord;
import com.personalhelper.finance.service.FinanceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 财务收支 REST 控制器
 */
@RestController
@RequestMapping("/api/finance")
public class FinanceController {

    private final FinanceService financeService;

    public FinanceController(FinanceService financeService) {
        this.financeService = financeService;
    }

    @PostMapping
    public Result<FinanceRecord> create(@RequestBody FinanceRecord record) {
        return Result.ok(financeService.create(record));
    }

    @GetMapping("/{id}")
    public Result<FinanceRecord> getById(@PathVariable Long id) {
        return Result.ok(financeService.getById(id));
    }

    @GetMapping
    public Result<List<FinanceRecord>> listAll() {
        return Result.ok(financeService.listAll());
    }

    @GetMapping("/type/{type}")
    public Result<List<FinanceRecord>> listByType(@PathVariable String type) {
        return Result.ok(financeService.listByType(type));
    }

    @GetMapping("/category/{category}")
    public Result<List<FinanceRecord>> listByCategory(@PathVariable String category) {
        return Result.ok(financeService.listByCategory(category));
    }

    @PutMapping("/{id}")
    public Result<FinanceRecord> update(@PathVariable Long id, @RequestBody FinanceRecord record) {
        record.setId(id);
        return Result.ok(financeService.update(record));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Long id) {
        financeService.deleteById(id);
        return Result.ok();
    }
}
