package com.mch.health.service;

import com.mch.health.dto.PageResponse;
import com.mch.health.entity.ChildProfile;
import com.mch.health.repository.ChildProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChildProfileService {

    private final ChildProfileRepository childProfileRepository;

    @Transactional
    public ChildProfile createProfile(Long userId, ChildProfile profile) {
        profile.setUserId(userId);
        return childProfileRepository.save(profile);
    }

    @Transactional
    public ChildProfile updateProfile(Long id, ChildProfile profileInfo) {
        ChildProfile profile = getProfileById(id);
        if (profileInfo.getName() != null) profile.setName(profileInfo.getName());
        if (profileInfo.getBirthDate() != null) profile.setBirthDate(profileInfo.getBirthDate());
        return childProfileRepository.save(profile);
    }

    public ChildProfile getProfileById(Long id) {
        return childProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("儿童档案不存在"));
    }

    public List<ChildProfile> getProfilesByUserId(Long userId) {
        return childProfileRepository.findByUserId(userId);
    }

    public List<ChildProfile> getProfilesByMaternalId(Long maternalId) {
        return childProfileRepository.findByMaternalId(maternalId);
    }

    public PageResponse<ChildProfile> searchChildren(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<ChildProfile> childPage = childProfileRepository.searchChildren(keyword, pageable);
        return PageResponse.from(childPage);
    }

    @Transactional
    public void deleteProfile(Long id) {
        childProfileRepository.deleteById(id);
    }

    public long countTotal() {
        return childProfileRepository.count();
    }
}
