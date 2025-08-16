package com.zeynepcocen.blog_website.dto;

import com.zeynepcocen.blog_website.entity.Article;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArticleDto {
    private Long id;
    private String title;
    private String content;
    private boolean premium;
    private String authorEmail;
    private String summary;
    private Long categoryId;

    public ArticleDto(Article article) {
        this.id = article.getId();
        this.title = article.getTitle();
        this.premium = article.isPremium();
        this.content = article.getContent();
        this.summary = article.getSummary();
        this.authorEmail = article.getAuthor().getEmail();
        this.categoryId = article.getCategory().getId();
    }

    public ArticleDto(Article article, boolean showContent) {
        this.id = article.getId();
        this.title = article.getTitle();
        this.premium = article.isPremium();
        this.content = showContent
                ? article.getContent()
                : (article.isPremium() ? "This content is for premium members only." : article.getContent());
        this.summary = article.getSummary();
        this.authorEmail = article.getAuthor().getEmail();
        this.categoryId = article.getCategory() != null ? article.getCategory().getId() : null;

    }
    public void setContentIfAllowed(String content) {//  // content her durumda dolmaz, service içinde set edilir
        this.content = content;
    }
}
