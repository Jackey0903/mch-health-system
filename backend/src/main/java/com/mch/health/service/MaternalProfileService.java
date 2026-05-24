package com.mch.health.service;

import com.mch.health.dto.PageResponse;
import com.mch.health.entity.MaternalProfile;
import com.mch.health.repository.MaternalProfileRepository;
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
public class MaternalProfileService {

    private final MaternalProfileRepository profileRepository;

    @Transactional
    public MaternalProfile saveProfile(Long userId, MaternalProfile profile) {
        // 先检查是否已存在档案
        MaternalProfile existingProfile = profileRepository.findByUserId(userId).orElse(null);
        
        if (existingProfile != null) {
            // 更新现有档案
            profile.setId(existingProfile.getId());
            profile.setUserId(userId);
            profile.setCreateTime(existingProfile.getCreateTime());
        } else {
            // 创建新档案
            profile.setUserId(userId);
        }
        
        if (profile.getLastMenstrualPeriod() != null) {
            profile.setExpectedDueDate(profile.getLastMenstrualPeriod().plusDays(280));
        }
        return profileRepository.save(profile);
    }

    public MaternalProfile getProfileByUserId(Long userId) {
        return profileRepository.findByUserId(userId).orElse(null);
    }

    public MaternalProfile getProfileById(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("档案不存在"));
    }

    public PageResponse<MaternalProfile> searchProfiles(String keyword, Integer highRisk, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<MaternalProfile> profilePage = profileRepository.searchMaternalProfiles(keyword, highRisk, pageable);
        return PageResponse.from(profilePage);
    }

    public List<MaternalProfile> getHighRiskProfiles() {
        return profileRepository.findByIsHighRisk(1);
    }

    public List<MaternalProfile> getUpcomingDueDates() {
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(30);
        return profileRepository.findByExpectedDueDateBetween(today, endDate);
    }

    @Transactional
    public void updateHighRiskStatus(Long profileId, Integer highRisk, String riskFactors) {
        MaternalProfile profile = getProfileById(profileId);
        profile.setIsHighRisk(highRisk);
        profile.setHighRiskFactors(riskFactors);
        profileRepository.save(profile);
    }

    public long countTotal() {
        return profileRepository.count();
    }

    public long countHighRisk() {
        return profileRepository.countByIsHighRisk(1);
    }
}
