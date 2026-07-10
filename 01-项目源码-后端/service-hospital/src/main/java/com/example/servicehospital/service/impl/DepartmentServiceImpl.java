package com.example.servicehospital.service.impl;

import com.example.servicehospital.entity.Department;
import com.example.servicehospital.mapper.DepartmentMapper;
import com.example.servicehospital.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentServiceImpl implements DepartmentService {

    @Autowired
    private DepartmentMapper departmentMapper;

    @Override
    public List<Department> getAll() {
        return departmentMapper.findAllOrderByCreatedTime();
    }

    @Override
    public List<Department> getAllActive() {
        return departmentMapper.findAllActive();
    }

    @Override
    public Department getById(Long id) {
        return departmentMapper.selectById(id);
    }

    @Override
    public Department add(Department department) {
        department.setStatus(1);
        departmentMapper.insert(department);
        return department;
    }

    @Override
    public void update(Department department) {
        departmentMapper.updateById(department);
    }

    @Override
    public void delete(Long id) {
        departmentMapper.deleteById(id);
    }
}