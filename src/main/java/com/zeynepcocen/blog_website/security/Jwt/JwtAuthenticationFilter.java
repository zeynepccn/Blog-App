package com.zeynepcocen.blog_website.security.Jwt;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component
@RequiredArgsConstructor  // her istek için tokenı kontrol eder.
public class JwtAuthenticationFilter extends OncePerRequestFilter {  //Spring’in her HTTP isteği için sadece bir kere çalıştırdığı özel bir filtre türüdür.
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        final String autHeader= request.getHeader("Authorization");
        if(autHeader== null || !autHeader.startsWith("Bearer ")){
            filterChain.doFilter(request, response);
            return;
        }
        final String jwt =autHeader.substring(7);
        final  String username= jwtService.extractUsername(jwt); //jwt header alanından alınan token.
        //token geçerliyse ve kullanıcı daha önce doğrulanmamışsa
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails= userDetailsService.loadUserByUsername(username); // jwt token sadece usernamei getirdi. detaylar user.detailste.db den kullanıcıyı getirir.

            if(jwtService.isTokenValid(jwt, userDetails)) {
                // Kullanıcıyı sisteme tanıt
                UsernamePasswordAuthenticationToken authToken = // Spring Security'nin tanıdığı bir kimlik doğrulama (authentication) nesnesi.
                        new UsernamePasswordAuthenticationToken(
                                userDetails, //ana bilgiler
                                null, //kimlik bilgileri
                                userDetails.getAuthorities() //rolleri
                        );
                SecurityContextHolder.getContext().setAuthentication(authToken); //Spring’e “bu kullanıcı giriş yaptı” der. authentication tipinde mi ?
            }

        }
            filterChain.doFilter(request, response);
    }
}
