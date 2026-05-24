package com.mch.health.repository;

import com.mch.health.entity.DeliveryRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryRecordRepository extends JpaRepository<DeliveryRecord, Long> {

    List<DeliveryRecord> findByMaternalIdOrderByDeliveryDateDesc(Long maternalId);

    Optional<DeliveryRecord> findFirstByMaternalIdOrderByDeliveryDateDesc(Long maternalId);
}
