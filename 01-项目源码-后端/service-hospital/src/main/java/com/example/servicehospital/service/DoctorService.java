package com.example.servicehospital.service;

import com.example.servicehospital.entity.Doctor;

import java.util.List;

public interface DoctorService {

    List<Doctor> getAll();

    Doctor getById(Long id);

    List<Doctor> getByDepartmentId(Long departmentId);

    List<Doctor> getByHospitalAndDepartment(Long hospitalId, Long departmentId);

    List<Doctor> getByHospitalAndDept(Long hospitalId, Long departmentId);

    List<Doctor> search(String keyword, Long hospitalId, Long departmentId);

    Doctor add(Doctor doctor);

    void update(Doctor doctor);

    void delete(Long id);
}