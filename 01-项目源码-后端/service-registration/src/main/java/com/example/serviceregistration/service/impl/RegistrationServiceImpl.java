package com.example.serviceregistration.service.impl;

import com.example.common.entity.OperationLog;
import com.example.common.mapper.OperationLogMapper;
import com.example.serviceregistration.entity.RegistrationRecord;
import com.example.serviceregistration.mapper.RegistrationRecordMapper;
import com.example.serviceregistration.service.RegistrationService;
import com.example.serviceschedule.entity.Schedule;
import com.example.common.exception.BusinessException;
import com.example.common.result.Result;
import com.example.common.result.ResultCode;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class RegistrationServiceImpl implements RegistrationService {

    @Autowired
    private RegistrationRecordMapper registrationRecordMapper;

    @Autowired
    private OperationLogMapper operationLogMapper;

    @Autowired
    private RestTemplate restTemplate;

    @Override
    @Transactional
    public RegistrationRecord create(Long userId, Long scheduleId, Long doctorId, Long departmentId, Long hospitalId, String timeSlot, String patientName) {
        RegistrationRecord record = new RegistrationRecord();
        record.setUserId(userId);
        record.setScheduleId(scheduleId);
        record.setDoctorId(doctorId);
        record.setDepartmentId(departmentId);
        record.setHospitalId(hospitalId);
        record.setTimeSlot(timeSlot);
        record.setPatientName(patientName);
        record.setRegistrationTime(LocalDateTime.now());
        record.setStatus(1);

        int serialNumber = registrationRecordMapper.countByScheduleId(scheduleId) + 1;
        record.setSerialNumber(serialNumber);

        registrationRecordMapper.insert(record);
        return record;
    }

    @Override
    public RegistrationRecord getById(Long id) {
        return registrationRecordMapper.selectById(id);
    }

    @Override
    public List<RegistrationRecord> getByUserId(Long userId) {
        return registrationRecordMapper.findByUserId(userId);
    }

    @Override
    public List<RegistrationRecord> getAll() {
        return registrationRecordMapper.findAllWithDetails();
    }

    @Override
    @Transactional
    public boolean cancel(Long id, Long userId) {
        RegistrationRecord record = registrationRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(ResultCode.REGISTRATION_NOT_EXIST.getCode(), ResultCode.REGISTRATION_NOT_EXIST.getMessage());
        }
        if (record.getStatus() == 4) {
            throw new BusinessException(ResultCode.REGISTRATION_CANCELLED.getCode(), ResultCode.REGISTRATION_CANCELLED.getMessage());
        }

        record.setStatus(4);
        registrationRecordMapper.updateById(record);

        restTemplate.exchange(
                "http://localhost:8083/increaseSlots/" + record.getScheduleId(),
                HttpMethod.POST,
                null,
                new ParameterizedTypeReference<Result<Void>>() {}
        );
        return true;
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status) {
        RegistrationRecord record = registrationRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(ResultCode.REGISTRATION_NOT_EXIST.getCode(), ResultCode.REGISTRATION_NOT_EXIST.getMessage());
        }
        record.setStatus(status);
        registrationRecordMapper.updateById(record);
    }

    @Override
    public List<String> getRegisteredSlots(Long doctorId) {
        List<RegistrationRecord> records = registrationRecordMapper.selectList(
            new LambdaQueryWrapper<RegistrationRecord>()
                .eq(RegistrationRecord::getDoctorId, doctorId)
                .eq(RegistrationRecord::getStatus, 1)
        );
        return records.stream()
            .map(RegistrationRecord::getTimeSlot)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void complete(Long id, Long operatorId, String ipAddress) {
        RegistrationRecord record = registrationRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(ResultCode.REGISTRATION_NOT_EXIST.getCode(), ResultCode.REGISTRATION_NOT_EXIST.getMessage());
        }
        record.setStatus(3);
        registrationRecordMapper.updateById(record);
        saveOperationLog(operatorId, "标记完成", "registration", id, "挂号记录状态变更为已完成", ipAddress);
    }

    @Override
    @Transactional
    public void softDelete(Long id, Long operatorId, String ipAddress) {
        RegistrationRecord record = registrationRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(ResultCode.REGISTRATION_NOT_EXIST.getCode(), ResultCode.REGISTRATION_NOT_EXIST.getMessage());
        }
        registrationRecordMapper.deleteById(id);
        saveOperationLog(operatorId, "删除挂号", "registration", id, "逻辑删除挂号记录 #" + id, ipAddress);
    }

    @Override
    @Transactional
    public void batchComplete(List<Long> ids, Long operatorId, String ipAddress) {
        for (Long id : ids) {
            RegistrationRecord record = registrationRecordMapper.selectById(id);
            if (record != null) {
                record.setStatus(3);
                registrationRecordMapper.updateById(record);
                saveOperationLog(operatorId, "批量标记完成", "registration", id, "批量操作：挂号记录状态变更为已完成", ipAddress);
            }
        }
    }

    @Override
    @Transactional
    public void batchSoftDelete(List<Long> ids, Long operatorId, String ipAddress) {
        for (Long id : ids) {
            registrationRecordMapper.deleteById(id);
            saveOperationLog(operatorId, "批量删除挂号", "registration", id, "批量操作：逻辑删除挂号记录 #" + id, ipAddress);
        }
    }

    @Override
    public List<RegistrationRecord> search(String patientName, Long departmentId, Long doctorId, String startDate, String endDate, Integer status) {
        return registrationRecordMapper.search(patientName, departmentId, doctorId, startDate, endDate, status);
    }

    @Override
    public Map<String, Object> getWeeklyStats() {
        List<Map<String, Object>> raw = registrationRecordMapper.getWeeklyStats();
        List<String> dates = new ArrayList<>();
        List<Long> counts = new ArrayList<>();
        LocalDate today = LocalDate.now();
        Map<String, Long> countMap = new HashMap<>();
        for (Map<String, Object> row : raw) {
            String date = row.get("date").toString();
            Long count = ((Number) row.get("count")).longValue();
            countMap.put(date, count);
        }
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd");
        for (int i = 6; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            String key = d.toString();
            String label = d.format(fmt);
            dates.add(label);
            counts.add(countMap.getOrDefault(key, 0L));
        }
        Map<String, Object> result = new HashMap<>();
        result.put("dates", dates);
        result.put("counts", counts);
        return result;
    }

    @Override
    public List<Map<String, Object>> getDeptTop5() {
        return registrationRecordMapper.getDeptTop5();
    }

    private void saveOperationLog(Long userId, String operation, String targetType, Long targetId, String detail, String ipAddress) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setUsername(userId != null ? String.valueOf(userId) : "system");
        log.setOperation(operation);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setDetail(detail);
        log.setIpAddress(ipAddress);
        log.setCreatedTime(LocalDateTime.now());
        operationLogMapper.insert(log);
    }
}