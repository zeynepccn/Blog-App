package com.zeynepcocen.blog_website.config;

import com.zeynepcocen.blog_website.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class AppConfig {

    private final UserRepository userRepository;

    @Bean
    public UserDetailsService userDetailsService() { //Bu metot, Spring Security’ye kullanıcı bilgilerini nasıl çekeceğini söyler.
        return email -> userRepository.findByEmail(email) //Spring Security, login girişinde veya JWT doğrularken bu bean’i kullanır.
                .orElseThrow(() -> new RuntimeException("User is not found."));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(); //kullanıcı bilgilerini UserDetailsService ile alır.
        authProvider.setPasswordEncoder(passwordEncoder()); //şifreleri karşılaştırır.
        authProvider.setUserDetailsService(userDetailsService());
        return authProvider;
    }
}
