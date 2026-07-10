package com.example.serviceschedule.controller;

import com.example.serviceschedule.entity.Schedule;
import com.example.serviceschedule.service.ScheduleService;
import com.example.common.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/")
public class ScheduleController {

    @Autowired
    private ScheduleService scheduleService;

    @GetMapping("/{id}")
    public Result<Schedule> getScheduleById(@PathVariable Long id) {
        Schedule schedule = scheduleService.getById(id);
        return Result.success(schedule);
    }

    @GetMapping("/list")
    public Result<List<Schedule>> getScheduleList(@RequestParam(required = false) Long departmentId,
                                                  @RequestParam(required = false) Long doctorId) {
        List<Schedule> schedules;
        if (departmentId != null) {
            schedules = scheduleService.getAvailableByDepartment(departmentId);
        } else if (doctorId != null) {
            schedules = scheduleService.getByDoctorId(doctorId);
        } else {
            schedules = scheduleService.getAll();
        }
        return Result.success(schedules);
    }

    @GetMapping("/available")
    public Result<List<Schedule>> getAvailableSchedules(@RequestParam Long departmentId) {
        List<Schedule> schedules = scheduleService.getAvailableByDepartment(departmentId);
        return Result.success(schedules);
    }

    @PostMapping("/add")
    public Result<Schedule> addSchedule(@RequestBody Schedule schedule) {
        Schedule saved = scheduleService.add(schedule);
        return Result.success("添加成功", saved);
    }

    @PutMapping("/update")
    public Result<Void> updateSchedule(@RequestBody Schedule schedule) {
        scheduleService.update(schedule);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteSchedule(@PathVariable Long id) {
        scheduleService.delete(id);
        return Result.success();
    }

    @PostMapping("/decreaseSlots/{scheduleId}")
    public Result<Boolean> decreaseSlots(@PathVariable Long scheduleId) {
        boolean success = scheduleService.decreaseSlots(scheduleId);
        return Result.success(success);
    }

    @PostMapping("/increaseSlots/{scheduleId}")
    public Result<Void> increaseSlots(@PathVariable Long scheduleId) {
        scheduleService.increaseSlots(scheduleId);
        return Result.success();
    }

    @GetMapping("/search")
    public Result<List<Schedule>> searchSchedules(@RequestParam(required = false) Long hospitalId,
                                                  @RequestParam(required = false) Long departmentId,
                                                  @RequestParam(required = false) Long doctorId,
                                                  @RequestParam(required = false) LocalDate startDate,
                                                  @RequestParam(required = false) LocalDate endDate,
                                                  @RequestParam(required = false) Integer status) {
        List<Schedule> schedules = scheduleService.search(hospitalId, departmentId, doctorId, startDate, endDate, status);
        return Result.success(schedules);
    }
}