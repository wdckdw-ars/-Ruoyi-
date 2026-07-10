package com.example.servicehospital.service;

import com.example.servicehospital.entity.Department;

import java.util.List;

public interface DepartmentService {

    List<Department> getAll();

    List<Department> getAllActive();

    Department getById(Long id);

    Department add(Department department);

    void update(Department department);

    void delete(Long id);
}