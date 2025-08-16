package com.zeynepcocen.blog_website.service;

import com.zeynepcocen.blog_website.config.AppConstant;
import com.zeynepcocen.blog_website.dto.AuthResponse;
import com.zeynepcocen.blog_website.dto.LoginRequest;
import com.zeynepcocen.blog_website.dto.RegisterRequest;
import com.zeynepcocen.blog_website.entity.Authority;
import com.zeynepcocen.blog_website.entity.User;
import com.zeynepcocen.blog_website.repository.AuthorityRepository;
import com.zeynepcocen.blog_website.repository.UserRepository;
import com.zeynepcocen.blog_website.security.Jwt.JwtService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager; // AuthenticationManager: Spring Security’nin kullanıcı adı + şifreyi kontrol ettiği yapıdır
    private final AuthorityRepository authorityRepository;


    public AuthResponse register(RegisterRequest request) {
        Authority userRole = authorityRepository.findById(AppConstant.ROLE_USER).get();
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .userName(request.getUserName())
                .authorities(Set.of(userRole))
                .isPremium(false)
                .build();
        userRepository.save(user);
        String token = jwtService.generateToken(user); //kaydedilen kullanıcıya token oluşturulmalı.
        return new AuthResponse(token);
    }

    @Transactional
    public String upgradeToPremium(User user) {
        boolean hasUserRole = user.getAuthoritySet().stream()
                .anyMatch(role -> AppConstant.ROLE_USER.equals(role.getAuthority()));
        if (!hasUserRole) {
            throw new RuntimeException("User does not have the USER role");
        }
        if (user.isPremium()) {
            return "User is already premium.";
        }
        user.setPremium(true);
        userRepository.save(user);
        return "User is successfully upgraded ";
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(// Sistemde kayıtlı olmayan biri login olamaz.
                new UsernamePasswordAuthenticationToken( //Eğer her şey doğruysa, Authentication objesi döner. Bu objede giriş yapan kullanıcının bilgileri vardır.
                        request.getEmail(),
                        request.getPassword()
                )
        );
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
        String token = jwtService.generateToken(user);
        return new AuthResponse(token);
    }
}
