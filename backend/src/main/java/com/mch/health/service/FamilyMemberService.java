package com.mch.health.service;

import com.mch.health.entity.FamilyMember;
import com.mch.health.repository.FamilyMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FamilyMemberService {

    private final FamilyMemberRepository familyMemberRepository;

    public List<FamilyMember> getFamilyMembers(Long userId) {
        return familyMemberRepository.findByUserIdOrderByCreateTimeDesc(userId);
    }

    @Transactional
    public FamilyMember createFamilyMember(Long userId, FamilyMember member) {
        member.setId(null);
        member.setUserId(userId);
        return familyMemberRepository.save(member);
    }

    @Transactional
    public FamilyMember updateFamilyMember(Long userId, Long id, FamilyMember memberInfo) {
        FamilyMember member = getOwnedMember(userId, id);
        if (memberInfo.getRealName() != null) member.setRealName(memberInfo.getRealName());
        if (memberInfo.getGender() != null) member.setGender(memberInfo.getGender());
        if (memberInfo.getRelationship() != null) member.setRelationship(memberInfo.getRelationship());
        if (memberInfo.getPhone() != null) member.setPhone(memberInfo.getPhone());
        if (memberInfo.getBirthDate() != null) member.setBirthDate(memberInfo.getBirthDate());
        if (memberInfo.getRemark() != null) member.setRemark(memberInfo.getRemark());
        return familyMemberRepository.save(member);
    }

    @Transactional
    public void deleteFamilyMember(Long userId, Long id) {
        FamilyMember member = getOwnedMember(userId, id);
        familyMemberRepository.delete(member);
    }

    private FamilyMember getOwnedMember(Long userId, Long id) {
        FamilyMember member = familyMemberRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("家庭成员不存在"));
        if (!member.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该家庭成员");
        }
        return member;
    }
}
