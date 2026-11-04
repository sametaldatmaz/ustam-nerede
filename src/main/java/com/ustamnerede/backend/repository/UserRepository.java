package com.ustamnerede.backend.repository;

import com.ustamnerede.backend.entity.User;
import com.ustamnerede.backend.entity.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    Page<User> findAllByRole(Role role, Pageable pageable);

    long countByRole(Role role);
}
