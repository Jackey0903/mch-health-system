package com.mch.health.controller;

import com.mch.health.dto.ApiResponse;
import com.mch.health.dto.ChangePasswordRequest;
import com.mch.health.dto.LoginRequest;
import com.mch.health.dto.LoginResponse;
import com.mch.health.dto.RegisterRequest;
import com.mch.health.entity.FamilyMember;
import com.mch.health.entity.User;
import com.mch.health.service.FamilyMemberService;
import com.mch.health.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private final FamilyMemberService familyMemberService;

    public UserController(UserService userService, FamilyMemberService familyMemberService) {
        this.userService = userService;
        this.familyMemberService = familyMemberService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = userService.login(request);
        return ApiResponse.success("登录成功", response);
    }

    @PostMapping("/register")
    public ApiResponse<Void> register(@Valid @RequestBody RegisterRequest request) {
        userService.register(request);
        return ApiResponse.success("注册成功", null);
    }

    @GetMapping("/info")
    public ApiResponse<User> getUserInfo(@AuthenticationPrincipal Long userId) {
        User user = userService.getUserById(userId);
        user.setPassword(null);
        return ApiResponse.success(user);
    }

    @PutMapping("/info")
    public ApiResponse<User> updateUserInfo(@AuthenticationPrincipal Long userId, @RequestBody User userInfo) {
        User user = userService.updateUser(userId, userInfo);
        user.setPassword(null);
        return ApiResponse.success("更新成功", user);
    }

    @PutMapping("/password")
    public ApiResponse<Void> changePassword(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(userId, request.getOldPassword(), request.getNewPassword());
        return ApiResponse.success("密码修改成功", null);
    }

    @GetMapping("/family")
    public ApiResponse<List<FamilyMember>> getFamilyMembers(@AuthenticationPrincipal Long userId) {
        return ApiResponse.success(familyMemberService.getFamilyMembers(userId));
    }

    @PostMapping("/family")
    public ApiResponse<FamilyMember> createFamilyMember(
            @AuthenticationPrincipal Long userId,
            @RequestBody FamilyMember member) {
        FamilyMember saved = familyMemberService.createFamilyMember(userId, member);
        return ApiResponse.success("添加成功", saved);
    }

    @PutMapping("/family/{id}")
    public ApiResponse<FamilyMember> updateFamilyMember(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id,
            @RequestBody FamilyMember member) {
        FamilyMember saved = familyMemberService.updateFamilyMember(userId, id, member);
        return ApiResponse.success("更新成功", saved);
    }

    @DeleteMapping("/family/{id}")
    public ApiResponse<Void> deleteFamilyMember(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        familyMemberService.deleteFamilyMember(userId, id);
        return ApiResponse.success("删除成功", null);
    }
}
