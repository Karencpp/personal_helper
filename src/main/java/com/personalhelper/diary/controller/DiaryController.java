package com.personalhelper.diary.controller;

import com.personalhelper.common.Result;
import com.personalhelper.diary.entity.Diary;
import com.personalhelper.diary.service.DiaryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 备忘日记 REST 控制器
 */
@RestController
@RequestMapping("/api/diary")
public class DiaryController {

    private final DiaryService diaryService;

    public DiaryController(DiaryService diaryService) {
        this.diaryService = diaryService;
    }

    @PostMapping
    public Result<Diary> create(@RequestBody Diary diary) {
        return Result.ok(diaryService.create(diary));
    }

    @GetMapping("/{id}")
    public Result<Diary> getById(@PathVariable Long id) {
        return Result.ok(diaryService.getById(id));
    }

    @GetMapping
    public Result<List<Diary>> listAll() {
        return Result.ok(diaryService.listAll());
    }

    @GetMapping("/search")
    public Result<List<Diary>> search(@RequestParam String keyword) {
        return Result.ok(diaryService.searchByKeyword(keyword));
    }

    @PutMapping("/{id}")
    public Result<Diary> update(@PathVariable Long id, @RequestBody Diary diary) {
        diary.setId(id);
        return Result.ok(diaryService.update(diary));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Long id) {
        diaryService.deleteById(id);
        return Result.ok();
    }
}
