package com.mch.health.service;

import com.mch.health.dto.PageResponse;
import com.mch.health.entity.PrenatalCheckup;
import com.mch.health.repository.PrenatalCheckupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PrenatalCheckupService {

    private final PrenatalCheckupRepository checkupRepository;

    @Transactional
    public PrenatalCheckup addCheckup(PrenatalCheckup checkup) {
        return checkupRepository.save(checkup);
    }

    @Transactional
    public PrenatalCheckup updateCheckup(Long id, PrenatalCheckup checkupInfo) {
        PrenatalCheckup checkup = getCheckupById(id);
        if (checkupInfo.getCheckupDate() != null) checkup.setCheckupDate(checkupInfo.getCheckupDate());
        if (checkupInfo.getGestationalWeeks() != null) checkup.setGestationalWeeks(checkupInfo.getGestationalWeeks());
        if (checkupInfo.getHospitalId() != null) checkup.setHospitalId(checkupInfo.getHospitalId());
        if (checkupInfo.getDoctorId() != null) checkup.setDoctorId(checkupInfo.getDoctorId());
        if (checkupInfo.getDoctorName() != null) checkup.setDoctorName(checkupInfo.getDoctorName());
        if (checkupInfo.getWeight() != null) checkup.setWeight(checkupInfo.getWeight());
        if (checkupInfo.getSystolicPressure() != null) checkup.setSystolicPressure(checkupInfo.getSystolicPressure());
        if (checkupInfo.getDiastolicPressure() != null) checkup.setDiastolicPressure(checkupInfo.getDiastolicPressure());
        if (checkupInfo.getBloodPressure() != null) checkup.setBloodPressure(checkupInfo.getBloodPressure());
        if (checkupInfo.getFundalHeight() != null) checkup.setFundalHeight(checkupInfo.getFundalHeight());
        if (checkupInfo.getAbdominalCircumference() != null) checkup.setAbdominalCircumference(checkupInfo.getAbdominalCircumference());
        if (checkupInfo.getFetalHeartRate() != null) checkup.setFetalHeartRate(checkupInfo.getFetalHeartRate());
        if (checkupInfo.getFetalPosition() != null) checkup.setFetalPosition(checkupInfo.getFetalPosition());
        if (checkupInfo.getFetalPresentation() != null) checkup.setFetalPresentation(checkupInfo.getFetalPresentation());
        if (checkupInfo.getHemoglobin() != null) checkup.setHemoglobin(checkupInfo.getHemoglobin());
        if (checkupInfo.getUrineProtein() != null) checkup.setUrineProtein(checkupInfo.getUrineProtein());
        if (checkupInfo.getBloodGlucose() != null) checkup.setBloodGlucose(checkupInfo.getBloodGlucose());
        if (checkupInfo.getUltrasoundResult() != null) checkup.setUltrasoundResult(checkupInfo.getUltrasoundResult());
        if (checkupInfo.getOtherExaminations() != null) checkup.setOtherExaminations(checkupInfo.getOtherExaminations());
        if (checkupInfo.getDiagnosis() != null) checkup.setDiagnosis(checkupInfo.getDiagnosis());
        if (checkupInfo.getGuidance() != null) checkup.setGuidance(checkupInfo.getGuidance());
        if (checkupInfo.getNextCheckupDate() != null) checkup.setNextCheckupDate(checkupInfo.getNextCheckupDate());
        if (checkupInfo.getIsHighRisk() != null) checkup.setIsHighRisk(checkupInfo.getIsHighRisk());
        if (checkupInfo.getHighRiskFactors() != null) checkup.setHighRiskFactors(checkupInfo.getHighRiskFactors());
        if (checkupInfo.getRemark() != null) checkup.setRemark(checkupInfo.getRemark());
        return checkupRepository.save(checkup);
    }

    public PrenatalCheckup getCheckupById(Long id) {
        return checkupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("产检记录不存在"));
    }

    public List<PrenatalCheckup> getCheckupsByProfileId(Long profileId) {
        return checkupRepository.findByProfileIdOrderByCheckupDateDesc(profileId);
    }

    public PageResponse<PrenatalCheckup> getCheckupPage(Long profileId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<PrenatalCheckup> checkupPage = checkupRepository.findByProfileId(profileId, pageable);
        return PageResponse.from(checkupPage);
    }

    public PrenatalCheckup getLatestCheckup(Long profileId) {
        return checkupRepository.findFirstByProfileIdOrderByCheckupDateDesc(profileId);
    }

    public List<PrenatalCheckup> getCheckupsByDateRange(Long profileId, LocalDate startDate, LocalDate endDate) {
        return checkupRepository.findByProfileIdAndDateRange(profileId, startDate, endDate);
    }

    @Transactional
    public void deleteCheckup(Long id) {
        checkupRepository.deleteById(id);
    }

    public long countByProfileId(Long profileId) {
        return checkupRepository.countByProfileId(profileId);
    }
}
