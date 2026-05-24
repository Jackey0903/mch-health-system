package com.mch.health.controller;

import com.mch.health.dto.ApiResponse;
import com.mch.health.dto.PageResponse;
import com.mch.health.entity.KnowledgeContent;
import com.mch.health.entity.Role;
import com.mch.health.entity.User;
import com.mch.health.service.AdminService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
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
}
