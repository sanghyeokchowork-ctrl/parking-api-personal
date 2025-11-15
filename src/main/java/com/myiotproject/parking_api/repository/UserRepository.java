package com.myiotproject.parking_api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.myiotproject.parking_api.entity.User;


@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    
    // 사용자 이름으로 User를 찾는 메서드 (로그인 시 필요)
    Optional<User> findByUsername(String username);
}