package com.zeynepcocen.blog_website.security;

import com.zeynepcocen.blog_website.config.AppConstant;
import com.zeynepcocen.blog_website.security.Jwt.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final AuthenticationProvider authenticationProvider; //Her istekte JWT'yi kontrol eden özel filtre sınıfı.
    private final JwtAuthenticationFilter jwtAuthenticationFilter;//Kullanıcının email + şifresini doğrulamak için kullanılan mekanizma.

    public static final String AUTHENTICATE = "api/auth/authenticate";
    public static final String REGISTER = "api/auth/register";
    public static final String UPGRADE = "api/auth/upgrade";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception { //Spring, gelen her isteği bu filtre zincirinden geçirir.
        http.csrf(csrf -> csrf.disable()) //	CSRF korumasını devre dışı bırakır
                .authorizeHttpRequests(request ->
                        request.requestMatchers(AUTHENTICATE, REGISTER).permitAll()//ikisi herkes tarafından erişilebilir.
                                .requestMatchers(HttpMethod.GET, "/api/articles/**").permitAll()
                                .requestMatchers(HttpMethod.POST, "/api/articles").hasAnyAuthority(AppConstant.ROLE_WRITER, AppConstant.ROLE_ADMIN)
                                .requestMatchers(HttpMethod.PUT, "/api/articles/**").hasAnyAuthority(AppConstant.ROLE_WRITER, AppConstant.ROLE_ADMIN)
                                .requestMatchers(HttpMethod.DELETE, "/api/articles/**").hasAnyAuthority(AppConstant.ROLE_WRITER,AppConstant.ROLE_ADMIN)
                                .requestMatchers(UPGRADE).authenticated()
                                .requestMatchers("/api/articles/my-articles").authenticated()
                                .requestMatchers("/api/admin/**").hasAuthority(AppConstant.ROLE_ADMIN)
                                .requestMatchers("/api/categories/**").permitAll()
                                .requestMatchers(HttpMethod.POST,"api/categories/create").hasAnyAuthority(AppConstant.ROLE_WRITER)
                                .anyRequest().authenticated()) // diğerleri jwt kontrolü gerekli.
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) //	JWT için oturumsuz yapı tanımlanır
                .authenticationProvider(authenticationProvider) //	Giriş işlemleri için kimlik doğrulayıcıyı tanımlar
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);//JWT filtrelemesini Spring’in login filtresinden önce uygular
        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
