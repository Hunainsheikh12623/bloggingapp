package com.blog.bloggingapp.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "role")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "role_id")
    private Integer roleId;

    @Column(name = "role_type", nullable = false, length = 50)
    private String roleType;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;
}
