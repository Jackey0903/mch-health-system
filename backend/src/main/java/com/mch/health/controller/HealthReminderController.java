package com.mch.health.controller;

import com.mch.health.dto.ApiResponse;
import com.mch.health.dto.HealthReminderRequest;
import com.mch.health.dto.PageResponse;
import com.mch.health.entity.HealthReminder;
import com.mch.health.service.HealthReminderService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 健康提醒控制器
 */
@RestController
@RequestMapping("/reminder")
public class HealthReminderController {

    private final HealthReminderService reminderService;

    public HealthReminderController(HealthReminderService reminderService) {
        this.reminderService = reminderService;
    }

    /**
     * 创建提醒
     */
    @PostMapping
    public ApiResponse<HealthReminder> createReminder(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody HealthReminderRequest request) {
        HealthReminder reminder = reminderService.createReminder(userId, request);
        return ApiResponse.success("提醒创建成功", reminder);
    }

    /**
     * 获取用户提醒列表（分页）
     */
    @GetMapping("/list")
    public ApiResponse<PageResponse<HealthReminder>> getReminderList(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<HealthReminder> result = reminderService.getUserReminders(userId, page, size);
        return ApiResponse.success(result);
    }

    /**
     * 获取用户所有提醒
     */
    @GetMapping("/all")
    public ApiResponse<List<HealthReminder>> getAllReminders(@AuthenticationPrincipal Long userId) {
        List<HealthReminder> reminders = reminderService.getAllUserReminders(userId);
        return ApiResponse.success(reminders);
    }

    /**
     * 获取未读提醒列表
     */
    @GetMapping("/unread")
    public ApiResponse<List<HealthReminder>> getUnreadReminders(@AuthenticationPrincipal Long userId) {
        List<HealthReminder> reminders = reminderService.getUnreadReminders(userId);
        return ApiResponse.success(reminders);
    }

    /**
     * 获取未读提醒数量
     */
    @GetMapping("/unread/count")
    public ApiResponse<Long> getUnreadCount(@AuthenticationPrincipal Long userId) {
        long count = reminderService.getUnreadCount(userId);
        return ApiResponse.success(count);
    }

    /**
     * 获取提醒详情
     */
    @GetMapping("/{id}")
    public ApiResponse<HealthReminder> getReminderDetail(@PathVariable Long id) {
        HealthReminder reminder = reminderService.getReminderDetail(id);
        return ApiResponse.success(reminder);
    }

    /**
     * 更新提醒
     */
    @PutMapping("/{id}")
    public ApiResponse<HealthReminder> updateReminder(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody HealthReminderRequest request) {
        HealthReminder reminder = reminderService.updateReminder(id, userId, request);
        return ApiResponse.success("更新成功", reminder);
    }

    /**
     * 标记提醒已读
     */
    @PostMapping("/{id}/read")
    public ApiResponse<Void> markAsRead(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId) {
        reminderService.markAsRead(id, userId);
        return ApiResponse.success("已标记为已读", null);
    }

    /**
     * 批量标记已读
     */
    @PostMapping("/read-all")
    public ApiResponse<Void> markAllAsRead(@AuthenticationPrincipal Long userId) {
        reminderService.markAllAsRead(userId);
        return ApiResponse.success("已全部标记为已读", null);
    }

    /**
     * 删除提醒
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteReminder(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId) {
        reminderService.deleteReminder(id, userId);
        return ApiResponse.success("删除成功", null);
    }

    /**
     * 禁用提醒
     */
    @PostMapping("/{id}/disable")
    public ApiResponse<Void> disableReminder(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId) {
        reminderService.disableReminder(id, userId);
        return ApiResponse.success("提醒已禁用", null);
    }
}
