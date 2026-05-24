package com.mch.health.repository;

import com.mch.health.entity.VaccinationRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 疫苗接种记录数据访问层
 */
@Repository
public interface VaccinationRecordRepository extends JpaRepository<VaccinationRecord, Long> {

    /**
     * 根据儿童ID查找接种记录
     */
    List<VaccinationRecord> findByChildIdOrderByVaccinationDateDesc(Long childId);

    /**
     * 分页查询
     */
    Page<VaccinationRecord> findByChildId(Long childId, Pageable pageable);

    /**
     * 查找需要接种的儿童（下次接种日期在指定日期之前）
     */
    @Query("SELECT v FROM VaccinationRecord v WHERE v.nextDate <= :date AND v.nextDate IS NOT NULL")
    List<VaccinationRecord> findUpcomingVaccinations(@Param("date") LocalDate date);

    /**
     * 根据疫苗名称查找
     */
    List<VaccinationRecord> findByChildIdAndVaccineName(Long childId, String vaccineName);
}
