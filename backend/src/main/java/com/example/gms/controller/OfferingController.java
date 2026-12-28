package com.example.gms.controller;

import com.example.gms.common.ApiResponse;
import com.example.gms.entity.CourseOffering;
import com.example.gms.security.RequireRole;
import com.example.gms.security.UserContext;
import com.example.gms.service.OfferingService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/offerings")
public class OfferingController {

    private final OfferingService offeringService;

    public OfferingController(OfferingService offeringService) {
        this.offeringService = offeringService;
    }

    @GetMapping
    public ApiResponse<List<CourseOffering>> list(@RequestParam(required = false) String semester,
                                                   @RequestParam(required = false) Long teacherId,
                                                   @RequestParam(required = false) Long clazzId) {
        Long effectiveTeacherId = teacherId;
        if ("TEACHER".equals(UserContext.get().role())) {
            effectiveTeacherId = UserContext.get().refId();
        }
        return ApiResponse.ok(offeringService.search(semester, effectiveTeacherId, clazzId));
    }

    @GetMapping("/semesters")
    public ApiResponse<List<String>> semesters() {
        return ApiResponse.ok(offeringService.semesters());
    }

    @GetMapping("/mine")
    @RequireRole("TEACHER")
    public ApiResponse<List<CourseOffering>> mine() {
        return ApiResponse.ok(offeringService.search(null, UserContext.get().refId(), null));
    }

    @GetMapping("/{id}")
    public ApiResponse<CourseOffering> get(@PathVariable Long id) {
        return ApiResponse.ok(offeringService.get(id));
    }

    @PostMapping
    @RequireRole("ADMIN")
    public ApiResponse<CourseOffering> create(@RequestBody CourseOffering offering) {
        return ApiResponse.ok("开课成功", offeringService.create(offering));
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    public ApiResponse<CourseOffering> update(@PathVariable Long id,
                                               @RequestBody CourseOffering offering) {
        return ApiResponse.ok("修改成功", offeringService.update(id, offering));
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        offeringService.delete(id);
        return ApiResponse.ok("删除成功", null);
    }
}
