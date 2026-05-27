package com.mch.health.repository;

import com.mch.health.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByPhone(String phone);
    Optional<User> findByIdCard(String idCard);
    boolean existsByUsername(String username);
    boolean existsByPhone(String phone);
    boolean existsByIdCard(String idCard);

    @Query("SELECT u FROM User u WHERE u.username = :account OR u.phone = :account")
    Optional<User> findByUsernameOrPhone(@Param("account") String account);

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.roleKey = :roleKey AND u.status = 1 ORDER BY u.realName ASC")
    List<User> findByRoleKey(@Param("roleKey") String roleKey);
}
