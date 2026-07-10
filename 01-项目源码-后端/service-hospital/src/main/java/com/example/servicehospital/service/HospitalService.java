package com.example.servicehospital.service;

import com.example.servicehospital.entity.Hospital;

import java.util.List;

public interface HospitalService {

    List<Hospital> getAll();

    Hospital getById(Long id);

    Hospital add(Hospital hospital);

    void update(Hospital hospital);

    void delete(Long id);

    List<Hospital> search(String keyword, String level);

    List<Hospital> getByDepartmentId(Long departmentId);

    List<Hospital> getByDeptLink(Long departmentId);
}