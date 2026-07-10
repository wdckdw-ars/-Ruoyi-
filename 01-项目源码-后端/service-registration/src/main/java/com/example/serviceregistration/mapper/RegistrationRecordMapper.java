package com.example.serviceregistration.mapper;

import com.example.serviceregistration.entity.RegistrationRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface RegistrationRecordMapper extends BaseMapper<RegistrationRecord> {

    @Select("SELECT r.*, h.hospital_name AS hospitalName, d.department_name AS departmentName, doc.doctor_name AS doctorName, s.schedule_date AS scheduleDate " +
            "FROM registration_record r " +
            "LEFT JOIN hospital_info h ON r.hospital_id = h.id " +
            "LEFT JOIN hospital_department d ON r.department_id = d.id " +
            "LEFT JOIN hospital_doctor doc ON r.doctor_id = doc.id " +
            "LEFT JOIN schedule_info s ON r.schedule_id = s.id " +
            "WHERE r.user_id = #{userId} AND r.deleted = 0 ORDER BY r.id ASC")
    List<RegistrationRecord> findByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM registration_record r WHERE r.schedule_id = #{scheduleId} AND r.status = 1 AND r.deleted = 0")
    int countByScheduleId(@Param("scheduleId") Long scheduleId);

    @Select("SELECT r.*, h.hospital_name AS hospitalName, d.department_name AS departmentName, doc.doctor_name AS doctorName, s.schedule_date AS scheduleDate, u.real_name AS patientName " +
            "FROM registration_record r " +
            "LEFT JOIN hospital_info h ON r.hospital_id = h.id " +
            "LEFT JOIN hospital_department d ON r.department_id = d.id " +
            "LEFT JOIN hospital_doctor doc ON r.doctor_id = doc.id " +
            "LEFT JOIN schedule_info s ON r.schedule_id = s.id " +
            "LEFT JOIN sys_user u ON r.user_id = u.id " +
            "WHERE r.deleted = 0 ORDER BY r.id ASC")
    List<RegistrationRecord> findAllWithDetails();

    @Select("<script>" +
            "SELECT r.*, h.hospital_name AS hospitalName, d.department_name AS departmentName, doc.doctor_name AS doctorName, s.schedule_date AS scheduleDate, u.real_name AS patientName " +
            "FROM registration_record r " +
            "LEFT JOIN hospital_info h ON r.hospital_id = h.id " +
            "LEFT JOIN hospital_department d ON r.department_id = d.id " +
            "LEFT JOIN hospital_doctor doc ON r.doctor_id = doc.id " +
            "LEFT JOIN schedule_info s ON r.schedule_id = s.id " +
            "LEFT JOIN sys_user u ON r.user_id = u.id " +
            "WHERE r.deleted = 0 " +
            "<if test='patientName != null and patientName != \"\"'>AND u.real_name LIKE CONCAT('%', #{patientName}, '%') </if>" +
            "<if test='departmentId != null'>AND r.department_id = #{departmentId} </if>" +
            "<if test='doctorId != null'>AND r.doctor_id = #{doctorId} </if>" +
            "<if test='startDate != null and startDate != \"\"'>AND s.schedule_date >= #{startDate} </if>" +
            "<if test='endDate != null and endDate != \"\"'>AND s.schedule_date &lt;= #{endDate} </if>" +
            "<if test='status != null'>AND r.status = #{status} </if>" +
            "ORDER BY r.id ASC" +
            "</script>")
    List<RegistrationRecord> search(@Param("patientName") String patientName,
                                    @Param("departmentId") Long departmentId,
                                    @Param("doctorId") Long doctorId,
                                    @Param("startDate") String startDate,
                                    @Param("endDate") String endDate,
                                    @Param("status") Integer status);

    @Select("SELECT DATE(created_time) AS date, COUNT(*) AS count FROM registration_record WHERE deleted = 0 AND created_time >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) GROUP BY DATE(created_time) ORDER BY DATE(created_time)")
    List<Map<String, Object>> getWeeklyStats();

    @Select("SELECT d.department_name AS departmentName, COUNT(*) AS count FROM registration_record r LEFT JOIN hospital_department d ON r.department_id = d.id WHERE r.deleted = 0 GROUP BY r.department_id, d.department_name ORDER BY count DESC LIMIT 5")
    List<Map<String, Object>> getDeptTop5();
}