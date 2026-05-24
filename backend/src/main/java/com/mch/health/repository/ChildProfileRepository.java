package com.mch.health.repository;

import com.mch.health.entity.ChildProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChildProfileRepository extends JpaRepository<ChildProfile, Long> {

    List<ChildProfile> findByUserId(Long userId);

    List<ChildProfile> findByMaternalId(Long maternalId);

    @Query("SELECT c FROM ChildProfile c WHERE (:keyword IS NULL OR :keyword = '' OR c.name LIKE %:keyword%)")
    Page<ChildProfile> searchChildren(@Param("keyword") String keyword, Pageable pageable);
}
