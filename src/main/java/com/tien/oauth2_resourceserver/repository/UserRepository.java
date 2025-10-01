package com.tien.oauth2_resourceserver.repository;

import com.tien.oauth2_resourceserver.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findUserByName(String username);
}
