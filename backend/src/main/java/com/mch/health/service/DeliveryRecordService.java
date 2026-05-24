package com.mch.health.service;

import com.mch.health.entity.DeliveryRecord;
import com.mch.health.repository.DeliveryRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DeliveryRecordService {

    private final DeliveryRecordRepository deliveryRecordRepository;

    public List<DeliveryRecord> getRecordsByMaternalId(Long maternalId) {
        return deliveryRecordRepository.findByMaternalIdOrderByDeliveryDateDesc(maternalId);
    }

    public DeliveryRecord getLatestRecord(Long maternalId) {
        return deliveryRecordRepository.findFirstByMaternalIdOrderByDeliveryDateDesc(maternalId).orElse(null);
    }

    @Transactional
    public DeliveryRecord saveRecord(Long maternalId, DeliveryRecord record) {
        record.setMaternalId(maternalId);
        return deliveryRecordRepository.save(record);
    }

    @Transactional
    public DeliveryRecord updateRecord(Long maternalId, Long id, DeliveryRecord recordInfo) {
        DeliveryRecord record = deliveryRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("分娩记录不存在"));
        if (!record.getMaternalId().equals(maternalId)) {
            throw new RuntimeException("无权更新该分娩记录");
        }
        if (recordInfo.getDeliveryDate() != null) record.setDeliveryDate(recordInfo.getDeliveryDate());
        if (recordInfo.getDeliveryTime() != null) record.setDeliveryTime(recordInfo.getDeliveryTime());
        if (recordInfo.getGestationalWeeks() != null) record.setGestationalWeeks(recordInfo.getGestationalWeeks());
        if (recordInfo.getHospitalId() != null) record.setHospitalId(recordInfo.getHospitalId());
        if (recordInfo.getDoctorId() != null) record.setDoctorId(recordInfo.getDoctorId());
        if (recordInfo.getDoctorName() != null) record.setDoctorName(recordInfo.getDoctorName());
        if (recordInfo.getDeliveryType() != null) record.setDeliveryType(recordInfo.getDeliveryType());
        if (recordInfo.getDeliveryPlace() != null) record.setDeliveryPlace(recordInfo.getDeliveryPlace());
        if (recordInfo.getLaborDuration() != null) record.setLaborDuration(recordInfo.getLaborDuration());
        if (recordInfo.getPostpartumBleeding() != null) record.setPostpartumBleeding(recordInfo.getPostpartumBleeding());
        if (recordInfo.getPerineumCondition() != null) record.setPerineumCondition(recordInfo.getPerineumCondition());
        if (recordInfo.getPlacentaCondition() != null) record.setPlacentaCondition(recordInfo.getPlacentaCondition());
        if (recordInfo.getMembraneCondition() != null) record.setMembraneCondition(recordInfo.getMembraneCondition());
        if (recordInfo.getBabyGender() != null) record.setBabyGender(recordInfo.getBabyGender());
        if (recordInfo.getBabyWeight() != null) record.setBabyWeight(recordInfo.getBabyWeight());
        if (recordInfo.getBabyLength() != null) record.setBabyLength(recordInfo.getBabyLength());
        if (recordInfo.getApgar1Min() != null) record.setApgar1Min(recordInfo.getApgar1Min());
        if (recordInfo.getApgar5Min() != null) record.setApgar5Min(recordInfo.getApgar5Min());
        if (recordInfo.getBabyHealthStatus() != null) record.setBabyHealthStatus(recordInfo.getBabyHealthStatus());
        if (recordInfo.getBabyAbnormality() != null) record.setBabyAbnormality(recordInfo.getBabyAbnormality());
        if (recordInfo.getComplications() != null) record.setComplications(recordInfo.getComplications());
        if (recordInfo.getMaternalCondition() != null) record.setMaternalCondition(recordInfo.getMaternalCondition());
        if (recordInfo.getRemark() != null) record.setRemark(recordInfo.getRemark());
        return deliveryRecordRepository.save(record);
    }

    @Transactional
    public void deleteRecord(Long maternalId, Long id) {
        DeliveryRecord record = deliveryRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("分娩记录不存在"));
        if (!record.getMaternalId().equals(maternalId)) {
            throw new RuntimeException("无权删除该分娩记录");
        }
        deliveryRecordRepository.delete(record);
    }
}
