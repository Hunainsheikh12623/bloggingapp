package com.blog.bloggingapp.entity;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

@SuppressWarnings("unused")

@Entity
@Table(name = "blog")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Blog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "blog_id")
    private Integer blogId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "blog_title", length = 200)
    private String blogTitle;

    @Column(name = "blog_description", columnDefinition = "TEXT")
    private String blogDescription;

    @Column(name = "blog_image", columnDefinition = "TEXT")
    private String blogImage;

    @Column(name = "blog_status", length = 50)
    private String blogStatus;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
