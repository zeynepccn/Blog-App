package com.zeynepcocen.blog_website.controller;

import com.zeynepcocen.blog_website.dto.AuthResponse;
import com.zeynepcocen.blog_website.dto.LoginRequest;
import com.zeynepcocen.blog_website.dto.RegisterRequest;
import com.zeynepcocen.blog_website.entity.User;
import com.zeynepcocen.blog_website.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {
    private final AuthenticationService authenticationService;


    @PostMapping(path = "/register")
    public ResponseEntity<AuthResponse> register(@RequestBody @Valid RegisterRequest request){
         return ResponseEntity.ok(authenticationService.register(request));
     }

     @PostMapping("/authenticate")
    public ResponseEntity<AuthResponse> login(@RequestBody @Valid LoginRequest request){
         return ResponseEntity.ok(authenticationService.login(request));
     }
     @PostMapping(path ="/upgrade" )
     public ResponseEntity<String> upgradeToPremium(@AuthenticationPrincipal User currentUser){
         return ResponseEntity.ok(authenticationService.upgradeToPremium(currentUser));
     }

}
