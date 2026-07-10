package com.example.servicehospital.mapper;

import com.example.servicehospital.entity.Hospital;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface HospitalMapper extends BaseMapper<Hospital> {

    @Select("<script>" +
            "SELECT * FROM hospital_info WHERE deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'>AND (hospital_name LIKE CONCAT('%', #{keyword}, '%') OR address LIKE CONCAT('%', #{keyword}, '%')) </if>" +
            "<if test='level != null and level != \"\"'>AND hospital_level = #{level} </if>" +
            "ORDER BY id ASC" +
            "</script>")
    List<Hospital> search(@Param("keyword") String keyword, @Param("level") String level);

    @Select("SELECT DISTINCT h.* FROM hospital_info h " +
            "INNER JOIN hospital_doctor d ON h.id = d.hospital_id " +
            "WHERE d.department_id = #{departmentId} AND d.status = 1 AND d.deleted = 0 " +
            "AND h.status = 1 AND h.deleted = 0")
    List<Hospital> findByDepartmentId(@Param("departmentId") Long departmentId);

    @Select("SELECT DISTINCT h.* FROM hospital_info h " +
            "INNER JOIN hospital_dept_link l ON h.id = l.hospital_id " +
            "WHERE l.department_id = #{departmentId} " +
            "AND h.status = 1 AND h.deleted = 0")
    List<Hospital> findByDeptLink(@Param("departmentId") Long departmentId);
}