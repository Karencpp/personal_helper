package com.personalhelper.health.controller;

import com.personalhelper.common.Result;
import com.personalhelper.health.entity.HealthRecord;
import com.personalhelper.health.service.HealthService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 健康档案 REST 控制器
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final HealthService healthService;

    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    @PostMapping
    public Result<HealthRecord> create(@RequestBody HealthRecord record) {
        return Result.ok(healthService.create(record));
    }

    @GetMapping("/{id}")
    public Result<HealthRecord> getById(@PathVariable Long id) {
        return Result.ok(healthService.getById(id));
    }

    @GetMapping("/date/{date}")
    public Result<HealthRecord> getByDate(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.ok(healthService.getByDate(date));
    }

    @GetMapping
    public Result<List<HealthRecord>> listAll() {
        return Result.ok(healthService.listAll());
    }

    @PutMapping("/{id}")
    public Result<HealthRecord> update(@PathVariable Long id, @RequestBody HealthRecord record) {
        record.setId(id);
        return Result.ok(healthService.update(record));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Long id) {
        healthService.deleteById(id);
        return Result.ok();
    }
}
