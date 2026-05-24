package com.mch.health.repository;

import com.mch.health.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByRoleKey(String roleKey);
    Optional<Role> findByRoleName(String roleName);
    boolean existsByRoleKey(String roleKey);
}
