package com.zeynepcocen.blog_website.repository;

import com.zeynepcocen.blog_website.dto.CategoryArticleCountDto;
import com.zeynepcocen.blog_website.entity.Article;
import com.zeynepcocen.blog_website.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
    List<Article> findAllByAuthor(User author);
    List<Article> findAllByAuthorId(Long authorId);
    @Query("SELECT a FROM Article a ORDER BY a.viewCount DESC")
    List<Article> findTopViewedArticles();
    @Query("SELECT new com.zeynepcocen.blog_website.dto.CategoryArticleCountDto(c.name, COUNT(a)) " +
            "FROM Article a JOIN a.category c " +
            "WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "GROUP BY c.name")
    List<CategoryArticleCountDto> getArticleCountPerCategory(@Param("keyword") String keyword);

    @Query("SELECT a FROM Article a WHERE a.category.id = :categoryId ORDER BY a.viewCount DESC")
    Page<Article> findByCategoryOrderByViewCountDesc(@Param("categoryId") Long categoryId, Pageable pageable);


}
