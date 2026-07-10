package com.example.servicehospital.service;

import com.example.servicehospital.entity.DepartmentLink;

import java.util.List;

public interface DepartmentLinkService {

    List<DepartmentLink> getAll();

    List<DepartmentLink> getByHospitalId(Long hospitalId);

    List<DepartmentLink> getByDepartmentId(Long departmentId);

    void saveLinks(Long hospitalId, List<Long> departmentIds);

    void saveDeptLinks(Long departmentId, List<Long> hospitalIds);
}