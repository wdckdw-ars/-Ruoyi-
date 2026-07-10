package com.example.serviceschedule.service.impl;

import com.example.serviceschedule.entity.Schedule;
import com.example.serviceschedule.mapper.ScheduleMapper;
import com.example.serviceschedule.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ScheduleServiceImpl implements ScheduleService {

    @Autowired
    private ScheduleMapper scheduleMapper;

    @Override
    public List<Schedule> getAll() {
        return scheduleMapper.findAllWithDetails();
    }

    @Override
    public Schedule getById(Long id) {
        return scheduleMapper.selectById(id);
    }

    @Override
    public List<Schedule> getAvailableByDepartment(Long departmentId) {
        return scheduleMapper.findAvailableByDepartment(departmentId, LocalDate.now());
    }

    @Override
    public List<Schedule> getByDoctorId(Long doctorId) {
        return scheduleMapper.findByDoctorId(doctorId, LocalDate.now());
    }

    @Override
    public Schedule add(Schedule schedule) {
        schedule.setStatus(1);
        schedule.setAvailableSlots(schedule.getTotalSlots());
        scheduleMapper.insert(schedule);
        return schedule;
    }

    @Override
    public void update(Schedule schedule) {
        scheduleMapper.updateById(schedule);
    }

    @Override
    public void delete(Long id) {
        scheduleMapper.deleteById(id);
    }

    @Override
    public boolean decreaseSlots(Long scheduleId) {
        return scheduleMapper.decreaseAvailableSlots(scheduleId) > 0;
    }

    @Override
    public void increaseSlots(Long scheduleId) {
        scheduleMapper.increaseAvailableSlots(scheduleId);
    }

    @Override
    public List<Schedule> search(Long hospitalId, Long departmentId, Long doctorId,
                                 LocalDate startDate, LocalDate endDate, Integer status) {
        return scheduleMapper.search(hospitalId, departmentId, doctorId, startDate, endDate, status);
    }
}