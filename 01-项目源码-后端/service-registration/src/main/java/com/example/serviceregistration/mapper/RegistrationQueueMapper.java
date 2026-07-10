package com.example.serviceregistration.mapper;

import com.example.serviceregistration.entity.RegistrationQueue;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RegistrationQueueMapper extends BaseMapper<RegistrationQueue> {

    @Select("SELECT q.* FROM registration_queue q WHERE q.user_id = #{userId} AND q.status = 1 AND q.deleted = 0")
    List<RegistrationQueue> findByUserId(@Param("userId") Long userId);
}