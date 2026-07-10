package com.example.servicehospital.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("hospital_dept_link")
public class DepartmentLink {
    private Long id;
    private Long hospitalId;
    private Long departmentId;
}