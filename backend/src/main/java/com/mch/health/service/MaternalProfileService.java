package com.mch.health.service;

import com.mch.health.dto.PageResponse;
import com.mch.health.entity.MaternalProfile;
import com.mch.health.entity.User;
import com.mch.health.repository.MaternalProfileRepository;
import com.mch.health.repository.UserRepository;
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
    private final UserRepository userRepository;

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

    @Transactional
    public MaternalProfile saveBasicProfile(Long userId, MaternalProfile profile) {
        MaternalProfile existingProfile = profileRepository.findByUserId(userId).orElse(null);
        if (existingProfile == null) {
            MaternalProfile basicProfile = new MaternalProfile();
            basicProfile.setUserId(userId);
            basicProfile.setName(profile.getName());
            basicProfile.setBirthDate(profile.getBirthDate());
            basicProfile.setPhone(profile.getPhone());
            return profileRepository.save(basicProfile);
        }

        if (profile.getName() != null) existingProfile.setName(profile.getName());
        if (profile.getBirthDate() != null) existingProfile.setBirthDate(profile.getBirthDate());
        if (profile.getPhone() != null) existingProfile.setPhone(profile.getPhone());
        return profileRepository.save(existingProfile);
    }

    public MaternalProfile getProfileById(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("档案不存在"));
    }

    @Transactional
    public MaternalProfile createProfileByDoctor(MaternalProfile profile) {
        if (profile.getUserId() != null) {
            ensureParentCanBind(profile.getUserId(), null);
        }
        if (profile.getLastMenstrualPeriod() != null) {
            profile.setExpectedDueDate(profile.getLastMenstrualPeriod().plusDays(280));
        }
        if (profile.getRegistrationDate() == null) {
            profile.setRegistrationDate(LocalDate.now());
        }
        return profileRepository.save(profile);
    }

    @Transactional
    public MaternalProfile updateProfileByDoctor(Long id, MaternalProfile profileInfo) {
        MaternalProfile profile = getProfileById(id);
        copyDoctorEditableFields(profile, profileInfo);
        if (profile.getLastMenstrualPeriod() != null) {
            profile.setExpectedDueDate(profile.getLastMenstrualPeriod().plusDays(280));
        }
        return profileRepository.save(profile);
    }

    @Transactional
    public MaternalProfile bindParent(Long profileId, Long userId) {
        MaternalProfile profile = getProfileById(profileId);
        ensureParentCanBind(userId, profileId);
        profile.setUserId(userId);
        return profileRepository.save(profile);
    }

    @Transactional
    public MaternalProfile unbindParent(Long profileId) {
        MaternalProfile profile = getProfileById(profileId);
        profile.setUserId(null);
        return profileRepository.save(profile);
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

    private void ensureParentCanBind(Long userId, Long currentProfileId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("家长用户不存在"));
        boolean parentRole = user.getRoles().stream().anyMatch(role -> "user".equals(role.getRoleKey()));
        if (!parentRole) {
            throw new RuntimeException("只能绑定家长用户");
        }
        profileRepository.findByUserId(userId).ifPresent(existing -> {
            if (currentProfileId == null || !existing.getId().equals(currentProfileId)) {
                throw new RuntimeException("该家长已绑定孕妇档案");
            }
        });
    }

    private void copyDoctorEditableFields(MaternalProfile target, MaternalProfile source) {
        target.setName(source.getName());
        target.setIdCard(source.getIdCard());
        target.setBirthDate(source.getBirthDate());
        target.setNationality(source.getNationality());
        target.setMaritalStatus(source.getMaritalStatus());
        target.setEducation(source.getEducation());
        target.setOccupation(source.getOccupation());
        target.setPhone(source.getPhone());
        target.setCurrentAddress(source.getCurrentAddress());
        target.setRegisteredAddress(source.getRegisteredAddress());
        target.setHusbandName(source.getHusbandName());
        target.setHusbandPhone(source.getHusbandPhone());
        target.setLastMenstrualPeriod(source.getLastMenstrualPeriod());
        target.setGravidity(source.getGravidity());
        target.setParity(source.getParity());
        target.setAbortionCount(source.getAbortionCount());
        target.setGestationalWeeks(source.getGestationalWeeks());
        target.setBloodType(source.getBloodType());
        target.setHeight(source.getHeight());
        target.setPrePregnancyWeight(source.getPrePregnancyWeight());
        target.setIsHighRisk(source.getIsHighRisk());
        target.setHighRiskFactors(source.getHighRiskFactors());
        target.setAllergyHistory(source.getAllergyHistory());
        target.setMedicalHistory(source.getMedicalHistory());
        target.setFamilyHistory(source.getFamilyHistory());
        target.setHospitalId(source.getHospitalId());
        target.setDoctorId(source.getDoctorId());
        target.setRegistrationDate(source.getRegistrationDate());
        target.setStatus(source.getStatus());
        target.setRemark(source.getRemark());
    }
}
