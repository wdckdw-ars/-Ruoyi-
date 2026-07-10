package com.example.serviceregistration.controller;

import com.example.serviceregistration.entity.RegistrationRecord;
import com.example.serviceregistration.service.RegistrationService;
import com.example.common.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/")
public class RegistrationController {

    @Autowired
    private RegistrationService registrationService;

    @PostMapping("/create")
    public Result<RegistrationRecord> createRegistration(@RequestBody Map<String, Object> request,
                                                         @RequestHeader(value = "X-User-Id", required = false) Long userId,
                                                         HttpServletRequest httpRequest) {
        Long scheduleId = request.get("scheduleId") != null ? Long.valueOf(request.get("scheduleId").toString()) : null;
        Long doctorId = request.get("doctorId") != null ? Long.valueOf(request.get("doctorId").toString()) : null;
        Long departmentId = request.get("departmentId") != null ? Long.valueOf(request.get("departmentId").toString()) : null;
        Long hospitalId = request.get("hospitalId") != null ? Long.valueOf(request.get("hospitalId").toString()) : null;
        String timeSlot = request.get("timeSlot") != null ? request.get("timeSlot").toString() : null;
        String patientName = request.get("patientName") != null ? request.get("patientName").toString() : null;

        RegistrationRecord record = registrationService.create(userId, scheduleId, doctorId, departmentId, hospitalId, timeSlot, patientName);
        return Result.success("挂号成功", record);
    }

    @PutMapping("/update-status")
    public Result<Void> updateStatus(@RequestBody Map<String, Object> request) {
        Long id = Long.valueOf(request.get("id").toString());
        Integer status = Integer.valueOf(request.get("status").toString());
        registrationService.updateStatus(id, status);
        return Result.success("状态更新成功");
    }

    @GetMapping("/list")
    public Result<List<RegistrationRecord>> getRegistrationList(@RequestHeader(value = "X-User-Id", required = false) Long userId) {
        List<RegistrationRecord> records;
        if (userId != null) {
            records = registrationService.getByUserId(userId);
        } else {
            records = registrationService.getAll();
        }
        return Result.success(records);
    }

    @GetMapping("/detail/{id}")
    public Result<RegistrationRecord> getRegistrationDetail(@PathVariable Long id) {
        RegistrationRecord record = registrationService.getById(id);
        return Result.success(record);
    }

    @PostMapping("/cancel/{id}")
    public Result<Void> cancelRegistration(@PathVariable Long id, @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        registrationService.cancel(id, userId);
        return Result.success("取消成功");
    }

    @PostMapping("/complete/{id}")
    public Result<Void> completeRegistration(@PathVariable Long id,
                                             @RequestHeader(value = "X-User-Id", required = false) Long userId,
                                             HttpServletRequest request) {
        registrationService.complete(id, userId, getIpAddress(request));
        return Result.success("已完成");
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteRegistration(@PathVariable Long id,
                                           @RequestHeader(value = "X-User-Id", required = false) Long userId,
                                           HttpServletRequest request) {
        registrationService.softDelete(id, userId, getIpAddress(request));
        return Result.success("删除成功");
    }

    @PostMapping("/batch/complete")
    public Result<Void> batchComplete(@RequestBody Map<String, List<Long>> req,
                                      @RequestHeader(value = "X-User-Id", required = false) Long userId,
                                      HttpServletRequest request) {
        List<Long> ids = req.get("ids");
        registrationService.batchComplete(ids, userId, getIpAddress(request));
        return Result.success("批量完成成功");
    }

    @PostMapping("/batch/delete")
    public Result<Void> batchDelete(@RequestBody Map<String, List<Long>> req,
                                    @RequestHeader(value = "X-User-Id", required = false) Long userId,
                                    HttpServletRequest request) {
        List<Long> ids = req.get("ids");
        registrationService.batchSoftDelete(ids, userId, getIpAddress(request));
        return Result.success("批量删除成功");
    }

    @GetMapping("/registered-slots")
    public Result<List<String>> getRegisteredSlots(@RequestParam Long doctorId) {
        List<String> slots = registrationService.getRegisteredSlots(doctorId);
        return Result.success(slots);
    }

    @GetMapping("/search")
    public Result<List<RegistrationRecord>> searchRegistrations(
            @RequestParam(required = false) String patientName,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer status) {
        List<RegistrationRecord> records = registrationService.search(patientName, departmentId, doctorId, startDate, endDate, status);
        return Result.success(records);
    }

    @GetMapping("/stats/weekly")
    public Result<Map<String, Object>> getWeeklyStats() {
        return Result.success(registrationService.getWeeklyStats());
    }

    @GetMapping("/stats/dept-top5")
    public Result<List<Map<String, Object>>> getDeptTop5() {
        return Result.success(registrationService.getDeptTop5());
    }

    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}