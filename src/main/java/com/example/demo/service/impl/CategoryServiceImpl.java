package com.example.demo.service.impl;

import com.example.demo.dto.CategoryDto;
import com.example.demo.entity.Category;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.service.CategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public Page<CategoryDto> getAllCategories(Pageable pageable) {
        Page<Category> categories = categoryRepository.findAll(pageable);
        return categories.map(this::convertToDto);
    }

    @Override
    public List<CategoryDto> getCategoryTree() {
        List<Category> allCategories = categoryRepository.findAll();
        
        // 构建分类映射
        Map<Long, Category> categoryMap = allCategories.stream()
                .collect(Collectors.toMap(Category::getId, category -> category));
        
        // 构建分类树
        List<CategoryDto> rootCategories = new ArrayList<>();
        for (Category category : allCategories) {
            if (category.getParentId() == null) {
                CategoryDto rootDto = convertToDto(category);
                buildCategoryTree(rootDto, categoryMap);
                rootCategories.add(rootDto);
            }
        }
        
        return rootCategories;
    }

    private void buildCategoryTree(CategoryDto parentDto, Map<Long, Category> categoryMap) {
        List<CategoryDto> children = new ArrayList<>();
        for (Category category : categoryMap.values()) {
            if (category.getParentId() != null && category.getParentId().equals(parentDto.getId())) {
                CategoryDto childDto = convertToDto(category);
                buildCategoryTree(childDto, categoryMap);
                children.add(childDto);
            }
        }
        // 可以在这里添加子分类到父分类
    }

    @Override
    public CategoryDto getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        return convertToDto(category);
    }

    @Override
    public CategoryDto createCategory(CategoryDto categoryDto) {
        Category category = new Category();
        BeanUtils.copyProperties(categoryDto, category);
        Category savedCategory = categoryRepository.save(category);
        return convertToDto(savedCategory);
    }

    @Override
    public CategoryDto updateCategory(Long id, CategoryDto categoryDto) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        BeanUtils.copyProperties(categoryDto, category);
        Category updatedCategory = categoryRepository.save(category);
        return convertToDto(updatedCategory);
    }

    @Override
    public void deleteCategory(Long id) {
        // 检查是否有子分类
        List<Category> subcategories = categoryRepository.findByParentId(id);
        if (!subcategories.isEmpty()) {
            throw new RuntimeException("Cannot delete category with subcategories");
        }
        categoryRepository.deleteById(id);
    }

    @Override
    public List<CategoryDto> getSubcategories(Long parentId) {
        List<Category> subcategories = categoryRepository.findByParentId(parentId);
        return subcategories.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private CategoryDto convertToDto(Category category) {
        CategoryDto dto = new CategoryDto();
        BeanUtils.copyProperties(category, dto);
        return dto;
    }
}