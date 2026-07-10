package com.example.servicehospital.entity;

import com.example.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hospital_department")
public class Department extends BaseEntity {

    private String departmentName;
    private String description;
    private Integer status;
}