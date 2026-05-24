package com.mch.health.repository;

import com.mch.health.entity.ServiceItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceItemRepository extends JpaRepository<ServiceItem, Long> {

    List<ServiceItem> findByStatusOrderBySortAsc(Integer status);

    List<ServiceItem> findByCategoryAndStatusOrderBySortAsc(String category, Integer status);
}
