package com.mch.health.repository;

import com.mch.health.entity.GrowthRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 生长发育记录数据访问层
 */
@Repository
public interface GrowthRecordRepository extends JpaRepository<GrowthRecord, Long> {

    /**
     * 根据儿童ID查找记录
     */
    List<GrowthRecord> findByChildIdOrderByRecordDateDesc(Long childId);

    /**
     * 分页查询
     */
    Page<GrowthRecord> findByChildId(Long childId, Pageable pageable);

    /**
     * 获取最近一次记录
     */
    GrowthRecord findFirstByChildIdOrderByRecordDateDesc(Long childId);
}
