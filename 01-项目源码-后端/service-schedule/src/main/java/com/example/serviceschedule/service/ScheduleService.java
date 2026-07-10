package com.example.serviceschedule.service;

import com.example.serviceschedule.entity.Schedule;

import java.time.LocalDate;
import java.util.List;

public interface ScheduleService {

    List<Schedule> getAll();

    Schedule getById(Long id);

    List<Schedule> getAvailableByDepartment(Long departmentId);

    List<Schedule> getByDoctorId(Long doctorId);

    List<Schedule> search(Long hospitalId, Long departmentId, Long doctorId,
                          LocalDate startDate, LocalDate endDate, Integer status);

    Schedule add(Schedule schedule);

    void update(Schedule schedule);

    void delete(Long id);

    boolean decreaseSlots(Long scheduleId);

    void increaseSlots(Long scheduleId);
}