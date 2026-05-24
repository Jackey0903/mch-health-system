package com.mch.health.service;

import com.mch.health.dto.HealthReminderRequest;
import com.mch.health.dto.PageResponse;
import com.mch.health.entity.HealthReminder;
import com.mch.health.entity.ChildProfile;
import com.mch.health.entity.MaternalProfile;
import com.mch.health.repository.ChildProfileRepository;
import com.mch.health.repository.HealthReminderRepository;
import com.mch.health.repository.MaternalProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 健康提醒服务
 */
@Service
@RequiredArgsConstructor
public class HealthReminderService {

    private final HealthReminderRepository reminderRepository;
    private final MaternalProfileRepository maternalProfileRepository;
    private final ChildProfileRepository childProfileRepository;

    /**
     * 创建提醒
     */
    @Transactional
    public HealthReminder createReminder(Long userId, HealthReminderRequest request) {
        HealthReminder reminder = new HealthReminder();
        reminder.setUserId(userId);
        reminder.setReminderType(request.getReminderType());
        reminder.setTitle(request.getTitle());
        reminder.setContent(request.getContent());
        reminder.setVideoUrl(request.getVideoUrl());
        reminder.setReminderDate(request.getReminderDate());
        reminder.setReminderTime(request.getReminderTime());
        reminder.setMaternalId(request.getMaternalId());
        reminder.setChildId(request.getChildId());
        reminder.setBusinessId(request.getBusinessId());
        reminder.setIsSent(0);
        reminder.setIsRead(0);
        reminder.setStatus(1);
        
        return reminderRepository.save(reminder);
    }

    @Transactional
    public HealthReminder createDoctorReminderForMaternal(Long maternalId, HealthReminderRequest request) {
        MaternalProfile profile = maternalProfileRepository.findById(maternalId)
                .orElseThrow(() -> new RuntimeException("孕产妇档案不存在"));
        if (profile.getUserId() == null) {
            throw new RuntimeException("该孕产妇档案未关联用户");
        }

        HealthReminder reminder = new HealthReminder();
        reminder.setUserId(profile.getUserId());
        reminder.setMaternalId(maternalId);
        reminder.setReminderType(request.getReminderType());
        reminder.setTitle(request.getTitle());
        reminder.setContent(request.getContent());
        reminder.setVideoUrl(request.getVideoUrl());
        reminder.setReminderDate(request.getReminderDate());
        reminder.setReminderTime(request.getReminderTime());
        reminder.setIsSent(0);
        reminder.setIsRead(0);
        reminder.setStatus(1);
        return reminderRepository.save(reminder);
    }

    @Transactional
    public HealthReminder createDoctorReminderForChild(Long childId, HealthReminderRequest request) {
        ChildProfile child = childProfileRepository.findById(childId)
                .orElseThrow(() -> new RuntimeException("儿童档案不存在"));
        if (child.getUserId() == null) {
            throw new RuntimeException("该儿童档案未关联用户");
        }

        HealthReminder reminder = new HealthReminder();
        reminder.setUserId(child.getUserId());
        reminder.setChildId(childId);
        reminder.setReminderType(request.getReminderType());
        reminder.setTitle(request.getTitle());
        reminder.setContent(request.getContent());
        reminder.setVideoUrl(request.getVideoUrl());
        reminder.setReminderDate(request.getReminderDate());
        reminder.setReminderTime(request.getReminderTime());
        reminder.setIsSent(0);
        reminder.setIsRead(0);
        reminder.setStatus(1);
        return reminderRepository.save(reminder);
    }

    /**
     * 创建产检提醒
     */
    @Transactional
    public HealthReminder createPrenatalReminder(Long userId, Long maternalId, String title, 
                                                  String content, LocalDateTime reminderTime) {
        HealthReminder reminder = new HealthReminder();
        reminder.setUserId(userId);
        reminder.setMaternalId(maternalId);
        reminder.setReminderType(1); // 产检提醒
        reminder.setTitle(title);
        reminder.setContent(content);
        reminder.setReminderDate(reminderTime.toLocalDate());
        reminder.setReminderTime(reminderTime);
        reminder.setIsSent(0);
        reminder.setIsRead(0);
        reminder.setStatus(1);
        
        return reminderRepository.save(reminder);
    }

    /**
     * 创建疫苗接种提醒
     */
    @Transactional
    public HealthReminder createVaccinationReminder(Long userId, Long childId, String title,
                                                     String content, LocalDateTime reminderTime) {
        HealthReminder reminder = new HealthReminder();
        reminder.setUserId(userId);
        reminder.setChildId(childId);
        reminder.setReminderType(2); // 疫苗接种提醒
        reminder.setTitle(title);
        reminder.setContent(content);
        reminder.setReminderDate(reminderTime.toLocalDate());
        reminder.setReminderTime(reminderTime);
        reminder.setIsSent(0);
        reminder.setIsRead(0);
        reminder.setStatus(1);
        
        return reminderRepository.save(reminder);
    }

    /**
     * 获取用户提醒列表（分页）
     */
    public PageResponse<HealthReminder> getUserReminders(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "reminderTime"));
        Page<HealthReminder> reminderPage = reminderRepository.findByUserId(userId, pageable);
        return PageResponse.from(reminderPage);
    }

    /**
     * 获取用户所有提醒列表
     */
    public List<HealthReminder> getAllUserReminders(Long userId) {
        return reminderRepository.findByUserIdOrderByReminderTimeDesc(userId);
    }

    /**
     * 获取用户未读提醒列表
     */
    public List<HealthReminder> getUnreadReminders(Long userId) {
        return reminderRepository.findByUserIdAndIsReadOrderByReminderTimeDesc(userId, 0);
    }

    /**
     * 获取未读提醒数量
     */
    public long getUnreadCount(Long userId) {
        return reminderRepository.countByUserIdAndIsRead(userId, 0);
    }

    /**
     * 获取提醒详情
     */
    public HealthReminder getReminderDetail(Long id) {
        return reminderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("提醒不存在"));
    }

    /**
     * 更新提醒
     */
    @Transactional
    public HealthReminder updateReminder(Long id, Long userId, HealthReminderRequest request) {
        HealthReminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("提醒不存在"));

        if (!reminder.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此提醒");
        }

        if (request.getReminderType() != null) reminder.setReminderType(request.getReminderType());
        if (request.getTitle() != null) reminder.setTitle(request.getTitle());
        if (request.getContent() != null) reminder.setContent(request.getContent());
        reminder.setVideoUrl(request.getVideoUrl());
        if (request.getReminderDate() != null) reminder.setReminderDate(request.getReminderDate());
        reminder.setReminderTime(request.getReminderTime());
        if (request.getMaternalId() != null) reminder.setMaternalId(request.getMaternalId());
        if (request.getChildId() != null) reminder.setChildId(request.getChildId());
        if (request.getBusinessId() != null) reminder.setBusinessId(request.getBusinessId());

        return reminderRepository.save(reminder);
    }

    /**
     * 标记提醒已读
     */
    @Transactional
    public void markAsRead(Long id, Long userId) {
        HealthReminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("提醒不存在"));
        
        if (!reminder.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此提醒");
        }
        
        reminder.setIsRead(1);
        reminder.setReadTime(LocalDateTime.now());
        reminderRepository.save(reminder);
    }

    /**
     * 批量标记已读
     */
    @Transactional
    public void markAllAsRead(Long userId) {
        List<HealthReminder> unreadReminders = reminderRepository.findByUserIdAndIsReadOrderByReminderTimeDesc(userId, 0);
        for (HealthReminder reminder : unreadReminders) {
            reminder.setIsRead(1);
            reminder.setReadTime(LocalDateTime.now());
        }
        reminderRepository.saveAll(unreadReminders);
    }

    /**
     * 删除提醒
     */
    @Transactional
    public void deleteReminder(Long id, Long userId) {
        HealthReminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("提醒不存在"));
        
        if (!reminder.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此提醒");
        }
        
        reminderRepository.deleteById(id);
    }

    /**
     * 更新提醒状态为已发送
     */
    @Transactional
    public void markAsSent(Long id) {
        HealthReminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("提醒不存在"));
        reminder.setIsSent(1);
        reminder.setSentTime(LocalDateTime.now());
        reminderRepository.save(reminder);
    }

    /**
     * 禁用提醒
     */
    @Transactional
    public void disableReminder(Long id, Long userId) {
        HealthReminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("提醒不存在"));
        
        if (!reminder.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此提醒");
        }
        
        reminder.setStatus(0);
        reminderRepository.save(reminder);
    }
}
