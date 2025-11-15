package com.myiotproject.parking_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 사용자 정보 (User) 엔티티
 * 관리자 대시보드 로그인 및 권한 관리에 사용됩니다.
 */
@Entity
@Table(name = "User")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // 사용자 ID (로그인에 사용)
    @Column(name = "username", nullable = false, unique = true)
    private String username;

    // 비밀번호 (암호화되어 저장됨)
    @Column(name = "password", nullable = false)
    private String password;

    // 사용자 권한 (예: ADMIN, USER)
    @Column(name = "role", nullable = false)
    private String role;
}