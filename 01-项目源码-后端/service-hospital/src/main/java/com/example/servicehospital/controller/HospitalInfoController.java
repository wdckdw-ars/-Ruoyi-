package com.example.servicehospital.controller;

import com.example.servicehospital.entity.Hospital;
import com.example.servicehospital.service.HospitalService;
import com.example.common.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/")
public class HospitalInfoController {

    @Autowired
    private HospitalService hospitalService;

    @GetMapping("/hospital/list")
    public Result<List<Hospital>> getHospitalList(@RequestParam(required = false) Long departmentId) {
        List<Hospital> hospitals;
        if (departmentId != null) {
            hospitals = hospitalService.getByDeptLink(departmentId);
        } else {
            hospitals = hospitalService.getAll();
        }
        return Result.success(hospitals);
    }

    @GetMapping("/hospital/detail/{id}")
    public Result<Hospital> getHospitalDetail(@PathVariable Long id) {
        Hospital hospital = hospitalService.getById(id);
        return Result.success(hospital);
    }

    @PostMapping("/hospital/add")
    public Result<Hospital> addHospital(@RequestBody Hospital hospital) {
        Hospital saved = hospitalService.add(hospital);
        return Result.success("添加成功", saved);
    }

    @PutMapping("/hospital/update")
    public Result<Void> updateHospital(@RequestBody Hospital hospital) {
        hospitalService.update(hospital);
        return Result.success();
    }

    @DeleteMapping("/hospital/delete/{id}")
    public Result<Void> deleteHospital(@PathVariable Long id) {
        hospitalService.delete(id);
        return Result.success();
    }

    @GetMapping("/hospital/search")
    public Result<List<Hospital>> searchHospitals(@RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) String level) {
        List<Hospital> hospitals = hospitalService.search(keyword, level);
        return Result.success(hospitals);
    }
}