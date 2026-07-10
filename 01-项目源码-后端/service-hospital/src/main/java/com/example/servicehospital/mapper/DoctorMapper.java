package com.example.servicehospital.mapper;

import com.example.servicehospital.entity.Doctor;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DoctorMapper extends BaseMapper<Doctor> {

    @Select("SELECT d.*, h.hospital_name AS hospitalName, dep.department_name AS departmentName " +
            "FROM hospital_doctor d " +
            "LEFT JOIN hospital_info h ON d.hospital_id = h.id " +
            "LEFT JOIN hospital_department dep ON d.department_id = dep.id " +
            "WHERE d.department_id = #{departmentId} AND d.status = 1 AND d.deleted = 0")
    List<Doctor> findByDepartmentId(@Param("departmentId") Long departmentId);

    @Select("SELECT d.*, h.hospital_name AS hospitalName, dep.department_name AS departmentName " +
            "FROM hospital_doctor d " +
            "LEFT JOIN hospital_info h ON d.hospital_id = h.id " +
            "LEFT JOIN hospital_department dep ON d.department_id = dep.id " +
            "WHERE d.status = 1 AND d.deleted = 0 " +
            "ORDER BY d.id ASC")
    List<Doctor> findAllWithDetails();

    @Select("SELECT d.*, h.hospital_name AS hospitalName, dep.department_name AS departmentName " +
            "FROM hospital_doctor d " +
            "LEFT JOIN hospital_info h ON d.hospital_id = h.id " +
            "LEFT JOIN hospital_department dep ON d.department_id = dep.id " +
            "WHERE d.deleted = 0 " +
            "ORDER BY d.id ASC")
    List<Doctor> findAllAdminWithDetails();

    @Select("<script>" +
            "SELECT d.*, h.hospital_name AS hospitalName, dep.department_name AS departmentName " +
            "FROM hospital_doctor d " +
            "LEFT JOIN hospital_info h ON d.hospital_id = h.id " +
            "LEFT JOIN hospital_department dep ON d.department_id = dep.id " +
            "WHERE d.status = 1 AND d.deleted = 0 " +
            "<if test='hospitalId != null'>AND d.hospital_id = #{hospitalId} </if>" +
            "<if test='departmentId != null'>AND d.department_id = #{departmentId} </if>" +
            "ORDER BY d.id ASC" +
            "</script>")
    List<Doctor> findByHospitalAndDepartment(@Param("hospitalId") Long hospitalId,
                                             @Param("departmentId") Long departmentId);

    @Select("SELECT d.id, d.doctor_name AS doctorName, d.title, d.phone, d.description, " +
            "d.department_id AS departmentId, d.hospital_id AS hospitalId, d.status, " +
            "d.created_time AS createdTime, d.updated_time AS updatedTime, " +
            "h.hospital_name AS hospitalName, dep.department_name AS departmentName " +
            "FROM hospital_doctor d " +
            "INNER JOIN hospital_info h ON d.hospital_id = h.id " +
            "INNER JOIN hospital_department dep ON d.department_id = dep.id " +
            "WHERE d.hospital_id = #{hospitalId} " +
            "AND d.department_id = #{departmentId} " +
            "AND d.status = 1 AND d.deleted = 0")
    List<Doctor> findByHospitalAndDept(@Param("hospitalId") Long hospitalId,
                                       @Param("departmentId") Long departmentId);

    @Select("<script>" +
            "SELECT d.*, h.hospital_name AS hospitalName, dep.department_name AS departmentName " +
            "FROM hospital_doctor d " +
            "LEFT JOIN hospital_info h ON d.hospital_id = h.id " +
            "LEFT JOIN hospital_department dep ON d.department_id = dep.id " +
            "WHERE d.status = 1 AND d.deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'>AND (d.doctor_name LIKE CONCAT('%', #{keyword}, '%') OR d.title LIKE CONCAT('%', #{keyword}, '%')) </if>" +
            "<if test='hospitalId != null'>AND d.hospital_id = #{hospitalId} </if>" +
            "<if test='departmentId != null'>AND d.department_id = #{departmentId} </if>" +
            "ORDER BY d.id ASC" +
            "</script>")
    List<Doctor> search(@Param("keyword") String keyword,
                        @Param("hospitalId") Long hospitalId,
                        @Param("departmentId") Long departmentId);
}