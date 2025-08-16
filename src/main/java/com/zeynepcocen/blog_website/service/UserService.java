package com.zeynepcocen.blog_website.service;

import com.zeynepcocen.blog_website.config.AppConstant;
import com.zeynepcocen.blog_website.dto.AuthResponse;
import com.zeynepcocen.blog_website.dto.CategoryDto;
import com.zeynepcocen.blog_website.dto.RegisterRequest;
import com.zeynepcocen.blog_website.dto.UserDto;
import com.zeynepcocen.blog_website.entity.Article;
import com.zeynepcocen.blog_website.entity.Authority;
import com.zeynepcocen.blog_website.entity.Category;
import com.zeynepcocen.blog_website.entity.User;
import com.zeynepcocen.blog_website.repository.AuthorityRepository;
import com.zeynepcocen.blog_website.repository.CategoryRepository;
import com.zeynepcocen.blog_website.repository.UserRepository;
import com.zeynepcocen.blog_website.security.Jwt.JwtService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final AuthorityRepository authorityRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public List<UserDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserDto::new)
                .toList();

    }

    public void deleteUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("user not found"));
        userRepository.delete(user);
    }

    public UserDto getUsersDetails(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("user not found"));
        return new UserDto(user);
    }

    public UserDto assignRole(Long id, String role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("user not found"));
        Authority newRole = authorityRepository.findById(role.toUpperCase())
                .orElseThrow(() -> new RuntimeException("authority not found"));

        user.getAuthoritySet().add(newRole);
        userRepository.save(user);
        return new UserDto(user);

    }

    public CategoryDto createCategory(CategoryDto categoryDto) {
        Category category = Category.builder()
                .name(categoryDto.getName())
                .build();
        return new CategoryDto(categoryRepository.save(category));

    }

    @Transactional
    public void deleteCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found."));
        for (Article article : category.getArticles()) {
            article.setCategory(null);
        }
        category.getArticles().clear();
        categoryRepository.save(category);
        categoryRepository.delete(category);

    }

    public CategoryDto upgradeCategory(Long id, CategoryDto categoryDto) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found."));
        category.setName(categoryDto.getName());
        return new CategoryDto(categoryRepository.save(category));

    }

    public AuthResponse createAdmin(RegisterRequest request) {
        Authority userRole = authorityRepository.findById(AppConstant.ROLE_ADMIN).get();
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .userName(request.getUserName())
                .authorities(Set.of(userRole))
                .isPremium(true)
                .build();
        userRepository.save(user);
        String token = jwtService.generateToken(user);
        return new AuthResponse(token);
    }
    public Long getPremiumUserCount() {
        return userRepository.countPremiumUsers();
    }
    public List<UserDto> getPremiumUsers() {
        return userRepository.findPremiumUsers()
                .stream()
                .map(UserDto::new)
                .toList();
    }
}
