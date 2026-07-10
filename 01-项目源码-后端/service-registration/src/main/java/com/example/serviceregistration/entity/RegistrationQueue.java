package com.example.serviceregistration.entity;

import com.example.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("registration_queue")
public class RegistrationQueue extends BaseEntity {

    private Long userId;
    private Long scheduleId;
    private LocalDateTime queueTime;
    private Integer status;
}