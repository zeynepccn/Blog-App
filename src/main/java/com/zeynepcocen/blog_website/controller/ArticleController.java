package com.zeynepcocen.blog_website.controller;

import com.zeynepcocen.blog_website.dto.ArticleDto;
import com.zeynepcocen.blog_website.dto.ArticleTitleDto;
import com.zeynepcocen.blog_website.dto.CategoryArticleCountDto;
import com.zeynepcocen.blog_website.entity.User;
import com.zeynepcocen.blog_website.repository.UserRepository;
import com.zeynepcocen.blog_website.service.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {
    private final ArticleService articleService;
    private final UserRepository userRepository;

    @PostMapping(path = "/create")
    public ResponseEntity<ArticleDto> createArticle(
            @RequestBody ArticleDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        User currentUser = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(articleService.create(dto, currentUser));
    }

    @GetMapping(path = "/title")
    public ResponseEntity<List<ArticleTitleDto>> getTitleArticles() {
        return ResponseEntity.ok(articleService.getTitleArticles());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ArticleDto> getArticleById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User currentUser = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(articleService.getArticleById(id, currentUser));
    }

    @DeleteMapping(path = "delete/{id}")
    public ResponseEntity<String> deleteArticle(@PathVariable Long id,
                                                @AuthenticationPrincipal UserDetails userDetails) {
        User currentUser = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        articleService.deleteArticleById(id, currentUser);
        return ResponseEntity.ok("article deleted");
    }

    @PutMapping(path = "/upgrade/{id}")
    public ResponseEntity<ArticleDto> upgradeArticle(
            @PathVariable Long id,
            @RequestBody ArticleDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        User currentUser = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(articleService.upgradeArticle(id, dto, currentUser));

    }
    @GetMapping("/{name}/articles")
    public ResponseEntity<List<ArticleDto>> getArticlesByName(@PathVariable String name) {
        return ResponseEntity.ok(articleService.getArticlesByName(name));
    }

    @GetMapping(path = "my-articles")
    public ResponseEntity<List<ArticleDto>> getMyArticles(@AuthenticationPrincipal UserDetails userDetails) {//Giriş yapmış kullanıcı kimse, onu parametre olarak bana ver.
        User currentUser = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(articleService.getMyArticles(currentUser));
    }

    @GetMapping("by-writer/{writerId}")
    public ResponseEntity<List<ArticleDto>> getArticlesByWriter(@PathVariable Long writerId, @AuthenticationPrincipal UserDetails userDetails) {
        User currentUser = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(articleService.getArticlesByWriter(writerId, currentUser));
    }

    @GetMapping("/top-articles")
    public ResponseEntity<List<ArticleDto>> getTopArticles(@AuthenticationPrincipal UserDetails userDetails) {
        User currentUser = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(articleService.getTopViewedArticles(currentUser));
    }

    @GetMapping("/top-by-category")
    public ResponseEntity<List<ArticleDto>> getTopArticlesByCategory(
            @RequestParam Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetails userDetails) {
        User currentUser = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(articleService.getTopArticlesByCategory(categoryId, pageable, currentUser));
    }
    @GetMapping("count-articles")
    public ResponseEntity<List<CategoryArticleCountDto>> countArticlesByKeyword(@RequestParam String keyword) {
        return ResponseEntity.ok(articleService.countArticlesByKeyword(keyword));

    }


}
