package com.mch.health.service;

import com.mch.health.dto.PageResponse;
import com.mch.health.entity.KnowledgeContent;
import com.mch.health.entity.Role;
import com.mch.health.entity.ServiceItem;
import com.mch.health.entity.User;
import com.mch.health.repository.KnowledgeContentRepository;
import com.mch.health.repository.RoleRepository;
import com.mch.health.repository.ServiceItemRepository;
import com.mch.health.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final KnowledgeContentRepository knowledgeRepository;
    private final ServiceItemRepository serviceItemRepository;

    public PageResponse<User> getUserList(int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        return PageResponse.from(userRepository.findAll(pageable));
    }

    @Transactional
    public void updateUserStatus(Long userId, Integer status) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
        user.setStatus(status);
        userRepository.save(user);
    }

    @Transactional
    public void assignRole(Long userId, Long roleId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
        Role role = roleRepository.findById(roleId).orElseThrow(() -> new RuntimeException("角色不存在"));
        user.getRoles().clear();
        user.getRoles().add(role);
        userRepository.save(user);
    }

    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Transactional
    public Role createRole(Role role) {
        if (roleRepository.existsByRoleKey(role.getRoleKey())) throw new RuntimeException("角色标识已存在");
        return roleRepository.save(role);
    }

    @Transactional
    public Role updateRole(Long id, Role roleInfo) {
        Role role = roleRepository.findById(id).orElseThrow(() -> new RuntimeException("角色不存在"));
        if (roleInfo.getRoleName() != null) role.setRoleName(roleInfo.getRoleName());
        if (roleInfo.getRoleKey() != null && !roleInfo.getRoleKey().equals(role.getRoleKey())) {
            if (roleRepository.existsByRoleKey(roleInfo.getRoleKey())) throw new RuntimeException("角色标识已存在");
            role.setRoleKey(roleInfo.getRoleKey());
        }
        if (roleInfo.getDescription() != null) role.setDescription(roleInfo.getDescription());
        if (roleInfo.getStatus() != null) role.setStatus(roleInfo.getStatus());
        return roleRepository.save(role);
    }

    @Transactional
    public void deleteRole(Long id) {
        Role role = roleRepository.findById(id).orElseThrow(() -> new RuntimeException("角色不存在"));
        if (List.of("ROLE_ADMIN", "ROLE_DOCTOR", "ROLE_PARENT").contains(role.getRoleKey())) {
            throw new RuntimeException("系统内置角色不能删除");
        }
        roleRepository.deleteById(id);
    }

    @Transactional
    public KnowledgeContent createContent(KnowledgeContent content) {
        return knowledgeRepository.save(content);
    }

    @Transactional
    public KnowledgeContent updateContent(Long id, KnowledgeContent contentInfo) {
        KnowledgeContent content = knowledgeRepository.findById(id).orElseThrow(() -> new RuntimeException("内容不存在"));
        if (contentInfo.getTitle() != null) content.setTitle(contentInfo.getTitle());
        if (contentInfo.getSummary() != null) content.setSummary(contentInfo.getSummary());
        if (contentInfo.getContent() != null) content.setContent(contentInfo.getContent());
        if (contentInfo.getCategory() != null) content.setCategory(contentInfo.getCategory());
        if (contentInfo.getTags() != null) content.setTags(contentInfo.getTags());
        if (contentInfo.getCoverImage() != null) content.setCoverImage(contentInfo.getCoverImage());
        if (contentInfo.getVideoUrl() != null) content.setVideoUrl(contentInfo.getVideoUrl());
        return knowledgeRepository.save(content);
    }

    @Transactional
    public void publishContent(Long id) {
        KnowledgeContent content = knowledgeRepository.findById(id).orElseThrow(() -> new RuntimeException("内容不存在"));
        content.setPublishStatus(1);
        content.setPublishTime(LocalDateTime.now());
        knowledgeRepository.save(content);
    }

    @Transactional
    public void unpublishContent(Long id) {
        KnowledgeContent content = knowledgeRepository.findById(id).orElseThrow(() -> new RuntimeException("内容不存在"));
        content.setPublishStatus(0);
        knowledgeRepository.save(content);
    }

    public PageResponse<KnowledgeContent> getContentList(int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        return PageResponse.from(knowledgeRepository.findAll(pageable));
    }

    @Transactional
    public void deleteContent(Long id) {
        knowledgeRepository.deleteById(id);
    }

    public PageResponse<ServiceItem> getServiceItemList(String keyword, String category, Integer status, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        return PageResponse.from(serviceItemRepository.searchServiceItems(keyword, category, status, pageable));
    }

    @Transactional
    public ServiceItem createServiceItem(ServiceItem serviceItem) {
        normalizeServiceCode(serviceItem);
        if (serviceItemRepository.existsByCode(serviceItem.getCode())) {
            throw new RuntimeException("预约项目编码已存在");
        }
        return serviceItemRepository.save(serviceItem);
    }

    @Transactional
    public ServiceItem updateServiceItem(Long id, ServiceItem serviceInfo) {
        ServiceItem serviceItem = serviceItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("预约项目不存在"));
        if (serviceInfo.getName() != null) serviceItem.setName(serviceInfo.getName());
        if (serviceInfo.getCode() != null && !serviceInfo.getCode().isBlank()
                && !serviceInfo.getCode().equals(serviceItem.getCode())) {
            if (serviceItemRepository.existsByCode(serviceInfo.getCode())) {
                throw new RuntimeException("预约项目编码已存在");
            }
            serviceItem.setCode(serviceInfo.getCode());
        }
        if (serviceInfo.getCategory() != null) serviceItem.setCategory(serviceInfo.getCategory());
        if (serviceInfo.getDescription() != null) serviceItem.setDescription(serviceInfo.getDescription());
        if (serviceInfo.getPrice() != null) serviceItem.setPrice(serviceInfo.getPrice());
        if (serviceInfo.getDuration() != null) serviceItem.setDuration(serviceInfo.getDuration());
        if (serviceInfo.getTargetGroup() != null) serviceItem.setTargetGroup(serviceInfo.getTargetGroup());
        if (serviceInfo.getHospitalId() != null) serviceItem.setHospitalId(serviceInfo.getHospitalId());
        if (serviceInfo.getStatus() != null) serviceItem.setStatus(serviceInfo.getStatus());
        if (serviceInfo.getSort() != null) serviceItem.setSort(serviceInfo.getSort());
        return serviceItemRepository.save(serviceItem);
    }

    @Transactional
    public void updateServiceItemStatus(Long id, Integer status) {
        ServiceItem serviceItem = serviceItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("预约项目不存在"));
        serviceItem.setStatus(status);
        serviceItemRepository.save(serviceItem);
    }

    @Transactional
    public void deleteServiceItem(Long id) {
        serviceItemRepository.deleteById(id);
    }

    private void normalizeServiceCode(ServiceItem serviceItem) {
        if (serviceItem.getCode() == null || serviceItem.getCode().isBlank()) {
            serviceItem.setCode("SVC_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        if (serviceItem.getStatus() == null) {
            serviceItem.setStatus(1);
        }
        if (serviceItem.getSort() == null) {
            serviceItem.setSort(0);
        }
    }
}
