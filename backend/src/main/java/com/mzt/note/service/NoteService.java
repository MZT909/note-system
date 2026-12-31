package com.mzt.note.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mzt.note.common.BusinessException;
import com.mzt.note.common.PageResult;
import com.mzt.note.dto.NoteDTO;
import com.mzt.note.entity.Category;
import com.mzt.note.entity.Note;
import com.mzt.note.mapper.CategoryMapper;
import com.mzt.note.mapper.NoteMapper;
import com.mzt.note.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 便签服务：所有操作都会校验数据归属当前登录用户
 */
@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteMapper noteMapper;
    private final CategoryMapper categoryMapper;

    public PageResult<Note> page(Integer categoryId, String keyword, int pageNum, int pageSize) {
        Integer userId = UserContext.get();
        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<Note>().eq(Note::getUserId, userId);
        if (categoryId != null) {
            wrapper.eq(Note::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Note::getTitle, keyword).or().like(Note::getContent, keyword));
        }
        wrapper.orderByDesc(Note::getUpdateTime);
        Page<Note> page = noteMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page);
    }

    public Note getById(Integer id) {
        return getOwned(id);
    }

    public Note create(NoteDTO dto) {
        Integer userId = UserContext.get();
        checkCategory(dto.getCategoryId(), userId);

        LocalDateTime now = LocalDateTime.now();
        Note note = new Note();
        note.setUserId(userId);
        note.setCategoryId(dto.getCategoryId());
        note.setTitle(dto.getTitle());
        note.setContent(dto.getContent());
        note.setCreateTime(now);
        note.setUpdateTime(now);
        noteMapper.insert(note);
        return note;
    }

    public Note update(Integer id, NoteDTO dto) {
        Note note = getOwned(id);
        checkCategory(dto.getCategoryId(), note.getUserId());

        note.setCategoryId(dto.getCategoryId());
        note.setTitle(dto.getTitle());
        note.setContent(dto.getContent());
        note.setUpdateTime(LocalDateTime.now());
        noteMapper.updateById(note);
        return note;
    }

    public void delete(Integer id) {
        getOwned(id);
        noteMapper.deleteById(id);
    }

    private Note getOwned(Integer id) {
        Note note = noteMapper.selectById(id);
        if (note == null || !note.getUserId().equals(UserContext.get())) {
            throw new BusinessException(404, "便签不存在");
        }
        return note;
    }

    private void checkCategory(Integer categoryId, Integer userId) {
        if (categoryId == null) {
            return;
        }
        Category category = categoryMapper.selectById(categoryId);
        if (category == null || !category.getUserId().equals(userId)) {
            throw new BusinessException("分类不存在");
        }
    }
}
