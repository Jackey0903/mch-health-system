package com.mch.health.service;

import com.mch.health.dto.PageResponse;
import com.mch.health.entity.VaccinationRecord;
import com.mch.health.repository.VaccinationRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * 疫苗接种记录服务类
 */
@Service
@RequiredArgsConstructor
public class VaccinationRecordService {

    private final VaccinationRecordRepository vaccinationRecordRepository;

    @Transactional
    public VaccinationRecord addRecord(VaccinationRecord record) {
        return vaccinationRecordRepository.save(record);
    }

    @Transactional
    public VaccinationRecord updateRecord(Long id, VaccinationRecord recordInfo) {
        VaccinationRecord record = getRecordById(id);
        if (recordInfo.getVaccineName() != null) record.setVaccineName(recordInfo.getVaccineName());
        if (recordInfo.getVaccineCode() != null) record.setVaccineCode(recordInfo.getVaccineCode());
        if (recordInfo.getBatchNo() != null) record.setBatchNo(recordInfo.getBatchNo());
        if (recordInfo.getDoseNumber() != null) record.setDoseNumber(recordInfo.getDoseNumber());
        if (recordInfo.getTotalDoses() != null) record.setTotalDoses(recordInfo.getTotalDoses());
        if (recordInfo.getVaccineType() != null) record.setVaccineType(recordInfo.getVaccineType());
        if (recordInfo.getVaccineBatch() != null) record.setVaccineBatch(recordInfo.getVaccineBatch());
        if (recordInfo.getVaccinationDate() != null) record.setVaccinationDate(recordInfo.getVaccinationDate());
        if (recordInfo.getNextDate() != null) record.setNextDate(recordInfo.getNextDate());
        if (recordInfo.getVaccinationSite() != null) record.setVaccinationSite(recordInfo.getVaccinationSite());
        if (recordInfo.getVaccinationRoute() != null) record.setVaccinationRoute(recordInfo.getVaccinationRoute());
        if (recordInfo.getDosage() != null) record.setDosage(recordInfo.getDosage());
        if (recordInfo.getHospitalId() != null) record.setHospitalId(recordInfo.getHospitalId());
        if (recordInfo.getHospital() != null) record.setHospital(recordInfo.getHospital());
        if (recordInfo.getDoctorId() != null) record.setDoctorId(recordInfo.getDoctorId());
        if (recordInfo.getDoctorName() != null) record.setDoctorName(recordInfo.getDoctorName());
        if (recordInfo.getReaction() != null) record.setReaction(recordInfo.getReaction());
        if (recordInfo.getManufacturer() != null) record.setManufacturer(recordInfo.getManufacturer());
        if (recordInfo.getValidUntil() != null) record.setValidUntil(recordInfo.getValidUntil());
        if (recordInfo.getStatus() != null) record.setStatus(recordInfo.getStatus());
        if (recordInfo.getContraindicationReason() != null) record.setContraindicationReason(recordInfo.getContraindicationReason());
        if (recordInfo.getAdverseReaction() != null) record.setAdverseReaction(recordInfo.getAdverseReaction());
        if (recordInfo.getRemark() != null) record.setRemark(recordInfo.getRemark());
        return vaccinationRecordRepository.save(record);
    }

    public VaccinationRecord getRecordById(Long id) {
        return vaccinationRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("接种记录不存在"));
    }

    public List<VaccinationRecord> getRecordsByChildId(Long childId) {
        return vaccinationRecordRepository.findByChildIdOrderByVaccinationDateDesc(childId);
    }

    public PageResponse<VaccinationRecord> getRecordPage(Long childId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<VaccinationRecord> recordPage = vaccinationRecordRepository.findByChildId(childId, pageable);
        return PageResponse.from(recordPage);
    }

    public List<VaccinationRecord> getUpcomingVaccinations() {
        return vaccinationRecordRepository.findUpcomingVaccinations(LocalDate.now().plusDays(7));
    }

    @Transactional
    public void deleteRecord(Long id) {
        vaccinationRecordRepository.deleteById(id);
    }
}
