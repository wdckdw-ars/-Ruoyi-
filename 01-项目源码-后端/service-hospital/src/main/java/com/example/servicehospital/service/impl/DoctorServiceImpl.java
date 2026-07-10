package com.example.servicehospital.service.impl;

import com.example.servicehospital.entity.Doctor;
import com.example.servicehospital.mapper.DoctorMapper;
import com.example.servicehospital.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DoctorServiceImpl implements DoctorService {

    @Autowired
    private DoctorMapper doctorMapper;

    @Override
    public List<Doctor> getAll() {
        return doctorMapper.findAllAdminWithDetails();
    }

    @Override
    public Doctor getById(Long id) {
        return doctorMapper.selectById(id);
    }

    @Override
    public List<Doctor> getByDepartmentId(Long departmentId) {
        return doctorMapper.findByDepartmentId(departmentId);
    }

    @Override
    public List<Doctor> getByHospitalAndDepartment(Long hospitalId, Long departmentId) {
        return doctorMapper.findByHospitalAndDepartment(hospitalId, departmentId);
    }

    @Override
    public List<Doctor> getByHospitalAndDept(Long hospitalId, Long departmentId) {
        return doctorMapper.findByHospitalAndDept(hospitalId, departmentId);
    }

    @Override
    public Doctor add(Doctor doctor) {
        doctor.setStatus(1);
        doctorMapper.insert(doctor);
        return doctor;
    }

    @Override
    public void update(Doctor doctor) {
        doctorMapper.updateById(doctor);
    }

    @Override
    public void delete(Long id) {
        doctorMapper.deleteById(id);
    }

    @Override
    public List<Doctor> search(String keyword, Long hospitalId, Long departmentId) {
        return doctorMapper.search(keyword, hospitalId, departmentId);
    }
}