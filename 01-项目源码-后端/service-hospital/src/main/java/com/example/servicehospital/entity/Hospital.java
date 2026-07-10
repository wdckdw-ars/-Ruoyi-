package com.example.servicehospital.entity;

import com.example.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hospital_info")
public class Hospital extends BaseEntity {

    private String hospitalName;
    private String address;
    private String phone;
    private String description;

    @TableField("hospital_level")
    private String level;

    private String region;
    private Integer status;
}