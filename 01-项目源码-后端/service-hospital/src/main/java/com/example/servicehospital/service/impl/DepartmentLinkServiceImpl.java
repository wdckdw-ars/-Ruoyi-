package com.example.servicehospital.service.impl;

import com.example.common.exception.BusinessException;
import com.example.common.result.ResultCode;
import com.example.servicehospital.entity.DepartmentLink;
import com.example.servicehospital.mapper.DepartmentLinkMapper;
import com.example.servicehospital.service.DepartmentLinkService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentLinkServiceImpl implements DepartmentLinkService {

    private static final Logger logger = LoggerFactory.getLogger(DepartmentLinkServiceImpl.class);

    @Autowired
    private DepartmentLinkMapper departmentLinkMapper;

    @Override
    public List<DepartmentLink> getAll() {
        return departmentLinkMapper.selectList(null);
    }

    @Override
    public List<DepartmentLink> getByHospitalId(Long hospitalId) {
        return departmentLinkMapper.findByHospitalId(hospitalId);
    }

    @Override
    public List<DepartmentLink> getByDepartmentId(Long departmentId) {
        return departmentLinkMapper.findByDepartmentId(departmentId);
    }

    @Override
    @Transactional
    public void saveLinks(Long hospitalId, List<Long> departmentIds) {
        if (hospitalId == null) {
            throw new BusinessException(ResultCode.FAIL.getCode(), "医院ID不能为空");
        }

        // 删除旧关联
        departmentLinkMapper.delete(
            new LambdaQueryWrapper<DepartmentLink>()
                .eq(DepartmentLink::getHospitalId, hospitalId)
        );

        // 插入新关联
        if (departmentIds != null && !departmentIds.isEmpty()) {
            for (Long deptId : departmentIds) {
                if (deptId == null) continue;
                DepartmentLink link = new DepartmentLink();
                link.setHospitalId(hospitalId);
                link.setDepartmentId(deptId);
                try {
                    departmentLinkMapper.insert(link);
                } catch (Exception e) {
                    logger.error("Failed to insert department link: hospitalId={}, deptId={}", hospitalId, deptId, e);
                    // 忽略重复关联（UNIQUE约束冲突）
                    if (e.getMessage() == null || !e.getMessage().contains("Duplicate entry")) {
                        throw new BusinessException(ResultCode.INTERNAL_ERROR.getCode(), "保存科室关联失败");
                    }
                }
            }
        }

        logger.info("Department links saved for hospital: {}, count: {}",
            hospitalId, departmentIds != null ? departmentIds.size() : 0);
    }

    @Override
    @Transactional
    public void saveDeptLinks(Long departmentId, List<Long> hospitalIds) {
        if (departmentId == null) {
            throw new BusinessException(ResultCode.FAIL.getCode(), "科室ID不能为空");
        }

        // 删除旧关联
        departmentLinkMapper.delete(
            new LambdaQueryWrapper<DepartmentLink>()
                .eq(DepartmentLink::getDepartmentId, departmentId)
        );

        // 插入新关联
        if (hospitalIds != null && !hospitalIds.isEmpty()) {
            for (Long hospId : hospitalIds) {
                if (hospId == null) continue;
                DepartmentLink link = new DepartmentLink();
                link.setHospitalId(hospId);
                link.setDepartmentId(departmentId);
                try {
                    departmentLinkMapper.insert(link);
                } catch (Exception e) {
                    logger.error("Failed to insert department link: deptId={}, hospitalId={}", departmentId, hospId, e);
                    if (e.getMessage() == null || !e.getMessage().contains("Duplicate entry")) {
                        throw new BusinessException(ResultCode.INTERNAL_ERROR.getCode(), "保存医院关联失败");
                    }
                }
            }
        }

        logger.info("Hospital links saved for department: {}, count: {}",
            departmentId, hospitalIds != null ? hospitalIds.size() : 0);
    }
}