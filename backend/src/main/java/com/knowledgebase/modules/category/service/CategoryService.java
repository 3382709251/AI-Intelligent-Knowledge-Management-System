package com.knowledgebase.modules.category.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.knowledgebase.modules.category.entity.Category;
import com.knowledgebase.modules.category.vo.CategoryVO;

import java.util.List;

public interface CategoryService extends IService<Category> {

    List<CategoryVO> getUserCategoryTree(Long userId);

    CategoryVO createCategory(Long userId, String name, Long parentId);

    CategoryVO updateCategory(Long userId, Long categoryId, String name);

    void deleteCategory(Long userId, Long categoryId);
}
