package com.example.servicehospital.mapper;

import com.example.servicehospital.entity.DepartmentLink;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DepartmentLinkMapper extends BaseMapper<DepartmentLink> {

    @Select("SELECT * FROM hospital_dept_link WHERE hospital_id = #{hospitalId}")
    List<DepartmentLink> findByHospitalId(@Param("hospitalId") Long hospitalId);

    @Select("SELECT * FROM hospital_dept_link WHERE department_id = #{departmentId}")
    List<DepartmentLink> findByDepartmentId(@Param("departmentId") Long departmentId);
}