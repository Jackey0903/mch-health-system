package com.mch.health.controller;

import com.mch.health.dto.ApiResponse;
import com.mch.health.dto.PageResponse;
import com.mch.health.entity.KnowledgeContent;
import com.mch.health.entity.Role;
import com.mch.health.entity.ServiceItem;
import com.mch.health.entity.SystemIssue;
import com.mch.health.entity.User;
import com.mch.health.service.AdminService;
import com.mch.health.service.SystemIssueService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    private final SystemIssueService systemIssueService;

    public AdminController(AdminService adminService, SystemIssueService systemIssueService) {
        this.adminService = adminService;
        this.systemIssueService = systemIssueService;
    }

    @GetMapping("/users")
    public ApiResponse<PageResponse<User>> getUserList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<User> response = adminService.getUserList(page, size);
        return ApiResponse.success(response);
    }

    @PutMapping("/user/{id}/status")
    public ApiResponse<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        adminService.updateUserStatus(id, status);
        return ApiResponse.success("更新成功", null);
    }

    @PutMapping("/user/{userId}/role/{roleId}")
    public ApiResponse<Void> assignRole(@PathVariable Long userId, @PathVariable Long roleId) {
        adminService.assignRole(userId, roleId);
        return ApiResponse.success("分配成功", null);
    }

    @GetMapping("/roles")
    public ApiResponse<List<Role>> getAllRoles() {
        List<Role> roles = adminService.getAllRoles();
        return ApiResponse.success(roles);
    }

    @PostMapping("/role")
    public ApiResponse<Role> createRole(@RequestBody Role role) {
        Role saved = adminService.createRole(role);
        return ApiResponse.success("创建成功", saved);
    }

    @PutMapping("/role/{id}")
    public ApiResponse<Role> updateRole(@PathVariable Long id, @RequestBody Role role) {
        Role saved = adminService.updateRole(id, role);
        return ApiResponse.success("更新成功", saved);
    }

    @DeleteMapping("/role/{id}")
    public ApiResponse<Void> deleteRole(@PathVariable Long id) {
        adminService.deleteRole(id);
        return ApiResponse.success("删除成功", null);
    }

    @GetMapping("/content/list")
    public ApiResponse<PageResponse<KnowledgeContent>> getContentList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<KnowledgeContent> response = adminService.getContentList(page, size);
        return ApiResponse.success(response);
    }

    @PostMapping("/content")
    public ApiResponse<KnowledgeContent> createContent(@RequestBody KnowledgeContent content) {
        KnowledgeContent saved = adminService.createContent(content);
        return ApiResponse.success("创建成功", saved);
    }

    @PutMapping("/content/{id}")
    public ApiResponse<KnowledgeContent> updateContent(@PathVariable Long id, @RequestBody KnowledgeContent content) {
        KnowledgeContent saved = adminService.updateContent(id, content);
        return ApiResponse.success("更新成功", saved);
    }

    @PutMapping("/content/{id}/publish")
    public ApiResponse<Void> publishContent(@PathVariable Long id) {
        adminService.publishContent(id);
        return ApiResponse.success("发布成功", null);
    }

    @PutMapping("/content/{id}/unpublish")
    public ApiResponse<Void> unpublishContent(@PathVariable Long id) {
        adminService.unpublishContent(id);
        return ApiResponse.success("已下架", null);
    }

    @DeleteMapping("/content/{id}")
    public ApiResponse<Void> deleteContent(@PathVariable Long id) {
        adminService.deleteContent(id);
        return ApiResponse.success("删除成功", null);
    }

    @GetMapping("/service-items")
    public ApiResponse<PageResponse<ServiceItem>> getServiceItems(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<ServiceItem> response = adminService.getServiceItemList(keyword, category, status, page, size);
        return ApiResponse.success(response);
    }

    @PostMapping("/service-item")
    public ApiResponse<ServiceItem> createServiceItem(@RequestBody ServiceItem serviceItem) {
        ServiceItem saved = adminService.createServiceItem(serviceItem);
        return ApiResponse.success("创建成功", saved);
    }

    @PutMapping("/service-item/{id}")
    public ApiResponse<ServiceItem> updateServiceItem(@PathVariable Long id, @RequestBody ServiceItem serviceItem) {
        ServiceItem saved = adminService.updateServiceItem(id, serviceItem);
        return ApiResponse.success("更新成功", saved);
    }

    @PutMapping("/service-item/{id}/status")
    public ApiResponse<Void> updateServiceItemStatus(@PathVariable Long id, @RequestParam Integer status) {
        adminService.updateServiceItemStatus(id, status);
        return ApiResponse.success("更新成功", null);
    }

    @DeleteMapping("/service-item/{id}")
    public ApiResponse<Void> deleteServiceItem(@PathVariable Long id) {
        adminService.deleteServiceItem(id);
        return ApiResponse.success("删除成功", null);
    }

    @GetMapping("/system-issues")
    public ApiResponse<PageResponse<SystemIssue>> getSystemIssues(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<SystemIssue> response = systemIssueService.searchIssues(keyword, status, category, page, size);
        return ApiResponse.success(response);
    }

    @GetMapping("/system-issues/{id}")
    public ApiResponse<SystemIssue> getSystemIssue(@PathVariable Long id) {
        return ApiResponse.success(systemIssueService.getIssue(id));
    }

    @PutMapping("/system-issues/{id}/handle")
    public ApiResponse<SystemIssue> handleSystemIssue(
            @AuthenticationPrincipal Long handlerId,
            @PathVariable Long id,
            @RequestBody SystemIssue handleInfo) {
        SystemIssue saved = systemIssueService.handleIssue(id, handlerId, handleInfo);
        return ApiResponse.success("处理结果已记录", saved);
    }
}
