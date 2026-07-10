package com.example.servicehospital.entity;

import com.example.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hospital_doctor")
public class Doctor extends BaseEntity {

    private Long hospitalId;
    private Long departmentId;
    private String doctorName;
    private String title;
    private String phone;
    private String description;
    private Integer status;

    @TableField(exist = false)
    private String hospitalName;

    @TableField(exist = false)
    private String departmentName;
}