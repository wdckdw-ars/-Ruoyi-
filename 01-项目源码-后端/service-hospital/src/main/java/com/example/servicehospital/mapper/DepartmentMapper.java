package com.example.servicehospital.mapper;

import com.example.servicehospital.entity.Department;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DepartmentMapper extends BaseMapper<Department> {

    @Select("SELECT * FROM hospital_department WHERE deleted = 0 ORDER BY id ASC")
    List<Department> findAllOrderByCreatedTime();

    @Select("SELECT * FROM hospital_department WHERE status = 1 AND deleted = 0 ORDER BY id ASC")
    List<Department> findAllActive();
}