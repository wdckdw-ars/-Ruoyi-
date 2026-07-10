package com.example.servicehospital.controller;

import com.example.servicehospital.entity.Department;
import com.example.servicehospital.entity.DepartmentLink;
import com.example.servicehospital.entity.Doctor;
import com.example.servicehospital.service.DepartmentLinkService;
import com.example.servicehospital.service.DepartmentService;
import com.example.servicehospital.service.DoctorService;
import com.example.common.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/")
public class HospitalController {

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private DepartmentLinkService departmentLinkService;

    @GetMapping("/department/list")
    public Result<List<Department>> getDepartmentList() {
        List<Department> departments = departmentService.getAll();
        return Result.success(departments);
    }

    @GetMapping("/department/active-list")
    public Result<List<Department>> getActiveDepartmentList() {
        List<Department> departments = departmentService.getAllActive();
        return Result.success(departments);
    }

    @PostMapping("/department/add")
    public Result<Department> addDepartment(@RequestBody Department department) {
        Department saved = departmentService.add(department);
        return Result.success("添加成功", saved);
    }

    @PutMapping("/department/update")
    public Result<Void> updateDepartment(@RequestBody Department department) {
        departmentService.update(department);
        return Result.success();
    }

    @DeleteMapping("/department/delete/{id}")
    public Result<Void> deleteDepartment(@PathVariable Long id) {
        departmentService.delete(id);
        return Result.success();
    }

    @GetMapping("/doctor/list")
    public Result<List<Doctor>> getDoctorList(@RequestParam(required = false) Long hospitalId,
                                              @RequestParam(required = false) Long departmentId) {
        List<Doctor> doctors;
        if (hospitalId != null && departmentId != null) {
            doctors = doctorService.getByHospitalAndDept(hospitalId, departmentId);
        } else if (hospitalId != null || departmentId != null) {
            doctors = doctorService.getByHospitalAndDepartment(hospitalId, departmentId);
        } else {
            doctors = doctorService.getAll();
        }
        return Result.success(doctors);
    }

    @GetMapping("/doctor/patient-list")
    public Result<List<Doctor>> getPatientDoctorList(@RequestParam Long hospitalId,
                                                      @RequestParam Long departmentId) {
        List<Doctor> doctors = doctorService.getByHospitalAndDept(hospitalId, departmentId);
        return Result.success(doctors);
    }

    @PostMapping("/doctor/add")
    public Result<Doctor> addDoctor(@RequestBody Doctor doctor) {
        Doctor saved = doctorService.add(doctor);
        return Result.success("添加成功", saved);
    }

    @PutMapping("/doctor/update")
    public Result<Void> updateDoctor(@RequestBody Doctor doctor) {
        doctorService.update(doctor);
        return Result.success();
    }

    @DeleteMapping("/doctor/delete/{id}")
    public Result<Void> deleteDoctor(@PathVariable Long id) {
        doctorService.delete(id);
        return Result.success();
    }

    @GetMapping("/doctor/search")
    public Result<List<Doctor>> searchDoctors(@RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) Long hospitalId,
                                              @RequestParam(required = false) Long departmentId) {
        List<Doctor> doctors = doctorService.search(keyword, hospitalId, departmentId);
        return Result.success(doctors);
    }

    @GetMapping("/department/link/list")
    public Result<List<DepartmentLink>> getAllLinks() {
        List<DepartmentLink> links = departmentLinkService.getAll();
        return Result.success(links);
    }

    @GetMapping("/department/link/{hospitalId}")
    public Result<List<DepartmentLink>> getLinksByHospital(@PathVariable Long hospitalId) {
        List<DepartmentLink> links = departmentLinkService.getByHospitalId(hospitalId);
        return Result.success(links);
    }

    @GetMapping("/department/link/{hospitalId}/detail")
    public Result<List<Map<String, Object>>> getLinkDetailsByHospital(@PathVariable Long hospitalId) {
        List<DepartmentLink> links = departmentLinkService.getByHospitalId(hospitalId);
        List<Map<String, Object>> result = links.stream().map(link -> {
            Department dept = departmentService.getById(link.getDepartmentId());
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("departmentId", link.getDepartmentId());
            map.put("departmentName", dept != null ? dept.getDepartmentName() : "未知科室");
            return map;
        }).toList();
        return Result.success(result);
    }

    @PostMapping("/department/link")
    public Result<Void> saveLinks(@RequestBody Map<String, Object> request) {
        Long hospitalId = request.get("hospitalId") != null ? Long.valueOf(request.get("hospitalId").toString()) : null;
        Long departmentId = request.get("departmentId") != null ? Long.valueOf(request.get("departmentId").toString()) : null;

        // 安全转换：Object → String → Long，兼容 Integer/Long/Double 等 JSON 数字类型
        @SuppressWarnings("unchecked")
        List<Long> departmentIds = request.get("departmentIds") != null
            ? ((List<?>) request.get("departmentIds")).stream()
                .map(Object::toString)
                .map(Long::valueOf)
                .toList()
            : null;

        @SuppressWarnings("unchecked")
        List<Long> hospitalIds = request.get("hospitalIds") != null
            ? ((List<?>) request.get("hospitalIds")).stream()
                .map(Object::toString)
                .map(Long::valueOf)
                .toList()
            : null;

        if (hospitalId != null && departmentIds != null) {
            departmentLinkService.saveLinks(hospitalId, departmentIds);
        } else if (departmentId != null && hospitalIds != null) {
            departmentLinkService.saveDeptLinks(departmentId, hospitalIds);
        } else {
            return Result.fail("请提供 hospitalId+departmentIds 或 departmentId+hospitalIds");
        }
        return Result.success("保存成功");
    }
}