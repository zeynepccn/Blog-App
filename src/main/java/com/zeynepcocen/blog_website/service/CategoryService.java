package com.zeynepcocen.blog_website.service;

import com.zeynepcocen.blog_website.dto.CategoryArticleCountDto;
import com.zeynepcocen.blog_website.dto.CategoryDto;
import com.zeynepcocen.blog_website.entity.Category;
import com.zeynepcocen.blog_website.repository.ArticleRepository;
import com.zeynepcocen.blog_website.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;

    public List<CategoryDto> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(CategoryDto::new)
                .collect(Collectors.toList());
    }

    public CategoryDto getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found."));
        return new CategoryDto(category);
    }

    public List<CategoryDto> searchCategoryByKeyword(String keyword) {
        List<Category> categories = categoryRepository.searchByKeyword(keyword);
        return categories.stream()
                .map(CategoryDto::new)
                .collect(Collectors.toList());

    }
}
