package com.example.serviceregistration.entity;

import com.example.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("registration_record")
public class RegistrationRecord extends BaseEntity {

    private Long userId;
    private Long scheduleId;
    private Long hospitalId;
    private Long doctorId;
    private Long departmentId;
    private LocalDateTime registrationTime;
    private Integer status;
    private Integer serialNumber;
    private String timeSlot;

    @TableField(exist = false)
    private String hospitalName;

    @TableField(exist = false)
    private String departmentName;

    @TableField(exist = false)
    private String doctorName;

    @TableField(exist = false)
    private LocalDate scheduleDate;

    @TableField(exist = false)
    private String patientName;
}