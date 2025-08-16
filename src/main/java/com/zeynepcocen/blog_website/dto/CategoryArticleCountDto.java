package com.zeynepcocen.blog_website.dto;

public class CategoryArticleCountDto {
    private String categoryName;
    private Long articleCount;

    public CategoryArticleCountDto(String categoryName, Long articleCount) {
        this.categoryName = categoryName;
        this.articleCount = articleCount;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public Long getArticleCount() {
        return articleCount;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public void setArticleCount(Long articleCount) {
        this.articleCount = articleCount;
    }
}
