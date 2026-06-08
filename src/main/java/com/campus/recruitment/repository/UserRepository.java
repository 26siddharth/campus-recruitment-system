package com.campus.recruitment.repository;

import com.campus.recruitment.entity.Role;
import com.campus.recruitment.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRoleAndApproved(Role role, Boolean approved);

    List<User> findByRole(Role role);

    List<User> findByApprovedFalseAndRoleNot(Role role);
}
