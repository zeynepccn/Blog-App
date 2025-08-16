package com.zeynepcocen.blog_website.repository;
import com.zeynepcocen.blog_website.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


import java.util.List;
import java.util.Optional;
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    @Query("SELECT COUNT(u) FROM User u WHERE u.isPremium = true")
    Long countPremiumUsers();
    @Query("SELECT u FROM User u WHERE u.isPremium = true")
    List<User> findPremiumUsers();
}
