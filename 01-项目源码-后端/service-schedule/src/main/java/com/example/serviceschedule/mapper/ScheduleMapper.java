package com.example.serviceschedule.mapper;

import com.example.serviceschedule.entity.Schedule;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ScheduleMapper extends BaseMapper<Schedule> {

    @Select("SELECT s.*, doc.doctor_name AS doctorName, dep.department_name AS departmentName, h.hospital_name AS hospitalName " +
            "FROM schedule_info s " +
            "LEFT JOIN hospital_doctor doc ON s.doctor_id = doc.id " +
            "LEFT JOIN hospital_department dep ON s.department_id = dep.id " +
            "LEFT JOIN hospital_info h ON s.hospital_id = h.id " +
            "WHERE s.department_id = #{departmentId} AND s.schedule_date >= #{date} AND s.status = 1 AND s.deleted = 0")
    List<Schedule> findAvailableByDepartment(@Param("departmentId") Long departmentId, @Param("date") LocalDate date);

    @Select("SELECT s.*, doc.doctor_name AS doctorName, dep.department_name AS departmentName, h.hospital_name AS hospitalName " +
            "FROM schedule_info s " +
            "LEFT JOIN hospital_doctor doc ON s.doctor_id = doc.id " +
            "LEFT JOIN hospital_department dep ON s.department_id = dep.id " +
            "LEFT JOIN hospital_info h ON s.hospital_id = h.id " +
            "WHERE s.doctor_id = #{doctorId} AND s.schedule_date >= #{date} AND s.status = 1 AND s.deleted = 0")
    List<Schedule> findByDoctorId(@Param("doctorId") Long doctorId, @Param("date") LocalDate date);

    @Select("SELECT s.*, doc.doctor_name AS doctorName, dep.department_name AS departmentName, h.hospital_name AS hospitalName " +
            "FROM schedule_info s " +
            "LEFT JOIN hospital_doctor doc ON s.doctor_id = doc.id " +
            "LEFT JOIN hospital_department dep ON s.department_id = dep.id " +
            "LEFT JOIN hospital_info h ON s.hospital_id = h.id " +
            "WHERE s.deleted = 0 ORDER BY s.id ASC")
    List<Schedule> findAllWithDetails();

    @Select("<script>" +
            "SELECT s.*, doc.doctor_name AS doctorName, dep.department_name AS departmentName, h.hospital_name AS hospitalName " +
            "FROM schedule_info s " +
            "LEFT JOIN hospital_doctor doc ON s.doctor_id = doc.id " +
            "LEFT JOIN hospital_department dep ON s.department_id = dep.id " +
            "LEFT JOIN hospital_info h ON s.hospital_id = h.id " +
            "WHERE s.deleted = 0 " +
            "<if test='hospitalId != null'>AND s.hospital_id = #{hospitalId} </if>" +
            "<if test='departmentId != null'>AND s.department_id = #{departmentId} </if>" +
            "<if test='doctorId != null'>AND s.doctor_id = #{doctorId} </if>" +
            "<if test='startDate != null'>AND s.schedule_date >= #{startDate} </if>" +
            "<if test='endDate != null'>AND s.schedule_date &lt;= #{endDate} </if>" +
            "<if test='status != null'>AND s.status = #{status} </if>" +
            "ORDER BY s.id ASC" +
            "</script>")
    List<Schedule> search(@Param("hospitalId") Long hospitalId,
                          @Param("departmentId") Long departmentId,
                          @Param("doctorId") Long doctorId,
                          @Param("startDate") LocalDate startDate,
                          @Param("endDate") LocalDate endDate,
                          @Param("status") Integer status);

    @Update("UPDATE schedule_info SET available_slots = available_slots - 1 WHERE id = #{scheduleId} AND available_slots > 0")
    int decreaseAvailableSlots(@Param("scheduleId") Long scheduleId);

    @Update("UPDATE schedule_info SET available_slots = available_slots + 1 WHERE id = #{scheduleId}")
    int increaseAvailableSlots(@Param("scheduleId") Long scheduleId);
}