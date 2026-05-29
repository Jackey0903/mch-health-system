package com.mch.health.service;

import com.mch.health.dto.ApiResponse;
import com.mch.health.dto.LoginRequest;
import com.mch.health.dto.LoginResponse;
import com.mch.health.dto.RegisterRequest;
import com.mch.health.entity.Role;
import com.mch.health.entity.User;
import com.mch.health.repository.RoleRepository;
import com.mch.health.repository.UserRepository;
import com.mch.health.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional
    public LoginResponse login(LoginRequest request) {
        Optional<User> userOpt = userRepository.findByUsername(request.getAccount());
        if (userOpt.isEmpty()) userOpt = userRepository.findByPhone(request.getAccount());
        if (userOpt.isEmpty()) throw new RuntimeException("用户不存在");

        User user = userOpt.get();
        if (user.getStatus() != 1) throw new RuntimeException("账号已被禁用");
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) throw new RuntimeException("密码错误");

        String roleKey = "user";
        if (!user.getRoles().isEmpty()) {
            roleKey = user.getRoles().iterator().next().getRoleKey();
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), roleKey);
        user.setLastLoginTime(LocalDateTime.now());
        userRepository.save(user);

        return new LoginResponse(token, new LoginResponse.UserInfo(
            user.getId(), user.getUsername(), user.getRealName(), user.getPhone(), null, roleKey
        ));
    }

    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) throw new RuntimeException("用户名已存在");
        if (userRepository.existsByPhone(request.getPhone())) throw new RuntimeException("手机号已被注册");

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setIdCard(request.getIdCard());
        user.setStatus(1);

        Role userRole = roleRepository.findByRoleKey("user")
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setRoleName("普通用户");
                    role.setRoleKey("user");
                    role.setStatus(1);
                    return roleRepository.save(role);
                });
        user.getRoles().add(userRole);
        userRepository.save(user);
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    public List<User> getDoctors() {
        return userRepository.findByRoleKey("doctor");
    }

    public List<User> getParents() {
        return userRepository.findByRoleKey("user");
    }

    @Transactional
    public User updateUser(Long id, User userInfo) {
        User user = getUserById(id);
        if (userInfo.getRealName() != null) user.setRealName(userInfo.getRealName());
        if (userInfo.getEmail() != null) user.setEmail(userInfo.getEmail());
        return userRepository.save(user);
    }

    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getUserById(userId);
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) throw new RuntimeException("原密码错误");
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}
