package com.exam.online.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 系统用户实体（预留扩展，未来可实现登录验证）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "sys_user")
public class SysUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 登录用户名 */
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /** 密码（加密存储） */
    @Column(nullable = false, length = 200)
    private String password;

    /** 显示昵称 */
    @Column(length = 100)
    private String nickname;

    /** 角色：ADMIN/TEACHER/STUDENT */
    @Column(nullable = false, length = 20)
    private String role;

    /** 是否启用 */
    @Column(nullable = false)
    private Boolean enabled;

    /** 创建时间 */
    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;
}
