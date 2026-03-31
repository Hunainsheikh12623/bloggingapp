package com.blog.bloggingapp.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;


@SuppressWarnings("unused")
@Entity
@Table(name = "post")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "post_id")
    private Integer postId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "blog_id")
    private Blog blog;

    @Column(name = "post_title", length = 200)
    private String postTitle;

    @Column(name = "post_summary", columnDefinition = "TEXT")
    private String postSummary;

    @Column(name = "post_description", columnDefinition = "TEXT")
    private String postDescription;

    @Column(name = "featured_image", columnDefinition = "TEXT")
    private String featuredImage;

    @Column(name = "post_status", length = 50)
    private String postStatus;

    @Builder.Default
    @Column(name = "is_comment_allowed")
    private Boolean isCommentAllowed = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
