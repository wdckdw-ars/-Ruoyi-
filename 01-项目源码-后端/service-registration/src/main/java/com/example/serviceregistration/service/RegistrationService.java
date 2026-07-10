package com.example.serviceregistration.service;

import com.example.serviceregistration.entity.RegistrationRecord;

import java.util.List;
import java.util.Map;

public interface RegistrationService {

    RegistrationRecord create(Long userId, Long scheduleId, Long doctorId, Long departmentId, Long hospitalId, String timeSlot, String patientName);

    RegistrationRecord getById(Long id);

    List<RegistrationRecord> getByUserId(Long userId);

    List<RegistrationRecord> getAll();

    boolean cancel(Long id, Long userId);

    void updateStatus(Long id, Integer status);

    List<String> getRegisteredSlots(Long doctorId);

    void complete(Long id, Long operatorId, String ipAddress);

    void softDelete(Long id, Long operatorId, String ipAddress);

    void batchComplete(List<Long> ids, Long operatorId, String ipAddress);

    void batchSoftDelete(List<Long> ids, Long operatorId, String ipAddress);

    List<RegistrationRecord> search(String patientName, Long departmentId, Long doctorId, String startDate, String endDate, Integer status);

    Map<String, Object> getWeeklyStats();

    List<Map<String, Object>> getDeptTop5();
}