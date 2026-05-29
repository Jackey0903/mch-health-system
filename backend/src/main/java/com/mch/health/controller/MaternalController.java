package com.mch.health.controller;

import com.mch.health.dto.ApiResponse;
import com.mch.health.entity.DeliveryRecord;
import com.mch.health.entity.MaternalProfile;
import com.mch.health.entity.PrenatalCheckup;
import com.mch.health.service.DeliveryRecordService;
import com.mch.health.service.MaternalProfileService;
import com.mch.health.service.PrenatalCheckupService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/maternal")
public class MaternalController {

    private final MaternalProfileService profileService;
    private final PrenatalCheckupService checkupService;
    private final DeliveryRecordService deliveryRecordService;

    public MaternalController(MaternalProfileService profileService, PrenatalCheckupService checkupService, DeliveryRecordService deliveryRecordService) {
        this.profileService = profileService;
        this.checkupService = checkupService;
        this.deliveryRecordService = deliveryRecordService;
    }

    @GetMapping("/profile")
    public ApiResponse<MaternalProfile> getMyProfile(@AuthenticationPrincipal Long userId) {
        MaternalProfile profile = profileService.getProfileByUserId(userId);
        return ApiResponse.success(profile);
    }

    @PostMapping("/profile")
    public ApiResponse<MaternalProfile> saveProfile(@AuthenticationPrincipal Long userId, @RequestBody MaternalProfile profile) {
        MaternalProfile saved = profileService.saveBasicProfile(userId, profile);
        return ApiResponse.success("保存成功", saved);
    }

    @PostMapping("/checkup")
    public ApiResponse<PrenatalCheckup> addCheckup(@AuthenticationPrincipal Long userId, @RequestBody PrenatalCheckup checkup) {
        MaternalProfile profile = profileService.getProfileByUserId(userId);
        if (profile == null) return ApiResponse.error("请先创建孕产妇档案");
        checkup.setProfileId(profile.getId());
        checkup.setMaternalId(profile.getId());
        PrenatalCheckup saved = checkupService.addCheckup(checkup);
        return ApiResponse.success("添加成功", saved);
    }

    @GetMapping("/checkups")
    public ApiResponse<List<PrenatalCheckup>> getCheckups(@AuthenticationPrincipal Long userId) {
        MaternalProfile profile = profileService.getProfileByUserId(userId);
        if (profile == null) return ApiResponse.success(List.of());
        List<PrenatalCheckup> checkups = checkupService.getCheckupsByProfileId(profile.getId());
        return ApiResponse.success(checkups);
    }

    @GetMapping("/checkup/latest")
    public ApiResponse<PrenatalCheckup> getLatestCheckup(@AuthenticationPrincipal Long userId) {
        MaternalProfile profile = profileService.getProfileByUserId(userId);
        if (profile == null) return ApiResponse.success(null);
        PrenatalCheckup checkup = checkupService.getLatestCheckup(profile.getId());
        return ApiResponse.success(checkup);
    }

    @PutMapping("/checkup/{id}")
    public ApiResponse<PrenatalCheckup> updateCheckup(@PathVariable Long id, @RequestBody PrenatalCheckup checkup) {
        PrenatalCheckup saved = checkupService.updateCheckup(id, checkup);
        return ApiResponse.success("更新成功", saved);
    }

    @DeleteMapping("/checkup/{id}")
    public ApiResponse<Void> deleteCheckup(@PathVariable Long id) {
        checkupService.deleteCheckup(id);
        return ApiResponse.success("删除成功", null);
    }

    @GetMapping("/delivery")
    public ApiResponse<List<DeliveryRecord>> getDeliveryRecords(@AuthenticationPrincipal Long userId) {
        MaternalProfile profile = profileService.getProfileByUserId(userId);
        if (profile == null) return ApiResponse.success(List.of());
        return ApiResponse.success(deliveryRecordService.getRecordsByMaternalId(profile.getId()));
    }

    @GetMapping("/delivery/latest")
    public ApiResponse<DeliveryRecord> getLatestDeliveryRecord(@AuthenticationPrincipal Long userId) {
        MaternalProfile profile = profileService.getProfileByUserId(userId);
        if (profile == null) return ApiResponse.success(null);
        return ApiResponse.success(deliveryRecordService.getLatestRecord(profile.getId()));
    }
}
