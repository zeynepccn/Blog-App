package com.zeynepcocen.blog_website.repository;

import com.zeynepcocen.blog_website.entity.Authority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuthorityRepository extends JpaRepository<Authority, String > {
}
