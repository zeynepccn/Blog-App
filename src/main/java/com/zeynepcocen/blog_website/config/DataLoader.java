package com.zeynepcocen.blog_website.config;

import com.zeynepcocen.blog_website.entity.Authority;
import com.zeynepcocen.blog_website.entity.User;
import com.zeynepcocen.blog_website.repository.AuthorityRepository;
import com.zeynepcocen.blog_website.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {//uygulama başlatıldığında veritabanına gerekli rollerin (Authority kayıtlarının) otomatik olarak yazılmasını sağlar.
    private final AuthorityRepository authorityRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        List<String> roles = List.of(AppConstant.ROLE_USER, AppConstant.ROLE_WRITER,AppConstant.ROLE_ADMIN,AppConstant.ROLE_READER);

        for (String role : roles) {
            authorityRepository.findById(role)
                    .orElseGet(() -> authorityRepository.save(new Authority(role)));
        }
        if(userRepository.findByEmail("adminaccount@gmail.com").isEmpty()){
            Authority adminRole= authorityRepository.findById(AppConstant.ROLE_ADMIN)
                    .orElseThrow(() -> new RuntimeException("ADMIN role not found"));
        User admin= User.builder()
                .email("adminaccount@gmail.com")
                .password(passwordEncoder.encode("admin12345"))
                .userName("admin")
                .authorities(Set.of(adminRole))
                .isPremium(true)
                .build();
        userRepository.save(admin);
        }
    }
}
