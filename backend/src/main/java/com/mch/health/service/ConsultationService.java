package com.mch.health.service;

import com.mch.health.dto.ConsultationReplyRequest;
import com.mch.health.dto.ConsultationRequest;
import com.mch.health.dto.PageResponse;
import com.mch.health.entity.Consultation;
import com.mch.health.entity.User;
import com.mch.health.repository.ConsultationRepository;
import com.mch.health.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * 在线咨询服务
 */
@Service
@RequiredArgsConstructor
public class ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final UserRepository userRepository;

    /**
     * 用户发起咨询
     */
    @Transactional
    public Consultation createConsultation(Long userId, ConsultationRequest request) {
        Consultation consultation = new Consultation();
        consultation.setConsultationNo(generateConsultationNo());
        consultation.setUserId(userId);
        consultation.setTitle(request.getTitle());
        consultation.setContent(request.getContent());
        consultation.setConsultationType(request.getConsultationType() != null ? request.getConsultationType() : 1);
        consultation.setCategory(request.getCategory());
        consultation.setAttachments(request.getAttachments());
        consultation.setStatus(1); // 待回复
        
        return consultationRepository.save(consultation);
    }

    /**
     * 医生回复咨询
     */
    @Transactional
    public Consultation replyConsultation(Long consultationId, Long doctorId, ConsultationReplyRequest request) {
        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new RuntimeException("咨询不存在"));
        
        if (consultation.getStatus() != 1) {
            throw new RuntimeException("该咨询已被回复或已关闭");
        }
        
        consultation.setDoctorId(doctorId);
        consultation.setReply(request.getReply());
        consultation.setReplyTime(LocalDateTime.now());
        consultation.setStatus(2); // 已回复
        
        return consultationRepository.save(consultation);
    }

    /**
     * 获取用户的咨询列表（分页）
     */
    public PageResponse<Consultation> getUserConsultations(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Consultation> consultationPage = consultationRepository.findByUserId(userId, pageable);
        return PageResponse.from(consultationPage);
    }

    /**
     * 获取医生的待处理咨询列表
     */
    public List<Consultation> getDoctorPendingConsultations(Long doctorId) {
        return consultationRepository.findPendingByDoctorId(doctorId);
    }

    /**
     * 获取医生的咨询列表（分页）
     */
    public PageResponse<Consultation> getDoctorConsultations(Long doctorId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Consultation> consultationPage = consultationRepository.findByDoctorId(doctorId, pageable);
        return PageResponse.from(consultationPage);
    }

    /**
     * 获取咨询详情
     */
    public Consultation getConsultationDetail(Long id) {
        Consultation consultation = consultationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("咨询不存在"));
        
        // 补充用户和医生信息
        User user = userRepository.findById(consultation.getUserId()).orElse(null);
        if (user != null) {
            // 可以在返回对象中添加用户信息，或者返回 DTO
        }
        
        return consultation;
    }

    /**
     * 用户评价咨询
     */
    @Transactional
    public Consultation evaluateConsultation(Long consultationId, Long userId, Integer rating, String evaluation) {
        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new RuntimeException("咨询不存在"));
        
        if (!consultation.getUserId().equals(userId)) {
            throw new RuntimeException("无权评价此咨询");
        }
        
        if (consultation.getStatus() != 2) {
            throw new RuntimeException("咨询尚未回复，无法评价");
        }
        
        consultation.setRating(rating);
        consultation.setEvaluation(evaluation);
        consultation.setEvaluationTime(LocalDateTime.now());
        consultation.setStatus(3); // 已完成
        
        return consultationRepository.save(consultation);
    }

    /**
     * 关闭咨询
     */
    @Transactional
    public void closeConsultation(Long consultationId, Long userId) {
        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new RuntimeException("咨询不存在"));
        
        if (!consultation.getUserId().equals(userId)) {
            throw new RuntimeException("无权关闭此咨询");
        }
        
        consultation.setStatus(4); // 已关闭
        consultation.setCloseTime(LocalDateTime.now());
        consultationRepository.save(consultation);
    }

    /**
     * 获取所有咨询列表（管理员）
     */
    public PageResponse<Consultation> getAllConsultations(int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Consultation> consultationPage = consultationRepository.findAll(pageable);
        return PageResponse.from(consultationPage);
    }

    /**
     * 生成咨询编号
     */
    private String generateConsultationNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String randomStr = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return "C" + dateStr + randomStr;
    }
}
