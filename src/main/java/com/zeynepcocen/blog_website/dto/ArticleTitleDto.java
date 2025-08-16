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
public class ArticleTitleDto {
    private Long id;
    private String title;
    private String summary;
    public ArticleTitleDto(Article article) {
        this.id = article.getId();
        this.title = article.getTitle();
        this.summary=article.getSummary();
    }
}
