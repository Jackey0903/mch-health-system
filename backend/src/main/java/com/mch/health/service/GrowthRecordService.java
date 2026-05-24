package com.mch.health.service;

import com.mch.health.dto.PageResponse;
import com.mch.health.entity.GrowthRecord;
import com.mch.health.repository.GrowthRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 生长发育记录服务类
 */
@Service
@RequiredArgsConstructor
public class GrowthRecordService {

    private final GrowthRecordRepository growthRecordRepository;

    /**
     * 添加生长记录
     */
    @Transactional
    public GrowthRecord addRecord(GrowthRecord record) {
        return growthRecordRepository.save(record);
    }

    /**
     * 更新生长记录
     */
    @Transactional
    public GrowthRecord updateRecord(Long id, GrowthRecord recordInfo) {
        GrowthRecord record = getRecordById(id);
        if (recordInfo.getRecordDate() != null) record.setRecordDate(recordInfo.getRecordDate());
        if (recordInfo.getAgeMonths() != null) record.setAgeMonths(recordInfo.getAgeMonths());
        if (recordInfo.getHeight() != null) record.setHeight(recordInfo.getHeight());
        if (recordInfo.getWeight() != null) record.setWeight(recordInfo.getWeight());
        if (recordInfo.getHeadCircumference() != null) record.setHeadCircumference(recordInfo.getHeadCircumference());
        if (recordInfo.getChestCircumference() != null) record.setChestCircumference(recordInfo.getChestCircumference());
        if (recordInfo.getAnteriorFontanelle() != null) record.setAnteriorFontanelle(recordInfo.getAnteriorFontanelle());
        if (recordInfo.getTeethCount() != null) record.setTeethCount(recordInfo.getTeethCount());
        if (recordInfo.getVisionLeft() != null) record.setVisionLeft(recordInfo.getVisionLeft());
        if (recordInfo.getVisionRight() != null) record.setVisionRight(recordInfo.getVisionRight());
        if (recordInfo.getHearing() != null) record.setHearing(recordInfo.getHearing());
        if (recordInfo.getHemoglobin() != null) record.setHemoglobin(recordInfo.getHemoglobin());
        if (recordInfo.getNutritionStatus() != null) record.setNutritionStatus(recordInfo.getNutritionStatus());
        if (recordInfo.getWeightEvaluation() != null) record.setWeightEvaluation(recordInfo.getWeightEvaluation());
        if (recordInfo.getHeightEvaluation() != null) record.setHeightEvaluation(recordInfo.getHeightEvaluation());
        if (recordInfo.getDevelopmentAssessment() != null) record.setDevelopmentAssessment(recordInfo.getDevelopmentAssessment());
        if (recordInfo.getGuidance() != null) record.setGuidance(recordInfo.getGuidance());
        if (recordInfo.getHospitalId() != null) record.setHospitalId(recordInfo.getHospitalId());
        if (recordInfo.getDoctorId() != null) record.setDoctorId(recordInfo.getDoctorId());
        if (recordInfo.getDoctorName() != null) record.setDoctorName(recordInfo.getDoctorName());
        if (recordInfo.getRemark() != null) record.setRemark(recordInfo.getRemark());
        if (record.getHeight() != null && record.getWeight() != null && record.getHeight() > 0) {
            double heightM = record.getHeight() / 100.0;
            record.setBmi(record.getWeight() / (heightM * heightM));
        }
        return growthRecordRepository.save(record);
    }

    public GrowthRecord getRecordById(Long id) {
        return growthRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("生长记录不存在"));
    }

    public List<GrowthRecord> getRecordsByChildId(Long childId) {
        return growthRecordRepository.findByChildIdOrderByRecordDateDesc(childId);
    }

    public PageResponse<GrowthRecord> getRecordPage(Long childId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<GrowthRecord> recordPage = growthRecordRepository.findByChildId(childId, pageable);
        return PageResponse.from(recordPage);
    }

    public GrowthRecord getLatestRecord(Long childId) {
        return growthRecordRepository.findFirstByChildIdOrderByRecordDateDesc(childId);
    }

    @Transactional
    public void deleteRecord(Long id) {
        growthRecordRepository.deleteById(id);
    }
}
