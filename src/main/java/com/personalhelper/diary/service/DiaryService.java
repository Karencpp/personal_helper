package com.personalhelper.diary.service;

import com.personalhelper.diary.entity.Diary;

import java.util.List;

/**
 * 备忘日记 Service 接口
 */
public interface DiaryService {

    Diary create(Diary diary);
    Diary getById(Long id);
    List<Diary> listAll();
    List<Diary> searchByKeyword(String keyword);
    Diary update(Diary diary);
    void deleteById(Long id);
}
