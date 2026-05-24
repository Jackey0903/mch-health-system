package com.mch.health.controller;

import com.mch.health.dto.ApiResponse;
import com.mch.health.entity.ChildProfile;
import com.mch.health.entity.GrowthRecord;
import com.mch.health.entity.VaccinationRecord;
import com.mch.health.service.ChildProfileService;
import com.mch.health.service.GrowthRecordService;
import com.mch.health.service.VaccinationRecordService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/child")
public class ChildController {

    private final ChildProfileService childService;
    private final GrowthRecordService growthService;
    private final VaccinationRecordService vaccineService;

    public ChildController(ChildProfileService childService, GrowthRecordService growthService, VaccinationRecordService vaccineService) {
        this.childService = childService;
        this.growthService = growthService;
        this.vaccineService = vaccineService;
    }

    @GetMapping("/list")
    public ApiResponse<List<ChildProfile>> getMyChildren(@AuthenticationPrincipal Long userId) {
        List<ChildProfile> children = childService.getProfilesByUserId(userId);
        return ApiResponse.success(children);
    }

    @GetMapping("/{id}")
    public ApiResponse<ChildProfile> getChild(@PathVariable Long id) {
        ChildProfile child = childService.getProfileById(id);
        return ApiResponse.success(child);
    }

    @PostMapping
    public ApiResponse<ChildProfile> createChild(@AuthenticationPrincipal Long userId, @RequestBody ChildProfile child) {
        ChildProfile saved = childService.createProfile(userId, child);
        return ApiResponse.success("创建成功", saved);
    }

    @PutMapping("/{id}")
    public ApiResponse<ChildProfile> updateChild(@PathVariable Long id, @RequestBody ChildProfile child) {
        ChildProfile saved = childService.updateProfile(id, child);
        return ApiResponse.success("更新成功", saved);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteChild(@PathVariable Long id) {
        childService.deleteProfile(id);
        return ApiResponse.success("删除成功", null);
    }

    @GetMapping("/{childId}/growth")
    public ApiResponse<List<GrowthRecord>> getGrowthRecords(@PathVariable Long childId) {
        List<GrowthRecord> records = growthService.getRecordsByChildId(childId);
        return ApiResponse.success(records);
    }

    @PostMapping("/{childId}/growth")
    public ApiResponse<GrowthRecord> addGrowthRecord(@PathVariable Long childId, @RequestBody GrowthRecord record) {
        record.setChildId(childId);
        GrowthRecord saved = growthService.addRecord(record);
        return ApiResponse.success("添加成功", saved);
    }

    @PutMapping("/growth/{id}")
    public ApiResponse<GrowthRecord> updateGrowthRecord(@PathVariable Long id, @RequestBody GrowthRecord record) {
        GrowthRecord saved = growthService.updateRecord(id, record);
        return ApiResponse.success("更新成功", saved);
    }

    @DeleteMapping("/growth/{id}")
    public ApiResponse<Void> deleteGrowthRecord(@PathVariable Long id) {
        growthService.deleteRecord(id);
        return ApiResponse.success("删除成功", null);
    }

    @GetMapping("/{childId}/vaccine")
    public ApiResponse<List<VaccinationRecord>> getVaccineRecords(@PathVariable Long childId) {
        List<VaccinationRecord> records = vaccineService.getRecordsByChildId(childId);
        return ApiResponse.success(records);
    }

    @PostMapping("/{childId}/vaccine")
    public ApiResponse<VaccinationRecord> addVaccineRecord(@PathVariable Long childId, @RequestBody VaccinationRecord record) {
        record.setChildId(childId);
        VaccinationRecord saved = vaccineService.addRecord(record);
        return ApiResponse.success("添加成功", saved);
    }

    @PutMapping("/vaccine/{id}")
    public ApiResponse<VaccinationRecord> updateVaccineRecord(@PathVariable Long id, @RequestBody VaccinationRecord record) {
        VaccinationRecord saved = vaccineService.updateRecord(id, record);
        return ApiResponse.success("更新成功", saved);
    }

    @DeleteMapping("/vaccine/{id}")
    public ApiResponse<Void> deleteVaccineRecord(@PathVariable Long id) {
        vaccineService.deleteRecord(id);
        return ApiResponse.success("删除成功", null);
    }
}
