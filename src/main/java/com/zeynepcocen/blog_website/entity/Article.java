package com.zeynepcocen.blog_website.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "articles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Article {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    @Column(columnDefinition = "TEXT")
    private String content;
    private boolean premium;
    private String summary;
    @Column(name = "view_count")
    private Integer viewCount = 0;
    @ManyToOne(fetch = FetchType.LAZY) //ilişkili verinin ne zaman yükleneceğini belirler
    @JoinColumn(name = "author_id")
    private User author; //makaleyi yazan kullanıcıyı (yazarı) temsil eder.

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;
}
