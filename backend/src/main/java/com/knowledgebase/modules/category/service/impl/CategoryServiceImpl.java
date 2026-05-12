package com.knowledgebase.modules.category.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.knowledgebase.common.exception.BusinessException;
import com.knowledgebase.common.exception.ErrorCode;
import com.knowledgebase.modules.category.entity.Category;
import com.knowledgebase.modules.category.mapper.CategoryMapper;
import com.knowledgebase.modules.category.service.CategoryService;
import com.knowledgebase.modules.category.vo.CategoryVO;
import com.knowledgebase.modules.note.entity.Note;
import com.knowledgebase.modules.note.mapper.NoteMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final NoteMapper noteMapper;

    @Override
    public List<CategoryVO> getUserCategoryTree(Long userId) {
        List<Category> categories = list(new LambdaQueryWrapper<Category>()
                .eq(Category::getUserId, userId)
                .orderByAsc(Category::getSortOrder));

        Map<Long, List<Category>> parentMap = categories.stream()
                .filter(c -> c.getParentId() != null && c.getParentId() > 0)
                .collect(Collectors.groupingBy(Category::getParentId));

        return categories.stream()
                .filter(c -> c.getParentId() == null || c.getParentId() == 0)
                .map(c -> buildVO(c, parentMap))
                .collect(Collectors.toList());
    }

    @Override
    public CategoryVO createCategory(Long userId, String name, Long parentId) {
        // Validate parent is level 1 only (parentId's parent must be 0)
        if (parentId != null && parentId > 0) {
            Category parent = categoryMapper.selectById(parentId);
            if (parent == null || !parent.getUserId().equals(userId)) {
                throw new BusinessException(ErrorCode.CATEGORY_NOT_FOUND);
            }
            if (parent.getParentId() != null && parent.getParentId() > 0) {
                throw new BusinessException(ErrorCode.CATEGORY_DEPTH_EXCEEDED);
            }
        }

        Category category = new Category();
        category.setUserId(userId);
        category.setCategoryName(name);
        category.setParentId(parentId != null ? parentId : 0L);
        save(category);

        return CategoryVO.builder()
                .id(category.getId())
                .name(category.getCategoryName())
                .parentId(category.getParentId())
                .sortOrder(category.getSortOrder())
                .children(new ArrayList<>())
                .build();
    }

    @Override
    public CategoryVO updateCategory(Long userId, Long categoryId, String name) {
        Category category = getById(categoryId);
        if (category == null || !category.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.CATEGORY_NOT_FOUND);
        }
        category.setCategoryName(name);
        updateById(category);
        return CategoryVO.builder()
                .id(category.getId())
                .name(category.getCategoryName())
                .parentId(category.getParentId())
                .build();
    }

    @Override
    public void deleteCategory(Long userId, Long categoryId) {
        Category category = getById(categoryId);
        if (category == null || !category.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.CATEGORY_NOT_FOUND);
        }
        // Check children
        long childCount = count(new LambdaQueryWrapper<Category>()
                .eq(Category::getParentId, categoryId));
        if (childCount > 0) {
            throw new BusinessException(ErrorCode.CATEGORY_HAS_CHILDREN);
        }
        // Check notes
        long noteCount = noteMapper.selectCount(new LambdaQueryWrapper<Note>()
                .eq(Note::getCategoryId, categoryId));
        if (noteCount > 0) {
            throw new BusinessException(ErrorCode.CATEGORY_HAS_NOTES);
        }
        removeById(categoryId);
    }

    private CategoryVO buildVO(Category category, Map<Long, List<Category>> parentMap) {
        List<CategoryVO> children = parentMap.getOrDefault(category.getId(), new ArrayList<>())
                .stream()
                .map(c -> CategoryVO.builder()
                        .id(c.getId())
                        .name(c.getCategoryName())
                        .parentId(c.getParentId())
                        .sortOrder(c.getSortOrder())
                        .children(new ArrayList<>())
                        .build())
                .collect(Collectors.toList());

        return CategoryVO.builder()
                .id(category.getId())
                .name(category.getCategoryName())
                .parentId(category.getParentId())
                .sortOrder(category.getSortOrder())
                .children(children)
                .build();
    }
}
