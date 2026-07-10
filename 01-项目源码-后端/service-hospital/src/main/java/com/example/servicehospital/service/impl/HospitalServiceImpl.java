package com.example.servicehospital.service.impl;

import com.example.common.exception.BusinessException;
import com.example.common.result.ResultCode;
import com.example.servicehospital.entity.Hospital;
import com.example.servicehospital.mapper.HospitalMapper;
import com.example.servicehospital.service.HospitalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HospitalServiceImpl implements HospitalService {

    private static final Logger logger = LoggerFactory.getLogger(HospitalServiceImpl.class);

    @Autowired
    private HospitalMapper hospitalMapper;

    @Override
    public List<Hospital> getAll() {
        return hospitalMapper.selectList(null);
    }

    @Override
    public Hospital getById(Long id) {
        return hospitalMapper.selectById(id);
    }

    @Override
    public Hospital add(Hospital hospital) {
        // 参数校验
        if (hospital.getHospitalName() == null || hospital.getHospitalName().trim().isEmpty()) {
            throw new BusinessException(ResultCode.FAIL.getCode(), "医院名称不能为空");
        }
        hospital.setHospitalName(hospital.getHospitalName().trim());
        hospital.setStatus(1);

        try {
            hospitalMapper.insert(hospital);
            logger.info("Hospital added: id={}, name={}", hospital.getId(), hospital.getHospitalName());
        } catch (Exception e) {
            logger.error("Failed to insert hospital: {}", hospital.getHospitalName(), e);
            throw new BusinessException(ResultCode.INTERNAL_ERROR.getCode(), "新增医院失败，请稍后重试");
        }
        return hospital;
    }

    @Override
    public void update(Hospital hospital) {
        if (hospital.getHospitalName() != null && hospital.getHospitalName().trim().isEmpty()) {
            throw new BusinessException(ResultCode.FAIL.getCode(), "医院名称不能为空");
        }
        if (hospital.getHospitalName() != null) {
            hospital.setHospitalName(hospital.getHospitalName().trim());
        }

        try {
            hospitalMapper.updateById(hospital);
            logger.info("Hospital updated: id={}", hospital.getId());
        } catch (Exception e) {
            logger.error("Failed to update hospital: id={}", hospital.getId(), e);
            throw new BusinessException(ResultCode.INTERNAL_ERROR.getCode(), "更新医院失败，请稍后重试");
        }
    }

    @Override
    public void delete(Long id) {
        hospitalMapper.deleteById(id);
    }

    @Override
    public List<Hospital> search(String keyword, String level) {
        return hospitalMapper.search(keyword, level);
    }

    @Override
    public List<Hospital> getByDepartmentId(Long departmentId) {
        return hospitalMapper.findByDepartmentId(departmentId);
    }

    @Override
    public List<Hospital> getByDeptLink(Long departmentId) {
        return hospitalMapper.findByDeptLink(departmentId);
    }
}