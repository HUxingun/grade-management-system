package com.example.gms.controller;

import com.example.gms.common.ApiResponse;
import com.example.gms.dto.GradeInput;
import com.example.gms.dto.GradeRow;
import com.example.gms.dto.TranscriptView;
import com.example.gms.security.RequireRole;
import com.example.gms.service.GradeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/grades")
public class GradeController {

    private final GradeService gradeService;

    public GradeController(GradeService gradeService) {
        this.gradeService = gradeService;
    }

    @GetMapping("/offering/{offeringId}")
    @RequireRole({"ADMIN", "TEACHER"})
    public ApiResponse<List<GradeRow>> roster(@PathVariable Long offeringId) {
        return ApiResponse.ok(gradeService.roster(offeringId));
    }

    @PostMapping("/offering/{offeringId}")
    @RequireRole({"ADMIN", "TEACHER"})
    public ApiResponse<Integer> save(@PathVariable Long offeringId,
                                     @RequestBody List<GradeInput> inputs) {
        int count = gradeService.save(offeringId, inputs);
        return ApiResponse.ok("已保存 " + count + " 条成绩", count);
    }

    @GetMapping("/mine")
    @RequireRole("STUDENT")
    public ApiResponse<TranscriptView> mine() {
        return ApiResponse.ok(gradeService.myTranscript());
    }

    @GetMapping("/student/{studentId}")
    @RequireRole({"ADMIN", "TEACHER"})
    public ApiResponse<TranscriptView> studentTranscript(@PathVariable Long studentId) {
        return ApiResponse.ok(gradeService.transcript(studentId));
    }
}
