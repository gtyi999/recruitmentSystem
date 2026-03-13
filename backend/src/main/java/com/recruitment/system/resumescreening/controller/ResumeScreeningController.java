package com.recruitment.system.resumescreening.controller;

import com.recruitment.system.common.api.ApiResponse;
import com.recruitment.system.common.api.PageResponse;
import com.recruitment.system.resumescreening.dto.ResumeScreeningResultMarkRequest;
import com.recruitment.system.resumescreening.dto.ResumeScreeningResultQueryRequest;
import com.recruitment.system.resumescreening.dto.ResumeScreeningTaskCreateRequest;
import com.recruitment.system.resumescreening.service.ResumeScreeningResultService;
import com.recruitment.system.resumescreening.service.ResumeScreeningTaskService;
import com.recruitment.system.resumescreening.vo.ResumeScreeningResultVO;
import com.recruitment.system.resumescreening.vo.ResumeScreeningTaskVO;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/ai/resume-screening")
public class ResumeScreeningController {

    private final ResumeScreeningTaskService taskService;
    private final ResumeScreeningResultService resultService;

    public ResumeScreeningController(ResumeScreeningTaskService taskService,
                                     ResumeScreeningResultService resultService) {
        this.taskService = taskService;
        this.resultService = resultService;
    }

    @PostMapping("/tasks")
    public ApiResponse<ResumeScreeningTaskVO> createTask(@Valid @RequestBody ResumeScreeningTaskCreateRequest request) {
        return ApiResponse.success(taskService.createTask(request));
    }

    @GetMapping("/tasks/{taskId}")
    public ApiResponse<ResumeScreeningTaskVO> getTask(@PathVariable Long taskId) {
        return ApiResponse.success(taskService.getTask(taskId));
    }

    @GetMapping("/tasks")
    public ApiResponse<List<ResumeScreeningTaskVO>> listTasks() {
        return ApiResponse.success(taskService.listTasks());
    }

    @PostMapping("/tasks/{taskId}/retry")
    public ApiResponse<ResumeScreeningTaskVO> retryTask(@PathVariable Long taskId) {
        return ApiResponse.success(taskService.retryTask(taskId));
    }

    @GetMapping("/tasks/{taskId}/results")
    public ApiResponse<PageResponse<ResumeScreeningResultVO>> pageResults(@PathVariable Long taskId,
                                                                           @Valid ResumeScreeningResultQueryRequest request) {
        return ApiResponse.success(resultService.pageResults(taskId, request));
    }

    @PutMapping("/results/{resultId}/mark")
    public ApiResponse<ResumeScreeningResultVO> markResult(@PathVariable Long resultId,
                                                           @Valid @RequestBody ResumeScreeningResultMarkRequest request) {
        return ApiResponse.success(resultService.markResult(resultId, request));
    }

    @GetMapping("/tasks/{taskId}/export")
    public ResponseEntity<byte[]> export(@PathVariable Long taskId) {
        String csv = resultService.exportCsv(taskId);
        String fileName = "resume-screening-" + DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now()) + ".csv";
        return ResponseEntity.ok()
            .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
            .body(csv.getBytes(StandardCharsets.UTF_8));
    }
}
