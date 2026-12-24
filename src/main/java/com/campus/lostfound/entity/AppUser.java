package com.campus.lostfound.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 系统用户：注册后可使用发布/删除功能。
 * 密码只保存 PBKDF2 派生值，不保存明文。
 */
@Entity
@Table(name = "app_users", uniqueConstraints = @UniqueConstraint(columnNames = "username"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String username;

    @Column(nullable = false, length = 240)
    private String passwordHash;

    @Column(length = 60)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private UserRole role = UserRole.USER;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.role == null) {
            this.role = UserRole.USER;
        }
    }

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    /** 页面展示名：昵称优先，否则显示用户名 */
    public String getDisplayNameOrUsername() {
        return displayName != null && !displayName.isBlank() ? displayName : username;
    }
}
