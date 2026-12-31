package com.mzt.note.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mzt.note.common.BusinessException;
import com.mzt.note.dto.CategoryDTO;
import com.mzt.note.entity.Category;
import com.mzt.note.entity.Note;
import com.mzt.note.mapper.CategoryMapper;
import com.mzt.note.mapper.NoteMapper;
import com.mzt.note.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryMapper categoryMapper;
    private final NoteMapper noteMapper;

    public List<Category> list() {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getUserId, UserContext.get())
                .orderByAsc(Category::getId));
    }

    public Category create(CategoryDTO dto) {
        Integer userId = UserContext.get();
        Long count = categoryMapper.selectCount(new LambdaQueryWrapper<Category>()
                .eq(Category::getUserId, userId)
                .eq(Category::getName, dto.getName()));
        if (count != null && count > 0) {
            throw new BusinessException("分类名称已存在");
        }

        Category category = new Category();
        category.setUserId(userId);
        category.setName(dto.getName());
        category.setCreateTime(LocalDateTime.now());
        categoryMapper.insert(category);
        return category;
    }

    public Category update(Integer id, CategoryDTO dto) {
        Category category = getOwned(id);
        Long count = categoryMapper.selectCount(new LambdaQueryWrapper<Category>()
                .eq(Category::getUserId, category.getUserId())
                .eq(Category::getName, dto.getName())
                .ne(Category::getId, id));
        if (count != null && count > 0) {
            throw new BusinessException("分类名称已存在");
        }
        category.setName(dto.getName());
        categoryMapper.updateById(category);
        return category;
    }

    public void delete(Integer id) {
        getOwned(id);
        Long noteCount = noteMapper.selectCount(new LambdaQueryWrapper<Note>()
                .eq(Note::getUserId, UserContext.get())
                .eq(Note::getCategoryId, id));
        if (noteCount != null && noteCount > 0) {
            throw new BusinessException("该分类下还有便签，请先移走或删除便签");
        }
        categoryMapper.deleteById(id);
    }

    private Category getOwned(Integer id) {
        Category category = categoryMapper.selectById(id);
        if (category == null || !category.getUserId().equals(UserContext.get())) {
            throw new BusinessException(404, "分类不存在");
        }
        return category;
    }
}
