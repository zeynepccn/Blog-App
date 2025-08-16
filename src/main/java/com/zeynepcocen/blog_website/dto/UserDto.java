package com.zeynepcocen.blog_website.dto;

import com.zeynepcocen.blog_website.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDto {
    private Long id;
    private String email;
    private String userName;
    private boolean isPremium;

    private Set<String> authorities = new HashSet<>();

    public UserDto(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.userName = user.getUserName();
        this.isPremium = user.isPremium();
        if (user.getAuthorities() != null) {
            this.authorities = user.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toSet());
        }
    }


}
