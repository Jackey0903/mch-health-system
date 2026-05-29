package com.mch.health.repository;

import com.mch.health.entity.ServiceItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceItemRepository extends JpaRepository<ServiceItem, Long> {

    List<ServiceItem> findByStatusOrderBySortAsc(Integer status);

    List<ServiceItem> findByCategoryAndStatusOrderBySortAsc(String category, Integer status);

    boolean existsByCode(String code);

    @Query("SELECT s FROM ServiceItem s WHERE " +
            "(:keyword IS NULL OR :keyword = '' OR s.name LIKE %:keyword% OR s.code LIKE %:keyword% OR s.description LIKE %:keyword%) " +
            "AND (:category IS NULL OR :category = '' OR s.category = :category) " +
            "AND (:status IS NULL OR s.status = :status) " +
            "ORDER BY s.sort ASC, s.createTime DESC")
    Page<ServiceItem> searchServiceItems(@Param("keyword") String keyword,
                                         @Param("category") String category,
                                         @Param("status") Integer status,
                                         Pageable pageable);
}
