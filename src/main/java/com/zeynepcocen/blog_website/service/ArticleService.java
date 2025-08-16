package com.zeynepcocen.blog_website.service;

import com.zeynepcocen.blog_website.config.AppConstant;
import com.zeynepcocen.blog_website.dto.ArticleDto;
import com.zeynepcocen.blog_website.dto.ArticleTitleDto;
import com.zeynepcocen.blog_website.dto.CategoryArticleCountDto;
import com.zeynepcocen.blog_website.entity.Article;
import com.zeynepcocen.blog_website.entity.Category;
import com.zeynepcocen.blog_website.entity.User;
import com.zeynepcocen.blog_website.repository.ArticleRepository;
import com.zeynepcocen.blog_website.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ArticleService {
    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;


    private boolean hasRole(User user, String roleName) {
        return user.getAuthoritySet().stream()
                .anyMatch(role -> role.getAuthority().equals(roleName));
    }

    public ArticleDto create(ArticleDto dto, User author) {
        log.info("categoryId: {}", dto.getCategoryId());
        if (!hasRole(author, AppConstant.ROLE_WRITER)) {
            throw new RuntimeException("User is not a writer");
        }
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Article article = Article.builder()
                .title(dto.getTitle())
                .content(dto.getContent())
                .premium(dto.isPremium())
                .author(author)
                .summary(dto.getSummary())
                .category(category)
                .build();
        return new ArticleDto(articleRepository.save(article));
    }

    public List<ArticleTitleDto> getTitleArticles() {
        return articleRepository.findAll()
                .stream()
                .map(ArticleTitleDto::new)
                .toList();
    }

    public ArticleDto getArticleById(Long id, User currentUser) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article not found"));
        Integer currentCount = article.getViewCount();
        article.setViewCount(currentCount != null ? currentCount + 1 : 1);
        articleRepository.save(article);
        ArticleDto dto = new ArticleDto(article);
        if (!article.isPremium() || currentUser.isPremium()) {
            dto.setContentIfAllowed(article.getContent());
        } else {
            throw new RuntimeException("User is not premium");
        }
        return dto;
    }

    public void deleteArticleById(Long id, User currentUser) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article not found"));
        boolean isAdmin = hasRole(currentUser, AppConstant.ROLE_ADMIN);
        boolean isAuthor = article.getAuthor().getId().equals(currentUser.getId());
        if (!isAdmin && !isAuthor) {
            throw new RuntimeException("You do not have permission to delete this article.");
        }
        articleRepository.delete(article);
    }

    public ArticleDto upgradeArticle(Long id, ArticleDto articleDto, User currentUser) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article not found"));
        boolean isAdmin = hasRole(currentUser, AppConstant.ROLE_ADMIN);
        boolean isAuthor = article.getAuthor().getId().equals(currentUser.getId());
        if (!(isAdmin || isAuthor)) {
            throw new RuntimeException("You do not have permission to upgrade this article.");
        }
        article.setTitle(articleDto.getTitle());
        article.setContent(articleDto.getContent());
        article.setPremium(articleDto.isPremium());
        return new ArticleDto(articleRepository.save(article));
    }

    public List<ArticleDto> getArticlesByName(String name) {
        Category category = categoryRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Category not found."));
        List<Article> articles = category.getArticles();
        return articles.stream()
                .map(ArticleDto::new)
                .collect(Collectors.toList());
    }
    public List<ArticleDto> getMyArticles(User currentUser) {
        List<Article> articles = articleRepository.findAllByAuthor(currentUser);
        return articles.stream()
                .map(ArticleDto::new)
                .toList();
    }

    public List<ArticleDto> getArticlesByWriter(Long writerId, User currentUser) {
        boolean isPremium = currentUser.isPremium();
        List<Article> articles = articleRepository.findAllByAuthorId(writerId);
        return articles.stream()
                .filter(article -> !article.isPremium() || isPremium)//"premium olmayanları her kullanıcı görebilsin, premium olanları sadece premium kullanıcılar görebilsin"
                .map(ArticleDto::new)
                .toList();
    }

    public List<ArticleDto> getTopViewedArticles(User currentUser) {
        boolean isPremiumUser = currentUser != null && currentUser.isPremium();
        return articleRepository.findTopViewedArticles()
                .stream()
                .map(article -> {
                    boolean showContent = !article.isPremium() || isPremiumUser;
                    return new ArticleDto(article, showContent);
                })
                .toList();
    }
    public List<ArticleDto> getTopArticlesByCategory(Long categoryId, Pageable pageable, User currentUser) {
        boolean isPremiumUser = currentUser.isPremium();

        return articleRepository.findByCategoryOrderByViewCountDesc(categoryId, pageable)
                .stream()
                .map(article -> {
                    boolean showContent = !article.isPremium() || isPremiumUser;
                    return new ArticleDto(article, showContent);
                })
                .toList();
    }
    public List<CategoryArticleCountDto> countArticlesByKeyword(String keyword) {
        return articleRepository.getArticleCountPerCategory(keyword);

    }
}
