package com.example.attendance.service;

import com.example.attendance.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface UserService {

    User create(User user);

    User update(User user);

    void deleteById(Long id);

    User findById(Long id);

    Optional<User> findByUsername(String username);

    List<User> findAll();

    Page<User> findAll(Pageable pageable);

    List<User> findByRole(String role);

    List<User> search(String keyword, String role, Integer status);

    Page<User> search(String keyword, String role, Integer status, Pageable pageable);

    long countByRole(String role);

    boolean existsByUsername(String username);

    boolean authenticate(String username, String rawPassword);
}
