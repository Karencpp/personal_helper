package com.personalhelper.diary.service.impl;

import com.personalhelper.common.BusinessException;
import com.personalhelper.diary.entity.Diary;
import com.personalhelper.diary.mapper.DiaryMapper;
import com.personalhelper.diary.service.DiaryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 备忘日记 Service 实现类
 * <p>
 * 校验规则：标题不能为空、正文不能为空、标题长度限制。
 * </p>
 */
@Service
public class DiaryServiceImpl implements DiaryService {

    private static final Logger log = LoggerFactory.getLogger(DiaryServiceImpl.class);

    private final DiaryMapper diaryMapper;

    public DiaryServiceImpl(DiaryMapper diaryMapper) {
        this.diaryMapper = diaryMapper;
    }

    @Override
    public Diary create(Diary diary) {
        // 标题校验
        if (diary.getTitle() == null || diary.getTitle().isBlank()) {
            throw new BusinessException("DIARY_TITLE_EMPTY", "日记标题不能为空");
        }
        if (diary.getTitle().length() > 200) {
            throw new BusinessException("DIARY_TITLE_TOO_LONG", "标题长度不能超过200个字符");
        }
        // 正文校验 — 日记没有内容就没有记录价值
        if (diary.getContent() == null || diary.getContent().isBlank()) {
            throw new BusinessException("DIARY_CONTENT_EMPTY", "日记内容不能为空");
        }

        diaryMapper.insert(diary);
        log.info("新增日记成功: id={}, title={}", diary.getId(), diary.getTitle());
        return diary;
    }

    @Override
    public Diary getById(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException("DIARY_INVALID_ID", "日记ID无效: " + id);
        }
        Diary diary = diaryMapper.selectById(id);
        if (diary == null) {
            throw new BusinessException("DIARY_NOT_FOUND", "日记不存在，id=" + id);
        }
        return diary;
    }

    @Override
    public List<Diary> listAll() {
        return diaryMapper.selectAll();
    }

    @Override
    public List<Diary> searchByKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new BusinessException("DIARY_KEYWORD_EMPTY", "搜索关键词不能为空");
        }
        return diaryMapper.searchByKeyword(keyword);
    }

    @Override
    public Diary update(Diary diary) {
        getById(diary.getId());
        if (diary.getTitle() != null && diary.getTitle().isBlank()) {
            throw new BusinessException("DIARY_TITLE_EMPTY", "日记标题不能为空");
        }
        if (diary.getTitle() != null && diary.getTitle().length() > 200) {
            throw new BusinessException("DIARY_TITLE_TOO_LONG", "标题长度不能超过200个字符");
        }
        if (diary.getContent() != null && diary.getContent().isBlank()) {
            throw new BusinessException("DIARY_CONTENT_EMPTY", "日记内容不能为空");
        }
        diaryMapper.update(diary);
        return getById(diary.getId());
    }

    @Override
    public void deleteById(Long id) {
        getById(id);
        diaryMapper.deleteById(id);
    }
}
