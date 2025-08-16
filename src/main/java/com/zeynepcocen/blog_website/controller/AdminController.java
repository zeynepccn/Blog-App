package com.zeynepcocen.blog_website.controller;


import com.zeynepcocen.blog_website.dto.*;
import com.zeynepcocen.blog_website.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final UserService userService;

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/all-users")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/delete-user/{id}")
    public ResponseEntity<String> deleteUserById(@PathVariable Long id) {
        userService.deleteUserById(id);
        return ResponseEntity.ok("article deleted");
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/user/{id}")
    public ResponseEntity<UserDto> getUsersDetails(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUsersDetails(id));
    }
    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/assign-role")
    public ResponseEntity<UserDto> assignRole(@RequestBody RoleAssignmentRequest request) {
        return ResponseEntity.ok(userService.assignRole(request.getId(),request.getRole()));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/delete-category/{id}")
    public ResponseEntity<String> deleteCategoryById(@PathVariable Long id) {
        userService.deleteCategoryById(id);
        return ResponseEntity.ok("category deleted");
    }
    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/create/category")
    public ResponseEntity<CategoryDto> createCategory(@RequestBody CategoryDto categoryDto) {
        return ResponseEntity.ok(userService.createCategory(categoryDto));
    }
    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/upgrade/category/{id}")
    public ResponseEntity<CategoryDto> upgradeCategory(@PathVariable Long id,@RequestBody CategoryDto categoryDto) {
        return ResponseEntity.ok(userService.upgradeCategory(id,categoryDto));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("create/admin")
    public ResponseEntity<AuthResponse> createAdmin(@RequestBody @Valid RegisterRequest request){
        return ResponseEntity.ok(userService.createAdmin(request));
    }
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/premium-count")
    public ResponseEntity<Long> getPremiumUserCount() {
        return ResponseEntity.ok(userService.getPremiumUserCount());
    }
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/premium-users")
    public ResponseEntity<List<UserDto>> getPremiumUsers() {
        return ResponseEntity.ok(userService.getPremiumUsers());
    }




}
